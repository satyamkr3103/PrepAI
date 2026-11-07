package com.prepai.service;

import com.prepai.dao.QuestionDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.dao.UserDao;
import com.prepai.dao.sqlite.SqliteQuestionDao;
import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.QuizException;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
import com.prepai.model.ReviewItem;
import com.prepai.model.User;
import com.prepai.service.QuizService.AttemptSubmission;
import com.prepai.service.QuizService.PreparedQuiz;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizServiceTest {

    private DatabaseManager dbManager;
    private QuestionDao questionDao;
    private QuizAttemptDao quizAttemptDao;
    private UserDao userDao;
    private QuizService quizService;
    private User testUser;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("quiz_service_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        questionDao = new SqliteQuestionDao(dbManager);
        quizAttemptDao = new SqliteQuizAttemptDao(dbManager);
        userDao = new SqliteUserDao(dbManager);
        quizService = new QuizService(questionDao, quizAttemptDao, new Random(42));

        testUser = userDao.insert("Quiz Candidate", "candidate@university.edu", "hash", TimeUtil.nowUtc());
    }

    @Test
    void testPrepareExactCountWhenAvailable() throws Exception {
        QuizSetup setup = new QuizSetup(Set.of(1, 2), Difficulty.EASY, 20);
        PreparedQuiz prepared = quizService.prepare(setup);

        assertNotNull(prepared);
        assertEquals(20, prepared.actualCount());
        assertEquals(20, prepared.requestedCount());
        assertFalse(prepared.hasShortfall());
        assertEquals(20, prepared.session().getTotalQuestions());
        assertEquals(20 * 75, prepared.session().getTimeLimitSeconds());
    }

    @Test
    void testPrepareBelongsToSelectedCategoriesAndDifficulty() throws Exception {
        QuizSetup setup = new QuizSetup(Set.of(1, 3), Difficulty.MEDIUM, 15);
        PreparedQuiz prepared = quizService.prepare(setup);

        for (McqQuestion q : prepared.session().getQuestions()) {
            assertTrue(Set.of(1, 3).contains(q.getCategoryId()));
            assertEquals(Difficulty.MEDIUM, q.getDifficulty());
        }
    }

    @Test
    void testPrepareNoDuplicates() throws Exception {
        QuizSetup setup = new QuizSetup(Set.of(1, 2, 3), Difficulty.HARD, 25);
        PreparedQuiz prepared = quizService.prepare(setup);

        Set<Integer> seenIds = new HashSet<>();
        for (McqQuestion q : prepared.session().getQuestions()) {
            assertTrue(seenIds.add(q.getId()), "Duplicate question found: " + q.getId());
        }
        assertEquals(25, seenIds.size());
    }

    @Test
    void testPrepareShortfallSingleSubject() throws Exception {
        QuizSetup setup = new QuizSetup(Set.of(1), Difficulty.EASY, 20);
        PreparedQuiz prepared = quizService.prepare(setup);

        assertEquals(20, prepared.requestedCount());
        assertEquals(10, prepared.actualCount());
        assertTrue(prepared.hasShortfall());
        assertEquals(10, prepared.session().getTotalQuestions());
        assertEquals(10 * 75, prepared.session().getTimeLimitSeconds());
    }

    @Test
    void testPrepareValidationExceptions() {
        assertThrows(QuizException.class, () -> quizService.prepare(null));

        QuizSetup emptyCats = new QuizSetup(Set.of(), Difficulty.EASY, 10);
        assertThrows(QuizException.class, () -> quizService.prepare(emptyCats));

        QuizSetup nullDiff = new QuizSetup(Set.of(1), null, 10);
        assertThrows(QuizException.class, () -> quizService.prepare(nullDiff));

        QuizSetup tooFew = new QuizSetup(Set.of(1), Difficulty.EASY, 4);
        assertThrows(QuizException.class, () -> quizService.prepare(tooFew));

        QuizSetup tooMany = new QuizSetup(Set.of(1), Difficulty.EASY, 35);
        assertThrows(QuizException.class, () -> quizService.prepare(tooMany));

        QuizSetup invalidCat = new QuizSetup(Set.of(999), Difficulty.EASY, 10);
        assertThrows(QuizException.class, () -> quizService.prepare(invalidCat));
    }

    @Test
    void testBuildAttemptAndSubmitEndToEnd() throws Exception {
        QuizSetup setup = new QuizSetup(Set.of(1), Difficulty.EASY, 10);
        PreparedQuiz prepared = quizService.prepare(setup);
        QuizSession session = prepared.session();

        List<McqQuestion> qs = session.getQuestions();
        Map<Integer, AnswerOption> answers = new HashMap<>();

        for (int i = 0; i < 6; i++) {
            answers.put(i + 1, qs.get(i).getCorrectOption());
        }
        for (int i = 6; i < 8; i++) {
            AnswerOption wrong = (qs.get(i).getCorrectOption() == AnswerOption.A) ? AnswerOption.B : AnswerOption.A;
            answers.put(i + 1, wrong);
        }

        String submittedAt = "2026-11-08T03:00:00Z";
        AttemptSubmission sub = quizService.buildAttempt(
                session, answers, testUser.getId(), false, 240, submittedAt
        );

        QuizAttempt attempt = sub.attempt();
        assertEquals(10, attempt.getQuestionCount());
        assertEquals(6, attempt.getCorrectCount());
        assertEquals(2, attempt.getWrongCount());
        assertEquals(2, attempt.getUnansweredCount());
        assertEquals(60.0, attempt.getScorePercent(), 0.001);
        assertEquals(240, attempt.getTimeTakenSeconds());
        assertFalse(attempt.isAutoSubmitted());

        int attemptId = quizService.submit(sub);
        assertTrue(attemptId > 0);

        Optional<QuizAttempt> loadedOpt = quizAttemptDao.findById(attemptId);
        assertTrue(loadedOpt.isPresent());
        QuizAttempt loaded = loadedOpt.get();
        assertEquals(attemptId, loaded.getId());
        assertEquals(60.0, loaded.getScorePercent(), 0.001);
        assertEquals(6, loaded.getCorrectCount());
        assertEquals(2, loaded.getWrongCount());
        assertEquals(2, loaded.getUnansweredCount());
        assertEquals(240, loaded.getTimeTakenSeconds());

        List<ReviewItem> items = quizAttemptDao.findReviewItems(attemptId);
        assertEquals(10, items.size());
        for (int i = 0; i < 10; i++) {
            ReviewItem item = items.get(i);
            assertEquals(i + 1, item.position());
            if (i < 6) {
                assertTrue(item.isCorrect());
                assertEquals(qs.get(i).getCorrectOption(), item.selectedOption());
            } else if (i < 8) {
                assertFalse(item.isCorrect());
                assertNotNull(item.selectedOption());
            } else {
                assertFalse(item.isCorrect());
                assertNull(item.selectedOption());
            }
        }
    }

    @Test
    void testAutoSubmittedClampsTimeToLimit() throws Exception {
        QuizSetup setup = new QuizSetup(Set.of(1), Difficulty.EASY, 5);
        PreparedQuiz prepared = quizService.prepare(setup);
        QuizSession session = prepared.session();

        AttemptSubmission sub = quizService.buildAttempt(
                session, Map.of(), testUser.getId(), true, 9999, TimeUtil.nowUtc()
        );

        assertTrue(sub.attempt().isAutoSubmitted());
        assertEquals(session.getTimeLimitSeconds(), sub.attempt().getTimeTakenSeconds());
        assertEquals(0, sub.attempt().getCorrectCount());
        assertEquals(5, sub.attempt().getUnansweredCount());
        assertEquals(0.0, sub.attempt().getScorePercent(), 0.001);
    }
}

