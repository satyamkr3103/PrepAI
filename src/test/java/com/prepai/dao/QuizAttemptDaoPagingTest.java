package com.prepai.dao;

import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizAttempt;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class QuizAttemptDaoPagingTest {

    private DatabaseManager dbManager;
    private UserDao userDao;
    private QuizAttemptDao quizAttemptDao;
    private User testUser;

    @BeforeEach
    void setup(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("paging_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        testUser = userDao.insert("Paging Student", "paging@univ.edu", "hash", TimeUtil.nowUtc());

        saveAttempt(Difficulty.EASY, Set.of(1), 80.0, 8, 120, "2026-11-01T10:00:00Z");
        saveAttempt(Difficulty.HARD, Set.of(2), 60.0, 6, 240, "2026-11-02T10:00:00Z");
        saveAttempt(Difficulty.MEDIUM, Set.of(1, 2), 90.0, 9, 180, "2026-11-03T10:00:00Z");
        saveAttempt(Difficulty.EASY, Set.of(3), 50.0, 5, 100, "2026-11-04T10:00:00Z");
        saveAttempt(Difficulty.MEDIUM, Set.of(1), 70.0, 7, 150, "2026-11-05T10:00:00Z");
        saveAttempt(Difficulty.HARD, Set.of(4), 100.0, 10, 300, "2026-11-06T10:00:00Z");
    }

    private int saveAttempt(Difficulty difficulty, Set<Integer> catIds, double score, int correct, int timeTaken, String submittedAt) throws DatabaseException {
        QuizAttempt qa = new QuizAttempt(
                0, testUser.getId(), difficulty, 10, 600, timeTaken,
                correct, 10 - correct, 0, score, false, submittedAt
        );
        List<AttemptAnswer> ans = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true)
        );
        return quizAttemptDao.saveAttempt(qa, catIds, ans);
    }

    @Test
    void testCategoryFilter() throws DatabaseException {
        List<AttemptSummary> cat1Attempts = quizAttemptDao.findPage(
                testUser.getId(), 1, null, AttemptSort.DATE, SortDirection.DESC, 1, 10
        );
        assertEquals(3, cat1Attempts.size());
        int count1 = quizAttemptDao.countFiltered(testUser.getId(), 1, null);
        assertEquals(3, count1);

        List<AttemptSummary> cat4Attempts = quizAttemptDao.findPage(
                testUser.getId(), 4, null, AttemptSort.DATE, SortDirection.DESC, 1, 10
        );
        assertEquals(1, cat4Attempts.size());
    }

    @Test
    void testDifficultyFilter() throws DatabaseException {
        List<AttemptSummary> easyAttempts = quizAttemptDao.findPage(
                testUser.getId(), null, Difficulty.EASY, AttemptSort.DATE, SortDirection.DESC, 1, 10
        );
        assertEquals(2, easyAttempts.size());
        int count = quizAttemptDao.countFiltered(testUser.getId(), null, Difficulty.EASY);
        assertEquals(2, count);
    }

    @Test
    void testEverySortInBothDirections() throws DatabaseException {
        List<AttemptSummary> dateDesc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.DATE, SortDirection.DESC, 1, 10
        );
        assertTrue(dateDesc.get(0).submittedAt().compareTo(dateDesc.get(1).submittedAt()) >= 0);

        List<AttemptSummary> dateAsc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.DATE, SortDirection.ASC, 1, 10
        );
        assertTrue(dateAsc.get(0).submittedAt().compareTo(dateAsc.get(1).submittedAt()) <= 0);

        List<AttemptSummary> diffAsc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.DIFFICULTY, SortDirection.ASC, 1, 10
        );
        assertEquals(Difficulty.EASY, diffAsc.get(0).difficulty());
        assertEquals(Difficulty.HARD, diffAsc.get(diffAsc.size() - 1).difficulty());

        List<AttemptSummary> diffDesc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.DIFFICULTY, SortDirection.DESC, 1, 10
        );
        assertEquals(Difficulty.HARD, diffDesc.get(0).difficulty());
        assertEquals(Difficulty.EASY, diffDesc.get(diffDesc.size() - 1).difficulty());

        List<AttemptSummary> scoreDesc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.SCORE, SortDirection.DESC, 1, 10
        );
        assertEquals(100.0, scoreDesc.get(0).scorePercent());

        List<AttemptSummary> scoreAsc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.SCORE, SortDirection.ASC, 1, 10
        );
        assertEquals(50.0, scoreAsc.get(0).scorePercent());

        List<AttemptSummary> correctDesc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.CORRECT, SortDirection.DESC, 1, 10
        );
        assertEquals(10, correctDesc.get(0).correct());

        List<AttemptSummary> correctAsc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.CORRECT, SortDirection.ASC, 1, 10
        );
        assertEquals(5, correctAsc.get(0).correct());

        List<AttemptSummary> timeDesc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.TIME, SortDirection.DESC, 1, 10
        );
        assertEquals(300, timeDesc.get(0).timeTaken());

        List<AttemptSummary> timeAsc = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.TIME, SortDirection.ASC, 1, 10
        );
        assertEquals(100, timeAsc.get(0).timeTaken());
    }

    @Test
    void testStablePagingAcrossPagesWithEqualScores() throws DatabaseException {
        saveAttempt(Difficulty.MEDIUM, Set.of(1), 75.0, 7, 140, "2026-11-07T10:00:00Z");
        saveAttempt(Difficulty.MEDIUM, Set.of(1), 75.0, 7, 140, "2026-11-08T10:00:00Z");
        saveAttempt(Difficulty.MEDIUM, Set.of(1), 75.0, 7, 140, "2026-11-09T10:00:00Z");
        saveAttempt(Difficulty.MEDIUM, Set.of(1), 75.0, 7, 140, "2026-11-10T10:00:00Z");

        List<AttemptSummary> page1 = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.SCORE, SortDirection.DESC, 1, 4
        );
        List<AttemptSummary> page2 = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.SCORE, SortDirection.DESC, 2, 4
        );

        assertEquals(4, page1.size());
        assertEquals(4, page2.size());
        for (AttemptSummary a1 : page1) {
            for (AttemptSummary a2 : page2) {
                assertNotEquals(a1.id(), a2.id());
            }
        }
    }

    @Test
    void testCountMatchesFilter() throws DatabaseException {
        int total = quizAttemptDao.countFiltered(testUser.getId(), null, null);
        assertEquals(6, total);

        int filtered = quizAttemptDao.countFiltered(testUser.getId(), 2, Difficulty.MEDIUM);
        assertEquals(1, filtered);
    }

    @Test
    void testPageClamp() throws DatabaseException {
        List<AttemptSummary> outOfBounds = quizAttemptDao.findPage(
                testUser.getId(), null, null, AttemptSort.DATE, SortDirection.DESC, 99, 10
        );
        assertTrue(outOfBounds.isEmpty());
    }
}

