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
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DashboardServiceTest {

    private DatabaseManager dbManager;
    private UserDao userDao;
    private QuizAttemptDao quizAttemptDao;
    private AnalyticsDao analyticsDao;
    private CategoryDao categoryDao;
    private DashboardService dashboardService;

    @BeforeEach
    public void setup(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("dashboard_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        analyticsDao = new SqliteAnalyticsDao(dbManager, quizAttemptDao);
        categoryDao = new SqliteCategoryDao(dbManager);
        dashboardService = new DashboardService(analyticsDao, quizAttemptDao, categoryDao);
    }

    @Test
    public void testNewUserDashboard() throws DatabaseException {
        User newUser = userDao.insert("New User", "new@example.com", "hash", TimeUtil.nowUtc());
        DashboardService.DashboardData data = dashboardService.loadDashboard(newUser.getId());

        assertNotNull(data);
        assertEquals(0, data.overallStats().attemptsCount());
        assertEquals(0, data.overallStats().questionsAnswered());
        assertEquals(0.0, data.overallStats().averageScore(), 0.0001);
        assertEquals(0, data.questionsAnsweredLast7Days());
        assertTrue(data.scoreHistory().isEmpty());
        assertTrue(data.recentAttempts().isEmpty());
        assertNull(data.bestAttempt());

        assertEquals(8, data.subjectMap().size());
        for (DashboardService.SubjectMapRow row : data.subjectMap()) {
            assertEquals(0, row.performance().answered());
            assertEquals(0, row.performance().correct());
            assertNull(row.tag());
        }
    }

    @Test
    public void testFixtureUserStatsAnd7DayCutoff() throws DatabaseException {
        User user = userDao.insert("Fixture User", "fixture@example.com", "hash", TimeUtil.nowUtc());

        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        String tenDaysAgo = now.minus(10, ChronoUnit.DAYS).toString();
        String threeDaysAgo = now.minus(3, ChronoUnit.DAYS).toString();
        String oneDayAgo = now.minus(1, ChronoUnit.DAYS).toString();

        saveAttempt(user.getId(), 10, 70.0, Difficulty.EASY, tenDaysAgo, Set.of(1), 7);
        saveAttempt(user.getId(), 10, 90.0, Difficulty.HARD, threeDaysAgo, Set.of(5), 9);
        saveAttempt(user.getId(), 10, 80.0, Difficulty.MEDIUM, oneDayAgo, Set.of(1, 5), 8);

        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());

        assertEquals(3, data.overallStats().attemptsCount());
        assertEquals(30, data.overallStats().questionsAnswered());
        assertEquals(80.0, data.overallStats().averageScore(), 0.0001);

        assertEquals(20, data.questionsAnsweredLast7Days());

        assertNotNull(data.bestAttempt());
        assertEquals(90.0, data.bestAttempt().scorePercent(), 0.0001);
        assertEquals(Difficulty.HARD, data.bestAttempt().difficulty());

        assertEquals(3, data.scoreHistory().size());
        assertEquals(1, data.scoreHistory().get(0).sequenceNumber());
        assertEquals(70.0, data.scoreHistory().get(0).scorePercent(), 0.0001);
        assertEquals(2, data.scoreHistory().get(1).sequenceNumber());
        assertEquals(90.0, data.scoreHistory().get(1).scorePercent(), 0.0001);
        assertEquals(3, data.scoreHistory().get(2).sequenceNumber());
        assertEquals(80.0, data.scoreHistory().get(2).scorePercent(), 0.0001);

        assertEquals(3, data.recentAttempts().size());
        assertEquals(80.0, data.recentAttempts().get(0).scorePercent(), 0.0001);
        assertEquals(90.0, data.recentAttempts().get(1).scorePercent(), 0.0001);
        assertEquals(70.0, data.recentAttempts().get(2).scorePercent(), 0.0001);
    }

    @Test
    public void testSubjectMapOrderingAndTagRules() throws DatabaseException {
        User user = userDao.insert("Subject User", "subject@example.com", "hash", TimeUtil.nowUtc());
        String ts = TimeUtil.nowUtc();

        saveAttempt(user.getId(), 10, 80.0, Difficulty.MEDIUM, ts, Set.of(5), 8);
        saveAttempt(user.getId(), 10, 60.0, Difficulty.MEDIUM, ts, Set.of(1), 6);
        saveAttempt(user.getId(), 10, 40.0, Difficulty.MEDIUM, ts, Set.of(4), 4);

        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());

        assertEquals(8, data.subjectMap().size());

        DashboardService.SubjectMapRow topRow = data.subjectMap().get(0);
        assertEquals("DBMS", topRow.performance().name());
        assertEquals(80.0, topRow.performance().getAccuracyPercent(), 0.0001);
        assertEquals("STRONGEST", topRow.tag());

        DashboardService.SubjectMapRow middleRow = data.subjectMap().get(1);
        assertEquals("Java", middleRow.performance().name());
        assertEquals(60.0, middleRow.performance().getAccuracyPercent(), 0.0001);
        assertNull(middleRow.tag());

        DashboardService.SubjectMapRow lowestEligibleRow = data.subjectMap().get(2);
        assertEquals("Algorithms", lowestEligibleRow.performance().name());
        assertEquals(40.0, lowestEligibleRow.performance().getAccuracyPercent(), 0.0001);
        assertEquals("NEEDS WORK", lowestEligibleRow.tag());

        for (int i = 3; i < 8; i++) {
            DashboardService.SubjectMapRow unattempted = data.subjectMap().get(i);
            assertEquals(0, unattempted.performance().answered());
            assertNull(unattempted.tag());
        }
    }

    @Test
    public void testSubjectMapFewerThanTwoEligible() throws DatabaseException {
        User user = userDao.insert("Single Eligible", "single@example.com", "hash", TimeUtil.nowUtc());
        String ts = TimeUtil.nowUtc();

        saveAttempt(user.getId(), 10, 90.0, Difficulty.MEDIUM, ts, Set.of(5), 9);
        saveAttempt(user.getId(), 4, 25.0, Difficulty.MEDIUM, ts, Set.of(1), 1);

        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());

        for (DashboardService.SubjectMapRow row : data.subjectMap()) {
            assertNull(row.tag());
        }
    }

    @Test
    public void testSubjectMapFewerThanFiveAnsweredNotEligibleForStrongest() throws DatabaseException {
        User user = userDao.insert("Small Count User", "small@example.com", "hash", TimeUtil.nowUtc());
        String ts = TimeUtil.nowUtc();

        saveAttempt(user.getId(), 4, 100.0, Difficulty.EASY, ts, Set.of(5), 4);
        saveAttempt(user.getId(), 10, 70.0, Difficulty.MEDIUM, ts, Set.of(1), 7);
        saveAttempt(user.getId(), 10, 50.0, Difficulty.HARD, ts, Set.of(4), 5);

        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());

        DashboardService.SubjectMapRow row0 = data.subjectMap().get(0);
        assertEquals("DBMS", row0.performance().name());
        assertEquals(100.0, row0.performance().getAccuracyPercent(), 0.0001);
        assertNull(row0.tag());

        DashboardService.SubjectMapRow row1 = data.subjectMap().get(1);
        assertEquals("Java", row1.performance().name());
        assertEquals("STRONGEST", row1.tag());

        DashboardService.SubjectMapRow row2 = data.subjectMap().get(2);
        assertEquals("Algorithms", row2.performance().name());
        assertEquals("NEEDS WORK", row2.tag());
    }

    @Test
    public void testSequenceNumberingWithTwentyThreeAttempts() throws DatabaseException {
        User user = userDao.insert("TwentyThree User", "twentythree@example.com", "hash", TimeUtil.nowUtc());
        Instant baseTime = Instant.parse("2026-08-01T10:00:00Z");

        for (int i = 1; i <= 23; i++) {
            String ts = baseTime.plus(i, ChronoUnit.DAYS).toString();
            saveAttempt(user.getId(), 10, 60.0 + (i % 30), Difficulty.MEDIUM, ts, Set.of(1), 6);
        }

        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());
        assertEquals(23, data.overallStats().attemptsCount());
        assertEquals(10, data.scoreHistory().size());
        for (int i = 0; i < 10; i++) {
            assertEquals(14 + i, data.scoreHistory().get(i).sequenceNumber());
        }
    }

    @Test
    public void testSubjectMapUnattemptedSortOrder() throws DatabaseException {
        User user = userDao.insert("SortOrder User", "sortorder@example.com", "hash", TimeUtil.nowUtc());
        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());

        assertEquals(8, data.subjectMap().size());
        List<String> expectedNames = List.of(
                "Java", "OOP", "DSA", "Algorithms", "DBMS",
                "Operating Systems", "Computer Networks", "Aptitude"
        );
        for (int i = 0; i < 8; i++) {
            assertEquals(expectedNames.get(i), data.subjectMap().get(i).performance().name());
        }
    }

    @Test
    public void testBestAttemptTieBreakBySubmittedAtDesc() throws DatabaseException {
        User user = userDao.insert("TieBreak User", "tiebreak@example.com", "hash", TimeUtil.nowUtc());
        saveAttempt(user.getId(), 10, 100.0, Difficulty.HARD, "2026-09-01T10:00:00Z", Set.of(1), 10);
        saveAttempt(user.getId(), 10, 100.0, Difficulty.HARD, "2026-09-08T10:00:00Z", Set.of(5), 10);
        saveAttempt(user.getId(), 10, 90.0, Difficulty.HARD, "2026-09-09T10:00:00Z", Set.of(2), 9);

        DashboardService.DashboardData data = dashboardService.loadDashboard(user.getId());
        assertNotNull(data.bestAttempt());
        assertEquals("2026-09-08T10:00:00Z", data.bestAttempt().submittedAt());
        assertEquals(100.0, data.bestAttempt().scorePercent(), 0.0001);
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