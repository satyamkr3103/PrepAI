package com.prepai.service;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.dao.UserDao;
import com.prepai.dao.sqlite.SqliteAnalyticsDao;
import com.prepai.dao.sqlite.SqliteCategoryDao;
import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizAttempt;
import com.prepai.model.User;
import com.prepai.service.PracticeService.PracticeCategoryItem;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PracticeServiceTest {

    private DatabaseManager dbManager;
    private CategoryDao categoryDao;
    private AnalyticsDao analyticsDao;
    private QuizAttemptDao quizAttemptDao;
    private UserDao userDao;
    private PracticeService practiceService;
    private User testUser;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("practice_service_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        categoryDao = new SqliteCategoryDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        analyticsDao = new SqliteAnalyticsDao(dbManager, quizAttemptDao);
        userDao = new SqliteUserDao(dbManager);
        practiceService = new PracticeService(categoryDao, analyticsDao);

        testUser = userDao.insert("Practice User", "practice@university.edu", "hash", TimeUtil.nowUtc());
    }

    @Test
    void testCategoriesReturnedInStrictSortOrder() throws DatabaseException {
        List<PracticeCategoryItem> items = practiceService.loadPractice(testUser.getId());
        assertEquals(8, items.size());

        List<String> expectedOrder = List.of(
                "Java", "OOP", "DSA", "Algorithms", "DBMS",
                "Operating Systems", "Computer Networks", "Aptitude"
        );

        for (int i = 0; i < 8; i++) {
            assertEquals(expectedOrder.get(i), items.get(i).name());
            assertEquals(i + 1, items.get(i).sortOrder());
        }
    }

    @Test
    void testQuestionCountsPerDifficulty() throws DatabaseException {
        List<PracticeCategoryItem> items = practiceService.loadPractice(testUser.getId());

        for (PracticeCategoryItem item : items) {
            assertEquals(10, item.getCountFor(Difficulty.EASY));
            assertEquals(10, item.getCountFor(Difficulty.MEDIUM));
            assertEquals(10, item.getCountFor(Difficulty.HARD));
        }
    }

    @Test
    void testAccuracyAndUnattemptedStatus() throws DatabaseException {
        QuizAttempt attempt = new QuizAttempt(
                0, testUser.getId(), Difficulty.EASY, 5, 375, 120,
                4, 1, 0, 80.0, false, TimeUtil.nowUtc()
        );
        List<AttemptAnswer> answers = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 3, 3, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 4, 4, AnswerOption.D, true),
                new AttemptAnswer(0, 0, 5, 5, AnswerOption.B, false)
        );
        quizAttemptDao.saveAttempt(attempt, Set.of(1), answers);

        List<PracticeCategoryItem> items = practiceService.loadPractice(testUser.getId());

        PracticeCategoryItem javaItem = items.get(0);
        assertEquals("Java", javaItem.name());
        assertTrue(javaItem.isAttempted());
        assertEquals(5, javaItem.answered());
        assertEquals(4, javaItem.correct());
        assertEquals(80.0, javaItem.getAccuracyPercent(), 0.001);

        for (int i = 1; i < items.size(); i++) {
            PracticeCategoryItem unattempted = items.get(i);
            assertFalse(unattempted.isAttempted());
            assertEquals(0, unattempted.answered());
            assertEquals(0, unattempted.correct());
            assertEquals(0.0, unattempted.getAccuracyPercent(), 0.001);
        }
    }
}

