package com.prepai.service;

import com.prepai.ai.GroqClient;
import com.prepai.config.AppContext;
import com.prepai.config.GroqConfig;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.ValidationException;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ReviewItem;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AiQuizServiceTest {

    private HttpServer server;
    private int port;
    private String serverUrl;
    private DatabaseManager dbManager;
    private AppContext appContext;

    @BeforeEach
    public void setUp(@TempDir Path tempDir) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        port = server.getAddress().getPort();
        serverUrl = "http://127.0.0.1:" + port;
        server.start();

        String dbPath = tempDir.resolve("ai_quiz_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();
        appContext = new AppContext(dbManager);
    }

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.stop(0);
        }
        if (appContext != null) {
            appContext.getAppExecutor().shutdown();
        }
    }

    @Test
    public void testGenerateQuizEndToEndOnTempDatabase() throws Exception {
        String mockResponseJson = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "{\\"questions\\":[{\\"question\\":\\"What is a Stream in Java?\\",\\"options\\":[\\"Sequence of elements\\",\\"A primitive type\\",\\"A GUI widget\\",\\"A network socket\\"],\\"correctIndex\\":0,\\"explanation\\":\\"A stream represents a sequence of elements supporting sequential and parallel aggregate operations.\\"},{\\"question\\":\\"What does filter() do?\\",\\"options\\":[\\"Removes elements based on Predicate\\",\\"Transforms elements\\",\\"Sorts the stream\\",\\"Terminates the stream\\"],\\"correctIndex\\":0,\\"explanation\\":\\"Filter returns a stream consisting of the elements that match the given predicate.\\"},{\\"question\\":\\"What is map() in Streams?\\",\\"options\\":[\\"Transforms each element\\",\\"Filters elements\\",\\"Prints elements\\",\\"Counts elements\\"],\\"correctIndex\\":0,\\"explanation\\":\\"Map applies a function to each element producing a new stream.\\"},{\\"question\\":\\"Is a Stream reusable after terminal operation?\\",\\"options\\":[\\"No, it cannot be reused\\",\\"Yes, unlimited times\\",\\"Only if reset() is called\\",\\"Only with parallel streams\\"],\\"correctIndex\\":0,\\"explanation\\":\\"Streams are single-use pipelines that cannot be consumed multiple times.\\"},{\\"question\\":\\"Which of the following is a terminal operation?\\",\\"options\\":[\\"collect()\\",\\"filter()\\",\\"map()\\",\\"peek()\\"],\\"correctIndex\\":0,\\"explanation\\":\\"Collect is a terminal operation that accumulates stream elements into a result container.\\"}]}"
                      }
                    }
                  ]
                }
                """;

        server.createContext("/chat/completions", exchange -> {
            byte[] bytes = mockResponseJson.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        GroqConfig config = new GroqConfig("mock-test-key", "test-model", 10);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});
        AiQuizService aiQuizService = new AiQuizService(
                appContext.getQuestionDao(),
                appContext.getCategoryDao(),
                client,
                new Random(999)
        );

        QuizService.PreparedQuiz prepared = aiQuizService.generate(1, "Streams & Lambdas", Difficulty.MEDIUM, 5);

        assertNotNull(prepared);
        assertEquals(5, prepared.requestedCount());
        assertEquals(5, prepared.actualCount());
        assertEquals(5 * 75, prepared.session().getTimeLimitSeconds());

        List<McqQuestion> questions = prepared.session().getQuestions();
        assertEquals(5, questions.size());
        for (McqQuestion q : questions) {
            assertTrue(q.getId() > 0);
            assertEquals(1, q.getCategoryId());
            assertEquals(Difficulty.MEDIUM, q.getDifficulty());
        }

        assertEquals(240, dbManager.getQuestionCount());

        int userId = 1;
        appContext.getUserDao().insert("Student", "student@test.com", "hash", "2026-11-09T00:00:00Z");

        QuizService quizService = appContext.getQuizService();
        QuizService.AttemptSubmission submission = quizService.buildAttempt(
                prepared.session(),
                Map.of(
                        1, questions.get(0).getCorrectOption(),
                        2, questions.get(1).getCorrectOption(),
                        3, questions.get(2).getCorrectOption(),
                        4, questions.get(3).getCorrectOption(),
                        5, questions.get(4).getCorrectOption()
                ),
                userId,
                false,
                100,
                "2026-11-09T02:00:00Z"
        );

        int attemptId = quizService.submit(submission);
        assertTrue(attemptId > 0);

        Optional<QuizAttempt> attemptOpt = appContext.getQuizAttemptDao().findById(attemptId);
        assertTrue(attemptOpt.isPresent());
        QuizAttempt attempt = attemptOpt.get();
        assertEquals("Streams & Lambdas", attempt.getTopic());
        assertEquals(100.0, attempt.getScorePercent(), 0.001);

        List<ReviewItem> reviewItems = appContext.getQuizAttemptDao().findReviewItems(attemptId);
        assertEquals(5, reviewItems.size());
        assertEquals("What is a Stream in Java?", reviewItems.get(0).question().getText());

        int deleted = aiQuizService.cleanupUnreferencedQuestions();
        assertEquals(0, deleted);
    }

    @Test
    public void testInvalidSubjectThrowsValidationException() {
        GroqConfig config = new GroqConfig("mock-key", "model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});
        AiQuizService aiQuizService = new AiQuizService(appContext.getQuestionDao(), appContext.getCategoryDao(), client);

        assertThrows(ValidationException.class, () ->
                aiQuizService.generate(999, "Topic", Difficulty.EASY, 5)
        );
    }

    @Test
    public void testInvalidCountThrowsValidationException() {
        GroqConfig config = new GroqConfig("mock-key", "model", 5);
        GroqClient client = new GroqClient(config, serverUrl, null, millis -> {});
        AiQuizService aiQuizService = new AiQuizService(appContext.getQuestionDao(), appContext.getCategoryDao(), client);

        assertThrows(ValidationException.class, () ->
                aiQuizService.generate(1, "Topic", Difficulty.EASY, 4)
        );
        assertThrows(ValidationException.class, () ->
                aiQuizService.generate(1, "Topic", Difficulty.EASY, 25)
        );
    }
}

