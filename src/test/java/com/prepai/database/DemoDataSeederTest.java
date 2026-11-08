package com.prepai.database;

import com.prepai.config.AppContext;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.McqQuestion;
import com.prepai.model.OverallStats;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ReviewItem;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DemoDataSeederTest {

    @Test
    public void testDemoDataSeederEndToEnd(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("demo_seeder_test.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        AppContext context = new AppContext(dbManager);

        boolean seededFirst = DemoDataSeeder.seed(context);
        assertTrue(seededFirst);

        Optional<User> demoUserOpt = context.getUserDao().findByEmail(DemoDataSeeder.DEMO_EMAIL);
        assertTrue(demoUserOpt.isPresent());
        User demoUser = demoUserOpt.get();
        assertEquals(DemoDataSeeder.DEMO_FULL_NAME, demoUser.getFullName());

        assertEquals(23, context.getQuizAttemptDao().countFiltered(demoUser.getId(), null, null));
        List<AttemptSummary> summaries = context.getQuizAttemptDao().findPage(
                demoUser.getId(), null, null, AttemptSort.DATE, SortDirection.DESC, 1, 100
        );
        assertEquals(23, summaries.size());

        for (AttemptSummary summary : summaries) {
            Optional<QuizAttempt> attOpt = context.getQuizAttemptDao().findById(summary.id());
            assertTrue(attOpt.isPresent());
            QuizAttempt att = attOpt.get();

            assertEquals(demoUser.getId(), att.getUserId());
            assertNotNull(att.getDifficulty());
            assertTrue(att.getQuestionCount() > 0);
            assertTrue(att.getTimeLimitSeconds() > 0);
            assertTrue(att.getTimeTakenSeconds() >= 0);
            assertTrue(att.getTimeTakenSeconds() <= att.getTimeLimitSeconds());
            assertTrue(att.getCorrectCount() >= 0);
            assertTrue(att.getWrongCount() >= 0);
            assertTrue(att.getUnansweredCount() >= 0);
            assertEquals(att.getQuestionCount(), att.getCorrectCount() + att.getWrongCount() + att.getUnansweredCount());
            assertTrue(att.getScorePercent() >= 0.0 && att.getScorePercent() <= 100.0);
            assertNotNull(att.getSubmittedAt());

            List<ReviewItem> items = context.getQuizAttemptDao().findReviewItems(att.getId());
            assertEquals(att.getQuestionCount(), items.size());

            int calculatedCorrect = 0;
            for (ReviewItem item : items) {
                McqQuestion question = item.question();
                assertNotNull(question);

                if (item.selectedOption() == null) {
                    assertFalse(item.isCorrect());
                } else if (item.selectedOption() == question.getCorrectOption()) {
                    assertTrue(item.isCorrect());
                    calculatedCorrect++;
                } else {
                    assertFalse(item.isCorrect());
                }
            }
            assertEquals(att.getCorrectCount(), calculatedCorrect);
        }

        boolean seededSecond = DemoDataSeeder.seed(context);
        assertFalse(seededSecond);

        assertEquals(23, context.getQuizAttemptDao().countFiltered(demoUser.getId(), null, null));
    }

    @Test
    public void testDemoDataConsistency(@TempDir Path tempDir) throws Exception {
        String dbPath = tempDir.resolve("demo_consistency.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();
        AppContext context = new AppContext(dbManager);
        DemoDataSeeder.seed(context);

        User demoUser = context.getUserDao().findByEmail(DemoDataSeeder.DEMO_EMAIL).orElseThrow();
        OverallStats stats = context.getAnalyticsDao().overallStats(demoUser.getId());

        List<CategoryPerformance> catPerf = context.getAnalyticsDao().categoryPerformance(demoUser.getId());
        int sumCatAnswered = 0;
        for (CategoryPerformance cp : catPerf) {
            sumCatAnswered += cp.answered();
        }

        String cutoff7Days = TimeUtil.cutoffDaysAgo(7);
        int answered7Days = context.getAnalyticsDao().questionsAnsweredSince(demoUser.getId(), cutoff7Days);

        int sumQuestionCount = 0;
        int sumUnanswered = 0;
        List<AttemptSummary> allAttempts = context.getQuizAttemptDao().findPage(demoUser.getId(), null, null, AttemptSort.DATE, SortDirection.DESC, 1, 100);
        for (AttemptSummary s : allAttempts) {
            QuizAttempt a = context.getQuizAttemptDao().findById(s.id()).orElseThrow();
            sumQuestionCount += a.getQuestionCount();
            sumUnanswered += a.getUnansweredCount();
        }

        System.out.println("DEMO STATS PRINT:");
        System.out.println("sum(question_count) = " + sumQuestionCount);
        System.out.println("answered = " + stats.questionsAnswered());
        System.out.println("unanswered = " + sumUnanswered);
        System.out.println("answered in the last 7 days = " + answered7Days);
        System.out.println("sum(categoryPerformance.answered) = " + sumCatAnswered);

        try (java.sql.Connection conn = dbManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(DISTINCT qaa.attempt_id), COUNT(qaa.id), "
                     + "COALESCE(AVG(qa.score_percent), 0.0), COALESCE(MAX(qa.score_percent), 0.0) "
                     + "FROM quiz_attempts qa "
                     + "LEFT JOIN attempt_answers qaa ON qa.id = qaa.attempt_id AND qaa.selected_option IS NOT NULL "
                     + "WHERE qa.user_id = ?")) {
            ps.setInt(1, demoUser.getId());
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("OLD (buggy): quizzes=" + rs.getInt(1) + ", answered=" + rs.getInt(2)
                            + ", avg=" + rs.getDouble(3) + ", best=" + rs.getDouble(4));
                }
            }
        }
        System.out.println("NEW (correct): quizzes=" + stats.quizzesTaken() + ", answered=" + stats.questionsAnswered()
                + ", avg=" + stats.averageScore() + ", best=" + stats.bestScore());

        assertEquals(stats.questionsAnswered(), sumCatAnswered);
        assertEquals(sumQuestionCount, stats.questionsAnswered() + sumUnanswered);
    }
}