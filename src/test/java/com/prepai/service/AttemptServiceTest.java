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
import com.prepai.exception.QuizException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.Difficulty;
import com.prepai.model.HistoryPage;
import com.prepai.model.HistoryQuery;
import com.prepai.model.PositionResult;
import com.prepai.model.QuestionResultStatus;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ResultData;
import com.prepai.model.ReviewData;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.util.Messages;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AttemptServiceTest {

    private DatabaseManager dbManager;
    private QuizAttemptDao quizAttemptDao;
    private AnalyticsDao analyticsDao;
    private CategoryDao categoryDao;
    private AttemptService attemptService;

    private User user1;
    private User user2;
    private int attemptId1;
    private int attemptId2;
    private int attemptId3;

    @BeforeEach
    void setup(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("attempt_service_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        UserDao userDao = new SqliteUserDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        analyticsDao = new SqliteAnalyticsDao(dbManager, quizAttemptDao);
        categoryDao = new SqliteCategoryDao(dbManager);
        attemptService = new AttemptService(quizAttemptDao, analyticsDao, categoryDao);

        user1 = userDao.insert("Student One", "student1@univ.edu", "hash1", TimeUtil.nowUtc());
        user2 = userDao.insert("Student Two", "student2@univ.edu", "hash2", TimeUtil.nowUtc());

        QuizAttempt a1 = new QuizAttempt(
                0, user1.getId(), Difficulty.EASY, 4, 300, 100,
                3, 1, 0, 75.0, false, "2026-11-01T10:00:00Z"
        );
        List<AttemptAnswer> ans1 = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 3, 3, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 4, 4, AnswerOption.B, false)
        );
        attemptId1 = quizAttemptDao.saveAttempt(a1, Set.of(1), ans1);

        QuizAttempt a2 = new QuizAttempt(
                0, user1.getId(), Difficulty.MEDIUM, 4, 300, 120,
                2, 1, 1, 50.0, true, "2026-11-02T10:00:00Z"
        );
        List<AttemptAnswer> ans2 = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 3, 3, AnswerOption.D, false),
                new AttemptAnswer(0, 0, 4, 4, null, false)
        );
        attemptId2 = quizAttemptDao.saveAttempt(a2, Set.of(1, 2), ans2);

        QuizAttempt a3 = new QuizAttempt(
                0, user1.getId(), Difficulty.HARD, 4, 300, 150,
                4, 0, 0, 100.0, false, "2026-11-02T10:00:00Z"
        );
        List<AttemptAnswer> ans3 = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 3, 3, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 4, 4, AnswerOption.D, true)
        );
        attemptId3 = quizAttemptDao.saveAttempt(a3, Set.of(2), ans3);
    }

    @Test
    void testAnotherUserAttemptRefused() {
        QuizException exResult = assertThrows(QuizException.class, () ->
                attemptService.loadResult(user2.getId(), attemptId1));
        assertEquals(Messages.NOT_FOUND, exResult.getMessage());

        QuizException exReview = assertThrows(QuizException.class, () ->
                attemptService.loadReview(user2.getId(), attemptId1));
        assertEquals(Messages.NOT_FOUND, exReview.getMessage());
    }

    @Test
    void testResultData() throws DatabaseException, QuizException {
        ResultData result = attemptService.loadResult(user1.getId(), attemptId2);
        assertEquals(50.0, result.summary().scorePercent());
        assertEquals(300, result.timeLimitSeconds());
        assertEquals(1, result.notAnsweredCount());

        List<PositionResult> statuses = result.questionStatuses();
        assertEquals(4, statuses.size());
        assertEquals(QuestionResultStatus.CORRECT, statuses.get(0).status());
        assertEquals(QuestionResultStatus.CORRECT, statuses.get(1).status());
        assertEquals(QuestionResultStatus.INCORRECT, statuses.get(2).status());
        assertEquals(QuestionResultStatus.NOT_ANSWERED, statuses.get(3).status());

        assertEquals(2, result.summary().categoryNames().size());
    }

    @Test
    void testFirstAttemptHasNoAverage() throws DatabaseException, QuizException {
        ResultData result = attemptService.loadResult(user1.getId(), attemptId1);
        assertTrue(result.priorAverage().isEmpty());
    }

    @Test
    void testPriorAverageWithAttemptsBeforeAfterAndSameTimestamp() throws DatabaseException, QuizException {
        ResultData resultA2 = attemptService.loadResult(user1.getId(), attemptId2);
        assertTrue(resultA2.priorAverage().isPresent());
        assertEquals(75.0, resultA2.priorAverage().getAsDouble());

        ResultData resultA3 = attemptService.loadResult(user1.getId(), attemptId3);
        assertTrue(resultA3.priorAverage().isPresent());
        assertEquals(62.5, resultA3.priorAverage().getAsDouble());
    }

    @Test
    void testPriorAverageDiscriminatingAgainstIdNotEqual(@TempDir Path tempDir) throws DatabaseException, QuizException {
        String dbPath = tempDir.resolve("discrim_test.db").toString();
        DatabaseManager dm = new DatabaseManager(dbPath);
        dm.initialize();
        UserDao ud = new SqliteUserDao(dm);
        QuizAttemptDao qad = new SqliteQuizAttemptDao(dm);
        AnalyticsDao ad = new SqliteAnalyticsDao(dm, qad);
        CategoryDao cd = new SqliteCategoryDao(dm);
        AttemptService service = new AttemptService(qad, ad, cd);

        User u = ud.insert("Discrim User", "discrim@univ.edu", "hash", TimeUtil.nowUtc());
        int id1 = qad.saveAttempt(new QuizAttempt(0, u.getId(), Difficulty.EASY, 10, 300, 100, 8, 2, 0, 80.0, false, "2026-11-01T10:00:00Z"), Set.of(1), List.of());
        int id2 = qad.saveAttempt(new QuizAttempt(0, u.getId(), Difficulty.MEDIUM, 10, 300, 120, 6, 4, 0, 60.0, false, "2026-11-02T10:00:00Z"), Set.of(1), List.of());
        int id3 = qad.saveAttempt(new QuizAttempt(0, u.getId(), Difficulty.HARD, 10, 300, 150, 10, 0, 0, 100.0, false, "2026-11-02T10:00:00Z"), Set.of(1), List.of());
        int id4 = qad.saveAttempt(new QuizAttempt(0, u.getId(), Difficulty.EASY, 10, 300, 100, 2, 8, 0, 20.0, false, "2026-11-03T10:00:00Z"), Set.of(1), List.of());

        ResultData res2 = service.loadResult(u.getId(), id2);
        assertTrue(res2.priorAverage().isPresent());
        assertEquals(80.0, res2.priorAverage().getAsDouble(), 0.001);

        ResultData res3 = service.loadResult(u.getId(), id3);
        assertTrue(res3.priorAverage().isPresent());
        assertEquals(70.0, res3.priorAverage().getAsDouble(), 0.001);
    }

    @Test
    void testReviewCountsSatisfyCorrectPlusIncorrectEqualsTotal() throws DatabaseException, QuizException {
        ReviewData review = attemptService.loadReview(user1.getId(), attemptId2);
        assertEquals(2, review.correctCount());
        assertEquals(2, review.incorrectCount());
        assertEquals(1, review.notAnsweredCount());
        assertEquals(4, review.summary().total());
        assertEquals(review.summary().total(), review.correctCount() + review.incorrectCount());
    }

    @Test
    void testNotAnsweredItemsMarkedAndCountAsIncorrect() throws DatabaseException, QuizException {
        ReviewData review = attemptService.loadReview(user1.getId(), attemptId2);
        assertEquals(4, review.items().size());
        assertFalse(review.items().get(3).isCorrect());
        assertEquals(null, review.items().get(3).selectedOption());
        assertEquals(1, review.notAnsweredCount());
    }

    @Test
    void testLoadHistoryPagingAndStats() throws DatabaseException {
        HistoryQuery query = new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 2);
        HistoryPage page = attemptService.loadHistory(user1.getId(), query);

        assertEquals(3, page.totalFiltered());
        assertEquals(2, page.rows().size());
        assertEquals(1, page.page());
        assertEquals(2, page.pageCount());
        assertEquals(3, page.overallStats().attemptsCount());
    }
}

