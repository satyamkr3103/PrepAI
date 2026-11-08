package com.prepai.service;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuestionDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.dao.UserDao;
import com.prepai.dao.sqlite.SqliteAnalyticsDao;
import com.prepai.dao.sqlite.SqliteCategoryDao;
import com.prepai.dao.sqlite.SqliteQuestionDao;
import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnalyticsData;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.util.ScoreRange;
import com.prepai.model.SequencedScorePoint;
import com.prepai.model.SubjectRank;
import com.prepai.model.User;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyticsServiceTest {

    private DatabaseManager dbManager;
    private UserDao userDao;
    private QuizAttemptDao quizAttemptDao;
    private AnalyticsDao analyticsDao;
    private CategoryDao categoryDao;
    private AnalyticsService analyticsService;
    private DashboardService dashboardService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("analytics_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        analyticsDao = new SqliteAnalyticsDao(dbManager, quizAttemptDao);
        categoryDao = new SqliteCategoryDao(dbManager);
        analyticsService = new AnalyticsService(analyticsDao, categoryDao);
        dashboardService = new DashboardService(analyticsDao, quizAttemptDao, categoryDao);
    }

    @Test
    void testNewUserAnalytics() throws DatabaseException {
        User user = userDao.insert("Brand New", "newbie@university.edu", "hash", TimeUtil.nowUtc());
        AnalyticsData data = analyticsService.loadAnalytics(user.getId());

        assertNotNull(data);
        assertEquals(0, data.overallStats().attemptsCount());
        assertEquals(0, data.overallStats().questionsAnswered());
        assertEquals(0.0, data.overallStats().averageScore(), 0.0001);
        assertEquals(0.0, data.overallStats().bestScore(), 0.0001);

        assertTrue(data.scorePoints().isEmpty());
        assertTrue(data.allTimeAverage().isEmpty());
        assertTrue(data.strongest().isEmpty());
        assertTrue(data.weakest().isEmpty());

        assertEquals(8, data.rankedSubjects().size());
        for (int i = 0; i < 8; i++) {
            SubjectRank r = data.rankedSubjects().get(i);
            assertEquals(i + 1, r.sortOrder());
            assertEquals(0, r.answered());
            assertEquals(0, r.correct());
            assertNull(r.tag());
            assertFalse(r.isAttempted());
        }
    }

    @Test
    void testTwentyThreeAttemptsFixture() throws DatabaseException {
        User user = userDao.insert("Twenty Three", "twentythree@university.edu", "hash", TimeUtil.nowUtc());
        Instant baseTime = Instant.parse("2026-08-01T10:00:00Z");

        double totalScore = 0.0;
        for (int i = 1; i <= 23; i++) {
            String ts = baseTime.plus(i, ChronoUnit.DAYS).toString();
            double score = (i == 22) ? 95.0 : (50.0 + (i % 40));
            totalScore += score;
            saveAttempt(user.getId(), 10, score, Difficulty.MEDIUM, ts, Set.of((i % 8) + 1), (int) (score / 10));
        }

        AnalyticsData data = analyticsService.loadAnalytics(user.getId());
        assertEquals(23, data.overallStats().attemptsCount());
        assertEquals(230, data.overallStats().questionsAnswered());
        assertEquals(23, data.scorePoints().size());

        assertTrue(data.allTimeAverage().isPresent());
        double expectedAvg = totalScore / 23.0;
        assertEquals(expectedAvg, data.allTimeAverage().getAsDouble(), 0.0001);
        assertEquals(expectedAvg, data.overallStats().averageScore(), 0.0001);
        assertEquals(95.0, data.overallStats().bestScore(), 0.0001);

        List<SequencedScorePoint> last10 = com.prepai.util.ScoreRange.LAST_10.apply(data.scorePoints());
        assertEquals(10, last10.size());
        assertEquals(14, last10.get(0).sequenceNumber());
        assertEquals(23, last10.get(9).sequenceNumber());

        List<SequencedScorePoint> last30 = com.prepai.util.ScoreRange.LAST_30.apply(data.scorePoints());
        assertEquals(23, last30.size());
        assertEquals(1, last30.get(0).sequenceNumber());
        assertEquals(23, last30.get(22).sequenceNumber());

        List<SequencedScorePoint> all = com.prepai.util.ScoreRange.ALL.apply(data.scorePoints());
        assertEquals(23, all.size());

        Optional<SequencedScorePoint> bestInSlice = com.prepai.util.ScoreRange.findBest(last10);
        assertTrue(bestInSlice.isPresent());
        assertEquals(22, bestInSlice.get().sequenceNumber());
        assertEquals(95.0, bestInSlice.get().scorePercent(), 0.0001);
    }

    @Test
    void testBestPointTieBreakPrefersMostRecent() {
        List<SequencedScorePoint> list = List.of(
                new SequencedScorePoint(1, 10, "2026-08-01T10:00:00Z", 90.0),
                new SequencedScorePoint(2, 11, "2026-08-02T10:00:00Z", 90.0),
                new SequencedScorePoint(3, 12, "2026-08-03T10:00:00Z", 85.0)
        );
        Optional<SequencedScorePoint> best = com.prepai.util.ScoreRange.findBest(list);
        assertTrue(best.isPresent());
        assertEquals(2, best.get().sequenceNumber());
        assertEquals(11, best.get().attemptId());
    }

    @Test
    void testNumbersEqualDashboardForSameUser() throws DatabaseException {
        User user = userDao.insert("Sync User", "sync@university.edu", "hash", TimeUtil.nowUtc());
        Instant baseTime = Instant.parse("2026-08-10T10:00:00Z");

        for (int i = 1; i <= 5; i++) {
            String ts = baseTime.plus(i, ChronoUnit.DAYS).toString();
            saveAttempt(user.getId(), 10, 80.0, Difficulty.EASY, ts, Set.of(1, 5), 8);
        }

        AnalyticsData analytics = analyticsService.loadAnalytics(user.getId());
        DashboardService.DashboardData dashboard = dashboardService.loadDashboard(user.getId());

        assertEquals(dashboard.overallStats().attemptsCount(), analytics.overallStats().attemptsCount());
        assertEquals(dashboard.overallStats().questionsAnswered(), analytics.overallStats().questionsAnswered());
        assertEquals(dashboard.overallStats().averageScore(), analytics.overallStats().averageScore(), 0.0001);
        assertEquals(dashboard.overallStats().bestScore(), analytics.overallStats().bestScore(), 0.0001);

        assertEquals(dashboard.subjectMap().size(), analytics.rankedSubjects().size());
        for (int i = 0; i < analytics.rankedSubjects().size(); i++) {
            SubjectRank aRank = analytics.rankedSubjects().get(i);
            DashboardService.SubjectMapRow dRow = dashboard.subjectMap().get(i);
            assertEquals(dRow.performance().name(), aRank.name());
            assertEquals(dRow.performance().answered(), aRank.answered());
            assertEquals(dRow.performance().correct(), aRank.correct());
            assertEquals(dRow.tag(), aRank.tag());
        }
    }

    @Test
    void testHeavyFixtureOneHundredTwentyAttempts() throws DatabaseException {
        User user = userDao.insert("Heavy User", "heavy@university.edu", "hash", TimeUtil.nowUtc());
        Instant baseTime = Instant.parse("2026-01-01T10:00:00Z");

        for (int i = 1; i <= 120; i++) {
            String ts = baseTime.plus(i * 12, ChronoUnit.HOURS).toString();
            saveAttempt(user.getId(), 10, (i % 100), Difficulty.MEDIUM, ts, Set.of((i % 8) + 1), (i % 10));
        }

        AnalyticsData data = analyticsService.loadAnalytics(user.getId());
        assertEquals(120, data.overallStats().attemptsCount());
        assertEquals(1200, data.overallStats().questionsAnswered());
        assertEquals(120, data.scorePoints().size());

        List<SequencedScorePoint> last10 = com.prepai.util.ScoreRange.LAST_10.apply(data.scorePoints());
        assertEquals(10, last10.size());
        assertEquals(111, last10.get(0).sequenceNumber());
        assertEquals(120, last10.get(9).sequenceNumber());

        List<SequencedScorePoint> last30 = com.prepai.util.ScoreRange.LAST_30.apply(data.scorePoints());
        assertEquals(30, last30.size());
        assertEquals(91, last30.get(0).sequenceNumber());
        assertEquals(120, last30.get(29).sequenceNumber());

        List<SequencedScorePoint> all = com.prepai.util.ScoreRange.ALL.apply(data.scorePoints());
        assertEquals(120, all.size());
        assertEquals(1, all.get(0).sequenceNumber());
        assertEquals(120, all.get(119).sequenceNumber());
    }

    @Test
    void testSingleAttemptUser() throws DatabaseException {
        User user = userDao.insert("Single User", "single@university.edu", "hash", TimeUtil.nowUtc());
        saveAttempt(user.getId(), 10, 80.0, Difficulty.MEDIUM, TimeUtil.nowUtc(), Set.of(5), 8);

        AnalyticsData data = analyticsService.loadAnalytics(user.getId());
        assertEquals(1, data.overallStats().attemptsCount());
        assertEquals(10, data.overallStats().questionsAnswered());
        assertEquals(1, data.scorePoints().size());
        assertEquals(1, data.scorePoints().get(0).sequenceNumber());
        assertEquals(80.0, data.scorePoints().get(0).scorePercent(), 0.001);

        assertTrue(data.allTimeAverage().isPresent());
        assertEquals(80.0, data.allTimeAverage().getAsDouble(), 0.001);

        assertEquals(1, com.prepai.util.ScoreRange.LAST_10.apply(data.scorePoints()).size());
        assertEquals(1, com.prepai.util.ScoreRange.LAST_30.apply(data.scorePoints()).size());
        assertEquals(1, com.prepai.util.ScoreRange.ALL.apply(data.scorePoints()).size());
    }

    @Test
    void testAllTimeAverageVsSliceAverage() throws DatabaseException {
        User user = userDao.insert("Slice User", "slice@university.edu", "hash", TimeUtil.nowUtc());
        Instant baseTime = Instant.parse("2026-02-01T10:00:00Z");

        for (int i = 1; i <= 20; i++) {
            String ts = baseTime.plus(i * 12, ChronoUnit.HOURS).toString();
            double score = (i <= 10) ? 40.0 : 80.0;
            int correct = (i <= 10) ? 4 : 8;
            saveAttempt(user.getId(), 10, score, Difficulty.MEDIUM, ts, Set.of(1), correct);
        }

        AnalyticsData data = analyticsService.loadAnalytics(user.getId());
        assertEquals(20, data.overallStats().attemptsCount());
        assertTrue(data.allTimeAverage().isPresent());
        assertEquals(60.0, data.allTimeAverage().getAsDouble(), 0.001);

        List<SequencedScorePoint> last10 = com.prepai.util.ScoreRange.LAST_10.apply(data.scorePoints());
        assertEquals(10, last10.size());
        double sliceAvg = last10.stream().mapToDouble(SequencedScorePoint::scorePercent).average().orElse(0.0);
        assertEquals(80.0, sliceAvg, 0.001);
        assertEquals(60.0, data.allTimeAverage().getAsDouble(), 0.001);
    }

    private void saveAttempt(int userId, int questionCount, double scorePercent, Difficulty difficulty,
                             String submittedAt, Set<Integer> categoryIds, int correctCount) throws DatabaseException {
        int timeLimit = questionCount * 75;
        int timeTaken = (int) (timeLimit * 0.7);
        int wrongCount = questionCount - correctCount;

        QuizAttempt attempt = new QuizAttempt(
                0, userId, difficulty, questionCount, timeLimit, timeTaken,
                correctCount, wrongCount, 0, scorePercent, false, submittedAt
        );

        QuestionDao questionDao = new SqliteQuestionDao(dbManager);
        int catId = categoryIds.iterator().next();
        List<McqQuestion> qs = questionDao.findByCategoriesAndDifficulty(Set.of(catId), difficulty);
        if (qs.isEmpty()) {
            qs = questionDao.findByCategoriesAndDifficulty(Set.of(catId), Difficulty.MEDIUM);
        }
        if (qs.isEmpty()) {
            qs = questionDao.findByCategoriesAndDifficulty(Set.of(catId), Difficulty.EASY);
        }

        List<AttemptAnswer> answers = new ArrayList<>();
        for (int i = 1; i <= questionCount; i++) {
            boolean isCorrect = i <= correctCount;
            int qId = qs.get((i - 1) % qs.size()).getId();
            answers.add(new AttemptAnswer(0, 0, qId, i, isCorrect ? AnswerOption.A : AnswerOption.B, isCorrect));
        }

        quizAttemptDao.saveAttempt(attempt, categoryIds, answers);
    }
}
