package com.prepai.controller.quiz;

import com.prepai.dao.QuizAttemptDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
import com.prepai.model.ReviewItem;
import com.prepai.model.SortDirection;
import com.prepai.service.QuizService;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SaveFailureRetryTest {

    private static class FlakyQuizAttemptDaoStub implements QuizAttemptDao {
        private final AtomicInteger attemptsMade = new AtomicInteger(0);
        private final List<QuizAttempt> storedAttempts = new ArrayList<>();

        @Override
        public int saveAttempt(QuizAttempt attempt, Set<Integer> categoryIds, List<AttemptAnswer> answers) throws DatabaseException {
            int attemptNum = attemptsMade.incrementAndGet();
            if (attemptNum == 1) {
                throw new DatabaseException("Disk I/O error on first save attempt");
            }
            storedAttempts.add(attempt);
            return 42;
        }

        @Override
        public Optional<QuizAttempt> findById(int id) {
            return Optional.empty();
        }

        @Override
        public List<AttemptSummary> findPage(int userId, Integer categoryId, Difficulty difficulty,
                                            AttemptSort sort, SortDirection direction, int page, int pageSize) {
            return List.of();
        }

        @Override
        public int countFiltered(int userId, Integer categoryId, Difficulty difficulty) {
            return storedAttempts.size();
        }

        @Override
        public List<ReviewItem> findReviewItems(int attemptId) {
            return List.of();
        }

        @Override
        public List<String> findCategoryNamesByAttemptId(int attemptId) {
            return List.of();
        }

        @Override
        public Set<Integer> findCategoryIdsByAttemptId(int attemptId) {
            return Set.of();
        }

        public int getStoredCount() {
            return storedAttempts.size();
        }
    }

    @Test
    void testSaveFailureAnswersSurviveAndGuardTransitions() throws DatabaseException {
        com.prepai.dao.QuestionDao questionDao = new com.prepai.dao.QuestionDao() {
            @Override
            public List<McqQuestion> findByCategoriesAndDifficulty(Set<Integer> categoryIds, Difficulty difficulty) {
                return List.of();
            }

            @Override
            public int countAvailable(Set<Integer> categoryIds, Difficulty difficulty) {
                return 0;
            }
        };

        FlakyQuizAttemptDaoStub stubDao = new FlakyQuizAttemptDaoStub();
        QuizService quizService = new QuizService(questionDao, stubDao);
        SubmitGuard guard = new SubmitGuard();

        assertEquals(SubmitGuard.State.IDLE, guard.getState());

        List<McqQuestion> questions = List.of(
                new McqQuestion(1, 1, Difficulty.EASY, "Q1 text", "A", "B", "C", "D", AnswerOption.A, "Exp 1")
        );
        QuizSetup setup = new QuizSetup(Set.of(1), Difficulty.EASY, 1);
        QuizSession session = new QuizSession(questions, setup, 75);
        session.select(1, AnswerOption.B);

        Map<Integer, AnswerOption> snapshot = session.getAnswersSnapshot();
        assertEquals(AnswerOption.B, snapshot.get(1));

        QuizService.AttemptSubmission submission = quizService.buildAttempt(session, snapshot, 1, false, 12, TimeUtil.nowUtc());
        assertNotNull(submission);
        assertEquals(1, submission.answers().size());
        assertEquals(AnswerOption.B, submission.answers().get(0).getSelectedOption());

        assertTrue(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVING, guard.getState());

        assertThrows(DatabaseException.class, () -> quizService.submit(submission));
        guard.markFailed();
        assertEquals(SubmitGuard.State.FAILED, guard.getState());

        assertEquals(0, stubDao.getStoredCount());
        assertEquals(AnswerOption.B, session.getSelectedAnswer(1));
        assertEquals(AnswerOption.B, submission.answers().get(0).getSelectedOption());

        assertTrue(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVING, guard.getState());

        int generatedId = quizService.submit(submission);
        assertEquals(42, generatedId);
        guard.markSaved();
        assertEquals(SubmitGuard.State.SAVED, guard.getState());

        assertEquals(1, stubDao.getStoredCount());

        assertFalse(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVED, guard.getState());
    }
}
