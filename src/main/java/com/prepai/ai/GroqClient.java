package com.prepai.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.prepai.config.GroqConfig;
import com.prepai.exception.AiException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

public class GroqClient {

    private static final Logger LOGGER = Logger.getLogger(GroqClient.class.getName());
    public static final String DEFAULT_BASE_URL = "https://api.groq.com/openai/v1";

    @FunctionalInterface
    public interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    private final GroqConfig config;
    private final String baseUrl;
    private final HttpClient httpClient;
    private final Sleeper sleeper;

    public GroqClient(GroqConfig config) {
        this(config, DEFAULT_BASE_URL, null, Thread::sleep);
    }

    public GroqClient(GroqConfig config, String baseUrl) {
        this(config, baseUrl, null, Thread::sleep);
    }

    public GroqClient(GroqConfig config, String baseUrl, HttpClient httpClient, Sleeper sleeper) {
        this.config = Objects.requireNonNull(config, "GroqConfig cannot be null");
        this.baseUrl = (baseUrl != null && !baseUrl.isBlank()) ? baseUrl.replaceAll("/+$", "") : DEFAULT_BASE_URL;
        this.sleeper = (sleeper != null) ? sleeper : Thread::sleep;
        if (httpClient != null) {
            this.httpClient = httpClient;
        } else {
            this.httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
        }
    }

    public String complete(AiPromptBuilder.PromptBundle prompt, int questionCount) throws AiException {
        Objects.requireNonNull(prompt, "Prompt bundle cannot be null");

        if (!config.isConfigured()) {
            throw new AiException(AiException.Reason.NOT_CONFIGURED);
        }

        JsonObject payload = new JsonObject();
        payload.addProperty("model", config.getModel());
        payload.addProperty("temperature", 0.4);
        payload.addProperty("max_tokens", questionCount * 250 + 300);

        JsonObject responseFormat = new JsonObject();
        responseFormat.addProperty("type", "json_object");
        payload.add("response_format", responseFormat);

        JsonArray messages = new JsonArray();
        JsonObject sysMsg = new JsonObject();
        sysMsg.addProperty("role", "system");
        sysMsg.addProperty("content", prompt.systemPrompt());
        messages.add(sysMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", prompt.userPrompt());
        messages.add(userMsg);

        payload.add("messages", messages);
        String bodyString = payload.toString();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .header("Authorization", "Bearer " + config.getApiKey())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(config.getTimeoutSeconds()))
                .POST(HttpRequest.BodyPublishers.ofString(bodyString, StandardCharsets.UTF_8))
                .build();

        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            long startNanos = System.nanoTime();
            HttpResponse<String> response;
            try {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            } catch (HttpTimeoutException e) {
                long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
                LOGGER.info("Groq API response status=0 elapsedMs=" + elapsedMs);
                throw new AiException(AiException.Reason.TIMEOUT, "Request timed out", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
                LOGGER.info("Groq API response status=0 elapsedMs=" + elapsedMs);
                throw new AiException(AiException.Reason.NETWORK, "Request interrupted", e);
            } catch (IOException e) {
                long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
                LOGGER.info("Groq API response status=0 elapsedMs=" + elapsedMs);
                throw new AiException(AiException.Reason.NETWORK, "Network error", e);
            }

            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
            int statusCode = response.statusCode();
            LOGGER.info("Groq API response status=" + statusCode + " elapsedMs=" + elapsedMs);

            if (statusCode == 200) {
                String content = extractContent(response.body());
                if (content != null) {
                    return content;
                }
                if (attempt < maxAttempts) {
                    try {
                        sleeper.sleep(2000);
                        continue;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new AiException(AiException.Reason.NETWORK, "Interrupted during retry", e);
                    }
                }
                throw new AiException(AiException.Reason.BAD_RESPONSE, "Unparseable response content from Groq");
            }

            if (statusCode == 401 || statusCode == 403) {
                throw new AiException(AiException.Reason.INVALID_KEY, "Invalid API key");
            }

            if (statusCode == 404) {
                throw new AiException(AiException.Reason.MODEL_UNAVAILABLE, "Model unavailable or decommissioned");
            }

            if (statusCode == 429) {
                int retrySec = parseRetryAfter(response);
                if (attempt < maxAttempts && retrySec <= 10) {
                    try {
                        sleeper.sleep(Math.max(1, retrySec) * 1000L);
                        continue;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new AiException(AiException.Reason.NETWORK, "Interrupted during rate-limit retry", e);
                    }
                }
                throw new AiException(AiException.Reason.RATE_LIMITED, "Rate limited");
            }

            if (statusCode >= 500 && statusCode < 600) {
                if (attempt < maxAttempts) {
                    try {
                        sleeper.sleep(2000);
                        continue;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new AiException(AiException.Reason.NETWORK, "Interrupted during server error retry", e);
                    }
                }
                throw new AiException(AiException.Reason.SERVER_ERROR, "Server error");
            }

            String body = response.body();
            if (body != null && (body.toLowerCase().contains("decommissioned") || body.toLowerCase().contains("model_not_found"))) {
                throw new AiException(AiException.Reason.MODEL_UNAVAILABLE, "Model decommissioned or not found");
            }

            throw new AiException(AiException.Reason.SERVER_ERROR, "Unexpected HTTP status: " + statusCode);
        }

        throw new AiException(AiException.Reason.SERVER_ERROR, "Exhausted retries");
    }

    private static String extractContent(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            JsonElement root = JsonParser.parseString(body);
            if (!root.isJsonObject()) {
                return null;
            }
            JsonObject obj = root.getAsJsonObject();
            if (!obj.has("choices") || !obj.get("choices").isJsonArray()) {
                return null;
            }
            JsonArray choices = obj.getAsJsonArray("choices");
            if (choices.isEmpty() || !choices.get(0).isJsonObject()) {
                return null;
            }
            JsonObject firstChoice = choices.get(0).getAsJsonObject();
            if (!firstChoice.has("message") || !firstChoice.get("message").isJsonObject()) {
                return null;
            }
            JsonObject message = firstChoice.getAsJsonObject("message");
            if (!message.has("content") || !message.get("content").isJsonPrimitive()) {
                return null;
            }
            return message.get("content").getAsString();
        } catch (Exception e) {
            return null;
        }
    }

    private static int parseRetryAfter(HttpResponse<?> response) {
        Optional<String> val = response.headers().firstValue("Retry-After");
        if (val.isPresent()) {
            try {
                return Integer.parseInt(val.get().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 2;
    }
}

