package com.prepai.database;

import com.prepai.config.AppContext;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ReviewItem;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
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
}