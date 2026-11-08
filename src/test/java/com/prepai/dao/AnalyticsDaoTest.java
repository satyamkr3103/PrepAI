package com.prepai.dao;

import com.prepai.dao.sqlite.SqliteAnalyticsDao;
import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.Difficulty;
import com.prepai.model.OverallStats;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ScorePoint;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsDaoTest {

    private DatabaseManager dbManager;
    private UserDao userDao;
    private QuizAttemptDao quizAttemptDao;
    private AnalyticsDao analyticsDao;

    private User testUser;
    private int attemptId1;
    private int attemptId2;
    private int attemptId3;

    @BeforeEach
    void setupFixture(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("analytics_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        analyticsDao = new SqliteAnalyticsDao(dbManager, quizAttemptDao);

        testUser = userDao.insert("David Analytics", "david@university.edu", "hash", TimeUtil.nowUtc());

        QuizAttempt a1 = new QuizAttempt(
                0, testUser.getId(), Difficulty.EASY, 5, 375, 120,
                4, 1, 0, 80.0, false, "2026-11-01T10:00:00Z"
        );
        List<AttemptAnswer> ans1 = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 3, 3, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 4, 4, AnswerOption.D, true),
                new AttemptAnswer(0, 0, 5, 5, AnswerOption.B, false)
        );
        attemptId1 = quizAttemptDao.saveAttempt(a1, Set.of(1), ans1);

        QuizAttempt a2 = new QuizAttempt(
                0, testUser.getId(), Difficulty.MEDIUM, 4, 300, 200,
                2, 1, 1, 50.0, true, "2026-11-04T12:00:00Z"
        );
        List<AttemptAnswer> ans2 = List.of(
                new AttemptAnswer(0, 0, 31, 1, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 32, 2, AnswerOption.D, true),
                new AttemptAnswer(0, 0, 33, 3, AnswerOption.A, false),
                new AttemptAnswer(0, 0, 34, 4, null, false)
        );
        attemptId2 = quizAttemptDao.saveAttempt(a2, Set.of(2), ans2);

        QuizAttempt a3 = new QuizAttempt(
                0, testUser.getId(), Difficulty.HARD, 3, 225, 150,
                3, 0, 0, 100.0, false, "2026-11-07T18:00:00Z"
        );
        List<AttemptAnswer> ans3 = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 31, 2, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 61, 3, AnswerOption.A, true)
        );
        attemptId3 = quizAttemptDao.saveAttempt(a3, Set.of(1, 2, 3), ans3);
    }

    @Test
    void testOverallStats() throws DatabaseException {
        OverallStats stats = analyticsDao.overallStats(testUser.getId());

        assertEquals(3, stats.attemptsCount());
        assertEquals(11, stats.questionsAnswered(), "(4+1) + (2+1) + (3+0) = 11 answered");
        assertEquals((80.0 + 50.0 + 100.0) / 3.0, stats.averageScore(), 0.001);
        assertEquals(100.0, stats.bestScore(), 0.001);
    }

    @Test
    void testAverageScoreExcludingPriorOnly() throws DatabaseException {
        OptionalDouble avgBeforeFirst = analyticsDao.averageScoreExcluding(testUser.getId(), attemptId1);
        assertTrue(avgBeforeFirst.isEmpty(), "No prior attempts exist before attemptId1");

        OptionalDouble avgBeforeSecond = analyticsDao.averageScoreExcluding(testUser.getId(), attemptId2);
        assertTrue(avgBeforeSecond.isPresent());
        assertEquals(80.0, avgBeforeSecond.getAsDouble(), 0.001);

        OptionalDouble avgBeforeThird = analyticsDao.averageScoreExcluding(testUser.getId(), attemptId3);
        assertTrue(avgBeforeThird.isPresent());
        assertEquals((80.0 + 50.0) / 2.0, avgBeforeThird.getAsDouble(), 0.001);
    }

    @Test
    void testRecentScoresInChronologicalOrder() throws DatabaseException {
        List<ScorePoint> points = analyticsDao.recentScores(testUser.getId(), 2);
        assertEquals(2, points.size());
        assertEquals(attemptId2, points.get(0).attemptId());
        assertEquals(50.0, points.get(0).scorePercent());
        assertEquals(attemptId3, points.get(1).attemptId());
        assertEquals(100.0, points.get(1).scorePercent());
    }

    @Test
    void testCategoryPerformanceExcludesUnanswered() throws DatabaseException {
        List<CategoryPerformance> perfs = analyticsDao.categoryPerformance(testUser.getId());
        assertEquals(8, perfs.size());

        CategoryPerformance cat2 = perfs.stream()
                .filter(c -> c.categoryId() == 2)
                .findFirst()
                .orElseThrow();

        assertEquals(4, cat2.answered(), "Question with null selectedOption must be excluded from answered");
        assertEquals(3, cat2.correct());
        assertEquals(75.0, cat2.getAccuracyPercent(), 0.001);
    }

    @Test
    void testQuestionsAnsweredSinceWithCutoff() throws DatabaseException {
        int countAll = analyticsDao.questionsAnsweredSince(testUser.getId(), "2026-10-31T00:00:00Z");
        assertEquals(11, countAll);

        int countRecent = analyticsDao.questionsAnsweredSince(testUser.getId(), "2026-11-05T00:00:00Z");
        assertEquals(3, countRecent, "Only attempt 3 occurred after Nov 5");
    }

    @Test
    void testFindPageFilteringAndSorting() throws DatabaseException {
        List<AttemptSummary> hardOnly = quizAttemptDao.findPage(
                testUser.getId(), null, Difficulty.HARD, AttemptSort.DATE, SortDirection.DESC, 1, 10);
        assertEquals(1, hardOnly.size());
        assertEquals(attemptId3, hardOnly.get(0).id());

        List<AttemptSummary> byScoreDesc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.SCORE, SortDirection.DESC, 1, 10);
        assertEquals(3, byScoreDesc.size());
        assertEquals(attemptId3, byScoreDesc.get(0).id());
        assertEquals(attemptId1, byScoreDesc.get(1).id());
        assertEquals(attemptId2, byScoreDesc.get(2).id());
    }

    @Test
    void testConsistencySumCategoryPerformanceEqualsOverallAnswered() throws DatabaseException {
        OverallStats stats = analyticsDao.overallStats(testUser.getId());
        List<CategoryPerformance> perfs = analyticsDao.categoryPerformance(testUser.getId());
        int sumPerfAnswered = perfs.stream().mapToInt(CategoryPerformance::answered).sum();
        assertEquals(stats.questionsAnswered(), sumPerfAnswered);
    }

    @Test
    void testCategoryPerformanceStrictSortOrder() throws DatabaseException {
        List<CategoryPerformance> perfs = analyticsDao.categoryPerformance(testUser.getId());
        assertEquals(8, perfs.size());
        for (int i = 0; i < perfs.size(); i++) {
            assertEquals(i + 1, perfs.get(i).categoryId());
        }
    }

    @Test
    void testBestAttemptTieBreakSubmittedAtDesc() throws DatabaseException {
        QuizAttempt tieAttempt = new QuizAttempt(
                0, testUser.getId(), Difficulty.HARD, 3, 225, 150,
                3, 0, 0, 100.0, false, "2026-11-08T09:00:00Z"
        );
        List<AttemptAnswer> ansTie = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 31, 2, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 61, 3, AnswerOption.A, true)
        );
        int tieId = quizAttemptDao.saveAttempt(tieAttempt, Set.of(1, 2, 3), ansTie);

        List<AttemptSummary> top = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.SCORE, SortDirection.DESC, 1, 10);

        assertEquals(tieId, top.get(0).id());
        assertEquals(attemptId3, top.get(1).id());
    }

    @Test
    void testA1OverallStatsRegressionFixture() throws DatabaseException {
        User u = userDao.insert("A1 Student", "a1@university.edu", "hash", TimeUtil.nowUtc());

        QuizAttempt attemptA = new QuizAttempt(
                0, u.getId(), Difficulty.EASY, 10, 600, 300,
                10, 0, 0, 100.0, false, "2026-11-08T01:00:00Z"
        );
        List<AttemptAnswer> answersA = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            answersA.add(new AttemptAnswer(0, 0, 1, i, AnswerOption.A, true));
        }
        quizAttemptDao.saveAttempt(attemptA, Set.of(1), answersA);

        QuizAttempt attemptB = new QuizAttempt(
                0, u.getId(), Difficulty.MEDIUM, 30, 1800, 900,
                0, 30, 0, 0.0, false, "2026-11-08T02:00:00Z"
        );
        List<AttemptAnswer> answersB = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            answersB.add(new AttemptAnswer(0, 0, 1, i, AnswerOption.B, false));
        }
        quizAttemptDao.saveAttempt(attemptB, Set.of(1), answersB);

        QuizAttempt attemptC = new QuizAttempt(
                0, u.getId(), Difficulty.HARD, 20, 1200, 1200,
                0, 0, 20, 0.0, true, "2026-11-08T03:00:00Z"
        );
        List<AttemptAnswer> answersC = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            answersC.add(new AttemptAnswer(0, 0, 1, i, null, false));
        }
        quizAttemptDao.saveAttempt(attemptC, Set.of(1), answersC);

        OverallStats stats = analyticsDao.overallStats(u.getId());
        assertEquals(3, stats.quizzesTaken());
        assertEquals(3, stats.attemptsCount());
        assertEquals(40, stats.questionsAnswered());
        assertEquals((100.0 + 0.0 + 0.0) / 3.0, stats.averageScore(), 0.01);
        assertEquals(100.0, stats.bestScore(), 0.001);
    }

    @Test
    void testDashboardAndPastAttemptsSummaryStripConsistency() throws DatabaseException {
        OverallStats stats = analyticsDao.overallStats(testUser.getId());
        int pastAttemptsQuizzes = quizAttemptDao.countFiltered(testUser.getId(), null, null);
        assertEquals(pastAttemptsQuizzes, stats.quizzesTaken());
    }

    @Test
    void testAllScoresReturnsAllInChronologicalOrder() throws DatabaseException {
        List<ScorePoint> all = analyticsDao.allScores(testUser.getId());
        assertEquals(3, all.size());
        for (int i = 0; i < all.size() - 1; i++) {
            assertTrue(all.get(i).submittedAt().compareTo(all.get(i + 1).submittedAt()) <= 0);
        }
    }
}
