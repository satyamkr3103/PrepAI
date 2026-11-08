package com.prepai.controller;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.dao.UserDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Category;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.Difficulty;
import com.prepai.model.HistoryQuery;
import com.prepai.model.OverallStats;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ReviewItem;
import com.prepai.model.ScorePoint;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.service.AnalyticsService;
import com.prepai.service.AttemptService;
import com.prepai.service.AuthService;
import com.prepai.util.AppExecutor;
import com.prepai.util.AsyncLoader;
import com.prepai.util.ErrorMessages;
import com.prepai.util.Messages;
import javafx.application.Platform;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaultInjectionTest {

    @BeforeAll
    static void initFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void testLoginFaultInjectionHidesExceptionAndPersonalData() {
        UserDao failingUserDao = new UserDao() {
            @Override
            public Optional<User> findById(int id) {
                return Optional.empty();
            }

            @Override
            public Optional<User> findByEmail(String email) throws DatabaseException {
                throw new DatabaseException("Disk I/O error on table users at sector 0x4F");
            }

            @Override
            public User insert(String fullName, String email, String passwordHash, String createdAt) {
                return null;
            }

            @Override
            public boolean emailExists(String email) {
                return false;
            }
        };

        AuthService authService = new AuthService(failingUserDao);
        String secretEmail = "student.private@example.com";
        String secretPassword = "SuperSecretPassword123";

        DatabaseException thrown = assertThrows(DatabaseException.class, () -> authService.login(secretEmail, secretPassword));

        String userVisibleMessage = ErrorMessages.forThrowable(thrown);
        assertEquals(Messages.DATA_LOAD_ERROR, userVisibleMessage);

        assertFalse(userVisibleMessage.contains(secretEmail));
        assertFalse(userVisibleMessage.contains(secretPassword));
        assertFalse(userVisibleMessage.contains("Disk I/O"));
        assertFalse(userVisibleMessage.contains("0x4F"));
    }

    @Test
    void testDashboardLoadFaultInjectionAndStaleResultsIgnored() throws Exception {
        Pane loading = new Pane();
        Pane error = new Pane();
        Pane content = new Pane();

        AppExecutor executor = new AppExecutor();
        AsyncLoader loader = new AsyncLoader(executor, loading, error, content, () -> true);

        CountDownLatch failLatch = new CountDownLatch(1);
        AtomicBoolean errorShown = new AtomicBoolean(false);

        error.visibleProperty().addListener((obs, oldV, newV) -> {
            if (newV) {
                errorShown.set(true);
                failLatch.countDown();
            }
        });

        Platform.runLater(() -> {
            loader.load(() -> {
                throw new DatabaseException("Simulated SQLite failure on overallStats");
            }, data -> {});
        });

        assertTrue(failLatch.await(5, TimeUnit.SECONDS));
        assertTrue(errorShown.get());
        assertFalse(content.isVisible());
        assertFalse(loading.isVisible());

        CountDownLatch staleLatch = new CountDownLatch(1);
        AtomicReference<String> deliveredValue = new AtomicReference<>(null);

        Platform.runLater(() -> {
            loader.load(() -> {
                Thread.sleep(200);
                return "stale_data";
            }, deliveredValue::set);

            loader.load(() -> "fresh_data", data -> {
                deliveredValue.set(data);
                staleLatch.countDown();
            });
        });

        assertTrue(staleLatch.await(5, TimeUnit.SECONDS));
        Thread.sleep(300);
        assertEquals("fresh_data", deliveredValue.get());

        executor.shutdown();
    }

    @Test
    void testAnalyticsFaultInjectionThrowsDatabaseException() {
        AnalyticsDao failingAnalyticsDao = new StubAnalyticsDao();
        CategoryDao stubCategoryDao = new StubCategoryDao();

        AnalyticsService analyticsService = new AnalyticsService(failingAnalyticsDao, stubCategoryDao);
        DatabaseException ex = assertThrows(DatabaseException.class, () -> analyticsService.loadAnalytics(1));
        assertEquals(Messages.DATA_LOAD_ERROR, ErrorMessages.forThrowable(ex));
    }

    @Test
    void testPastAttemptsFaultInjectionThrowsDatabaseException() {
        QuizAttemptDao failingAttemptDao = new StubQuizAttemptDao();
        AttemptService attemptService = new AttemptService(failingAttemptDao, new StubAnalyticsDao(), new StubCategoryDao());

        HistoryQuery query = new HistoryQuery(null, null, null, null, 1, 10);
        DatabaseException ex = assertThrows(DatabaseException.class, () -> attemptService.loadHistory(1, query));
        assertEquals(Messages.DATA_LOAD_ERROR, ErrorMessages.forThrowable(ex));
    }

    @Test
    void testAnswerReviewFaultInjectionThrowsDatabaseException() {
        QuizAttemptDao failingAttemptDao = new StubQuizAttemptDao();
        AttemptService attemptService = new AttemptService(failingAttemptDao, new StubAnalyticsDao(), new StubCategoryDao());

        DatabaseException ex = assertThrows(DatabaseException.class, () -> attemptService.loadReview(1, 42));
        assertEquals(Messages.DATA_LOAD_ERROR, ErrorMessages.forThrowable(ex));
    }

    @Test
    void testQuizResultsFaultInjectionThrowsDatabaseException() {
        QuizAttemptDao failingAttemptDao = new StubQuizAttemptDao();
        AttemptService attemptService = new AttemptService(failingAttemptDao, new StubAnalyticsDao(), new StubCategoryDao());

        DatabaseException ex = assertThrows(DatabaseException.class, () -> attemptService.loadResult(1, 42));
        assertEquals(Messages.DATA_LOAD_ERROR, ErrorMessages.forThrowable(ex));
    }

    private static class StubAnalyticsDao implements AnalyticsDao {
        @Override
        public OverallStats overallStats(int userId) throws DatabaseException {
            throw new DatabaseException("Simulated SQLite failure on overallStats");
        }

        @Override
        public OptionalDouble averageScoreExcluding(int userId, int attemptId) {
            return OptionalDouble.empty();
        }

        @Override
        public List<ScorePoint> recentScores(int userId, int limit) {
            return Collections.emptyList();
        }

        @Override
        public List<ScorePoint> allScores(int userId) {
            return Collections.emptyList();
        }

        @Override
        public List<CategoryPerformance> categoryPerformance(int userId) {
            return Collections.emptyList();
        }

        @Override
        public int questionsAnsweredSince(int userId, String sinceIsoUtc) {
            return 0;
        }

        @Override
        public List<AttemptSummary> recentAttempts(int userId, int limit) {
            return Collections.emptyList();
        }
    }

    private static class StubQuizAttemptDao implements QuizAttemptDao {
        @Override
        public int saveAttempt(QuizAttempt attempt, Set<Integer> categoryIds, List<AttemptAnswer> answers) {
            return 0;
        }

        @Override
        public Optional<QuizAttempt> findById(int id) throws DatabaseException {
            throw new DatabaseException("Simulated database failure on findById");
        }

        @Override
        public List<AttemptSummary> findPage(int userId, Integer categoryId, Difficulty difficulty,
                                             AttemptSort sort, SortDirection direction, int page, int pageSize)
                throws DatabaseException {
            throw new DatabaseException("Simulated database failure on findPage");
        }

        @Override
        public int countFiltered(int userId, Integer categoryId, Difficulty difficulty) throws DatabaseException {
            throw new DatabaseException("Simulated database failure on countFiltered");
        }

        @Override
        public List<ReviewItem> findReviewItems(int attemptId) throws DatabaseException {
            throw new DatabaseException("Simulated database failure on findReviewItems");
        }

        @Override
        public List<String> findCategoryNamesByAttemptId(int attemptId) {
            return Collections.emptyList();
        }

        @Override
        public Set<Integer> findCategoryIdsByAttemptId(int attemptId) {
            return Collections.emptySet();
        }
    }

    private static class StubCategoryDao implements CategoryDao {
        @Override
        public List<Category> findAll() {
            return Collections.emptyList();
        }

        @Override
        public Map<Integer, Map<Difficulty, Integer>> questionCountsByCategoryAndDifficulty() {
            return Collections.emptyMap();
        }
    }
}
