package com.prepai.service;

import com.prepai.config.AppConfig;
import com.prepai.dao.QuestionDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.QuizException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public class QuizService {

    public record PreparedQuiz(
            QuizSession session,
            int requestedCount,
            int actualCount
    ) {
        public boolean hasShortfall() {
            return actualCount < requestedCount;
        }
    }

    public record AttemptSubmission(
            QuizAttempt attempt,
            Set<Integer> categoryIds,
            List<AttemptAnswer> answers
    ) {
    }

    private final QuestionDao questionDao;
    private final QuizAttemptDao quizAttemptDao;
    private final Random random;

    public QuizService(QuestionDao questionDao, QuizAttemptDao quizAttemptDao) {
        this(questionDao, quizAttemptDao, new Random());
    }

    public QuizService(QuestionDao questionDao, QuizAttemptDao quizAttemptDao, Random random) {
        this.questionDao = Objects.requireNonNull(questionDao, "QuestionDao cannot be null");
        this.quizAttemptDao = Objects.requireNonNull(quizAttemptDao, "QuizAttemptDao cannot be null");
        this.random = Objects.requireNonNull(random, "Random cannot be null");
    }

    public PreparedQuiz prepare(QuizSetup setup) throws QuizException, DatabaseException {
        if (setup == null) {
            throw new QuizException("Quiz setup cannot be null");
        }
        if (setup.categoryIds() == null || setup.categoryIds().isEmpty()) {
            throw new QuizException("At least one subject must be selected.");
        }
        if (setup.difficulty() == null) {
            throw new QuizException("Difficulty must be selected.");
        }
        if (setup.questionCount() < AppConfig.MIN_QUESTIONS || setup.questionCount() > AppConfig.MAX_QUESTIONS) {
            throw new QuizException("Question count must be between " + AppConfig.MIN_QUESTIONS
                    + " and " + AppConfig.MAX_QUESTIONS + ".");
        }

        List<McqQuestion> available = questionDao.findByCategoriesAndDifficulty(
                setup.categoryIds(), setup.difficulty()
        );

        if (available == null || available.isEmpty()) {
            throw new QuizException("There are no questions for this selection.");
        }

        List<McqQuestion> pool = new ArrayList<>(available);
        Collections.shuffle(pool, random);

        int requestedCount = setup.questionCount();
        int actualCount = Math.min(requestedCount, pool.size());
        List<McqQuestion> chosen = pool.subList(0, actualCount);

        int timeLimitSeconds = actualCount * AppConfig.getSecondsPerQuestion();
        QuizSession session = new QuizSession(chosen, setup, timeLimitSeconds);

        return new PreparedQuiz(session, requestedCount, actualCount);
    }

    public AttemptSubmission buildAttempt(QuizSession session, Map<Integer, AnswerOption> answersSnapshot,
                                           int userId, boolean autoSubmitted, int elapsedSeconds,
                                           String submittedAtIso) {
        Objects.requireNonNull(session, "Session cannot be null");
        Map<Integer, AnswerOption> answers = (answersSnapshot != null) ? answersSnapshot : Map.of();

        List<McqQuestion> questions = session.getQuestions();
        List<AttemptAnswer> attemptAnswers = new ArrayList<>(questions.size());
        Set<Integer> categoryIds = new HashSet<>();

        for (int i = 0; i < questions.size(); i++) {
            McqQuestion q = questions.get(i);
            int pos = i + 1;
            categoryIds.add(q.getCategoryId());

            AnswerOption selected = answers.get(pos);
            boolean isCorrect = selected != null && selected == q.getCorrectOption();
            attemptAnswers.add(new AttemptAnswer(0, 0, q.getId(), pos, selected, isCorrect));
        }

        ScoreCalculator.ScoreResult score = ScoreCalculator.calculate(questions.size(), attemptAnswers);

        int limit = session.getTimeLimitSeconds();
        int timeTaken = autoSubmitted ? limit : Math.min(limit, Math.max(0, elapsedSeconds));

        String topic = (session.getSetup() != null) ? session.getSetup().topic() : null;
        QuizAttempt attempt = new QuizAttempt(
                0,
                userId,
                session.getSetup().difficulty(),
                questions.size(),
                limit,
                timeTaken,
                score.correctCount(),
                score.wrongCount(),
                score.unansweredCount(),
                score.scorePercent(),
                autoSubmitted,
                submittedAtIso,
                topic
        );

        return new AttemptSubmission(attempt, categoryIds, attemptAnswers);
    }

    public int submit(AttemptSubmission submission) throws DatabaseException {
        Objects.requireNonNull(submission, "Submission cannot be null");
        return quizAttemptDao.saveAttempt(
                submission.attempt(),
                submission.categoryIds(),
                submission.answers()
        );
    }
}

