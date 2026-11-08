package com.prepai.dao;

import com.prepai.dao.sqlite.SqliteCategoryDao;
import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.dao.sqlite.SqliteUserPreferenceDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizAttempt;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DaoIntegrityTest {

    private DatabaseManager dbManager;
    private UserDao userDao;
    private QuizAttemptDao quizAttemptDao;
    private UserPreferenceDao userPreferenceDao;

    @BeforeEach
    void setup(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("dao_integrity.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        userPreferenceDao = new SqliteUserPreferenceDao(dbManager);
    }

    @Test
    void testEmailUniquenessIsCaseInsensitive() throws DatabaseException {
        userDao.insert("Alice Student", "alice@university.edu", "hash1", TimeUtil.nowUtc());

        assertTrue(userDao.emailExists("ALICE@UNIVERSITY.EDU"));
        assertTrue(userDao.emailExists("alice@university.edu"));

        assertThrows(DatabaseException.class, () ->
                userDao.insert("Alice Copy", "ALICE@UNIVERSITY.EDU", "hash2", TimeUtil.nowUtc()));
    }

    @Test
    void testForeignKeyEnforcementOnNonExistentUser() {
        QuizAttempt invalidAttempt = new QuizAttempt(
                0, 99999, Difficulty.EASY, 10, 750, 300,
                8, 2, 0, 80.0, false, TimeUtil.nowUtc()
        );

        assertThrows(DatabaseException.class, () ->
                quizAttemptDao.saveAttempt(invalidAttempt, Set.of(1), List.of()));
    }

    @Test
    void testSaveAttemptRollbackOnAnswerFailure() throws DatabaseException {
        User user = userDao.insert("Bob Learner", "bob@university.edu", "hash", TimeUtil.nowUtc());

        QuizAttempt attempt = new QuizAttempt(
                0, user.getId(), Difficulty.MEDIUM, 2, 150, 80,
                1, 1, 0, 50.0, false, TimeUtil.nowUtc()
        );

        AttemptAnswer validAnswer = new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true);
        AttemptAnswer invalidAnswer = new AttemptAnswer(0, 0, 999999, 2, AnswerOption.B, false);

        assertThrows(DatabaseException.class, () ->
                quizAttemptDao.saveAttempt(attempt, Set.of(1), List.of(validAnswer, invalidAnswer)));

        int count = quizAttemptDao.countFiltered(user.getId(), null, null);
        assertEquals(0, count, "No orphan attempt record should exist after transaction rollback");
    }

    @Test
    void testThemePreferenceUpsert() throws DatabaseException {
        User user = userDao.insert("Charlie", "charlie@university.edu", "hash", TimeUtil.nowUtc());

        assertTrue(userPreferenceDao.getTheme(user.getId()).isEmpty());

        userPreferenceDao.saveTheme(user.getId(), "DARK");
        Optional<String> theme1 = userPreferenceDao.getTheme(user.getId());
        assertTrue(theme1.isPresent());
        assertEquals("DARK", theme1.get());

        userPreferenceDao.saveTheme(user.getId(), "LIGHT");
        Optional<String> theme2 = userPreferenceDao.getTheme(user.getId());
        assertTrue(theme2.isPresent());
        assertEquals("LIGHT", theme2.get());
    }

    @Test
    void testCategorySortOrder() throws DatabaseException {
        CategoryDao categoryDao = new SqliteCategoryDao(dbManager);
        List<Category> categories = categoryDao.findAll();
        assertEquals(8, categories.size());
        for (int i = 0; i < categories.size(); i++) {
            assertEquals(i + 1, categories.get(i).getSortOrder());
            assertEquals(i + 1, categories.get(i).getId());
        }
    }

    @Test
    void testBestAttemptTieBreak() throws DatabaseException {
        User user = userDao.insert("Tie User", "tie@university.edu", "hash", TimeUtil.nowUtc());
        QuizAttempt earlier = new QuizAttempt(
                0, user.getId(), Difficulty.MEDIUM, 10, 750, 300,
                10, 0, 0, 100.0, false, "2026-11-01T10:00:00Z"
        );
        int id1 = quizAttemptDao.saveAttempt(earlier, Set.of(1), List.of());

        QuizAttempt later = new QuizAttempt(
                0, user.getId(), Difficulty.HARD, 10, 750, 250,
                10, 0, 0, 100.0, false, "2026-11-05T10:00:00Z"
        );
        int id2 = quizAttemptDao.saveAttempt(later, Set.of(2), List.of());

        List<AttemptSummary> summaries = quizAttemptDao.findPage(
                user.getId(), null, null, AttemptSort.SCORE, SortDirection.DESC, 1, 10
        );
        assertEquals(2, summaries.size());
        assertEquals(id2, summaries.get(0).id());
        assertEquals(id1, summaries.get(1).id());
    }
}

