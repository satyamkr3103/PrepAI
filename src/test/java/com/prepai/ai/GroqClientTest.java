package com.prepai.ai;

import com.prepai.config.GroqConfig;
import com.prepai.exception.AiException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GroqClientTest {

    private HttpServer server;
    private int port;
    private String serverUrl;

    @BeforeEach
    public void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        port = server.getAddress().getPort();
        serverUrl = "http://127.0.0.1:" + port;
        server.start();
    }

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    public void testSuccessResponse() throws Exception {
        String jsonPayload = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "{\\"questions\\":[]}"
                      }
                    }
                  ]
                }
                """;

        server.createContext("/chat/completions", exchange -> {
            byte[] bytes = jsonPayload.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        GroqConfig config = new GroqConfig("mock-key-12345", "test-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiPromptBuilder.PromptBundle bundle = new AiPromptBuilder.PromptBundle("Sys", "User");
        String content = client.complete(bundle, 5);

        assertNotNull(content);
        assertEquals("{\"questions\":[]}", content);
    }

    @Test
    public void testInvalidKeyThrows401() {
        server.createContext("/chat/completions", exchange -> {
            exchange.sendResponseHeaders(401, 0);
            exchange.close();
        });

        GroqConfig config = new GroqConfig("invalid-key", "test-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.INVALID_KEY, ex.getReason());
    }

    @Test
    public void testModelUnavailableThrows404() {
        server.createContext("/chat/completions", exchange -> {
            exchange.sendResponseHeaders(404, 0);
            exchange.close();
        });

        GroqConfig config = new GroqConfig("mock-key", "decommissioned-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.MODEL_UNAVAILABLE, ex.getReason());
    }

    @Test
    public void testRateLimitedWithRetryAfterSucceedsOnSecondAttempt() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        String successJson = """
                {"choices":[{"message":{"content":"{\\"ok\\":true}"}}]}
                """;

        server.createContext("/chat/completions", exchange -> {
            int count = attempts.incrementAndGet();
            if (count == 1) {
                exchange.getResponseHeaders().set("Retry-After", "2");
                exchange.sendResponseHeaders(429, 0);
                exchange.close();
            } else {
                byte[] bytes = successJson.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
        });

        GroqConfig config = new GroqConfig("mock-key", "test-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        String content = client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5);
        assertEquals("{\"ok\":true}", content);
        assertEquals(2, attempts.get());
    }

    @Test
    public void testRateLimitedWithRetryAfterTooLongThrowsWithoutRetry() {
        AtomicInteger attempts = new AtomicInteger(0);

        server.createContext("/chat/completions", exchange -> {
            attempts.incrementAndGet();
            exchange.getResponseHeaders().set("Retry-After", "30");
            exchange.sendResponseHeaders(429, 0);
            exchange.close();
        });

        GroqConfig config = new GroqConfig("mock-key", "test-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.RATE_LIMITED, ex.getReason());
        assertEquals(1, attempts.get());
    }

    @Test
    public void testServerError500RetriesAndThrowsIfSecondFails() {
        AtomicInteger attempts = new AtomicInteger(0);

        server.createContext("/chat/completions", exchange -> {
            attempts.incrementAndGet();
            exchange.sendResponseHeaders(500, 0);
            exchange.close();
        });

        GroqConfig config = new GroqConfig("mock-key", "test-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.SERVER_ERROR, ex.getReason());
        assertEquals(2, attempts.get());
    }

    @Test
    public void testUnparseableOutputRetriesAndThrowsBadResponse() {
        AtomicInteger attempts = new AtomicInteger(0);

        server.createContext("/chat/completions", exchange -> {
            attempts.incrementAndGet();
            byte[] garbage = "not a valid json choice structure".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, garbage.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(garbage);
            }
        });

        GroqConfig config = new GroqConfig("mock-key", "test-model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.BAD_RESPONSE, ex.getReason());
        assertEquals(2, attempts.get());
    }

    @Test
    public void testUnreachableServerThrowsNetworkException() {
        GroqConfig config = new GroqConfig("mock-key", "test-model", 5);
        GroqClient client = new GroqClient(config, "http://127.0.0.1:1", null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.NETWORK, ex.getReason());
    }

    @Test
    public void testTimeoutThrowsTimeoutReason() {
        server.createContext("/chat/completions", exchange -> {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException ignored) {
            }
            exchange.sendResponseHeaders(200, 0);
            exchange.close();
        });

        GroqConfig config = new GroqConfig("mock-key", "test-model", 1);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});

        AiException ex = assertThrows(AiException.class, () ->
                client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5)
        );
        assertEquals(AiException.Reason.TIMEOUT, ex.getReason());
    }

    @Test
    public void testKeyNeverAppearsInLogs() throws Exception {
        String secretApiKey = "test_secret_key_never_leak_xyz_987654";
        String successJson = """
                {"choices":[{"message":{"content":"{\\"questions\\":[]}"}}]}
                """;

        server.createContext("/chat/completions", exchange -> {
            byte[] bytes = successJson.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        List<String> logMessages = new ArrayList<>();
        Handler testHandler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                if (record != null && record.getMessage() != null) {
                    logMessages.add(record.getMessage());
                }
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };

        Logger clientLogger = Logger.getLogger(GroqClient.class.getName());
        clientLogger.addHandler(testHandler);
        try {
            GroqConfig config = new GroqConfig(secretApiKey, "model", 5);
            GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});
            client.complete(new AiPromptBuilder.PromptBundle("S", "U"), 5);

            assertFalse(logMessages.isEmpty());
            for (String msg : logMessages) {
                assertFalse(msg.contains(secretApiKey));
                assertTrue(msg.contains("status=") && msg.contains("elapsedMs="));
            }
        } finally {
            clientLogger.removeHandler(testHandler);
        }
    }
}
