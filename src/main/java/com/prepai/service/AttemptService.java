package com.prepai.service;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.QuizException;
import com.prepai.model.AttemptSummary;
import com.prepai.model.HistoryPage;
import com.prepai.model.HistoryQuery;
import com.prepai.model.OverallStats;
import com.prepai.model.PositionResult;
import com.prepai.model.QuestionResultStatus;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ResultData;
import com.prepai.model.ReviewData;
import com.prepai.model.ReviewItem;
import com.prepai.util.Messages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;

public class AttemptService {

    private final QuizAttemptDao quizAttemptDao;
    private final AnalyticsDao analyticsDao;
    private final CategoryDao categoryDao;

    public AttemptService(QuizAttemptDao quizAttemptDao, AnalyticsDao analyticsDao, CategoryDao categoryDao) {
        this.quizAttemptDao = quizAttemptDao;
        this.analyticsDao = analyticsDao;
        this.categoryDao = categoryDao;
    }

    public ResultData loadResult(int userId, int attemptId) throws DatabaseException, QuizException {
        QuizAttempt attempt = quizAttemptDao.findById(attemptId)
                .orElseThrow(() -> new QuizException(Messages.NOT_FOUND));
        if (attempt.getUserId() != userId) {
            throw new QuizException(Messages.NOT_FOUND);
        }

        List<ReviewItem> items = quizAttemptDao.findReviewItems(attemptId);
        List<PositionResult> statuses = new ArrayList<>();
        int notAnsweredCount = 0;
        for (ReviewItem it : items) {
            QuestionResultStatus status;
            if (it.selectedOption() == null) {
                status = QuestionResultStatus.NOT_ANSWERED;
                notAnsweredCount++;
            } else if (it.isCorrect()) {
                status = QuestionResultStatus.CORRECT;
            } else {
                status = QuestionResultStatus.INCORRECT;
            }
            statuses.add(new PositionResult(it.position(), status));
        }

        OptionalDouble priorAverage = analyticsDao.averageScoreExcluding(userId, attemptId);
        List<String> categoryNames = quizAttemptDao.findCategoryNamesByAttemptId(attemptId);
        AttemptSummary summary = new AttemptSummary(
                attempt.getId(),
                attempt.getSubmittedAt(),
                attempt.getDifficulty(),
                categoryNames,
                attempt.getCorrectCount(),
                attempt.getQuestionCount(),
                attempt.getScorePercent(),
                attempt.getTimeTakenSeconds(),
                attempt.isAutoSubmitted()
        );

        return new ResultData(summary, attempt.getTimeLimitSeconds(), notAnsweredCount, statuses, priorAverage);
    }

    public ReviewData loadReview(int userId, int attemptId) throws DatabaseException, QuizException {
        QuizAttempt attempt = quizAttemptDao.findById(attemptId)
                .orElseThrow(() -> new QuizException(Messages.NOT_FOUND));
        if (attempt.getUserId() != userId) {
            throw new QuizException(Messages.NOT_FOUND);
        }

        List<ReviewItem> items = quizAttemptDao.findReviewItems(attemptId);
        int correctCount = (int) items.stream().filter(ReviewItem::isCorrect).count();
        int notAnsweredCount = (int) items.stream().filter(it -> it.selectedOption() == null).count();
        int incorrectCount = items.size() - correctCount;

        List<String> categoryNames = quizAttemptDao.findCategoryNamesByAttemptId(attemptId);
        AttemptSummary summary = new AttemptSummary(
                attempt.getId(),
                attempt.getSubmittedAt(),
                attempt.getDifficulty(),
                categoryNames,
                attempt.getCorrectCount(),
                attempt.getQuestionCount(),
                attempt.getScorePercent(),
                attempt.getTimeTakenSeconds(),
                attempt.isAutoSubmitted()
        );

        return new ReviewData(summary, items, correctCount, incorrectCount, notAnsweredCount);
    }

    public HistoryPage loadHistory(int userId, HistoryQuery query) throws DatabaseException {
        int totalFiltered = quizAttemptDao.countFiltered(userId, query.categoryId(), query.difficulty());
        int pageSize = query.pageSize() > 0 ? query.pageSize() : 12;
        int pageCount = Math.max(1, (int) Math.ceil((double) totalFiltered / pageSize));
        int page = Math.min(Math.max(1, query.page()), pageCount);
        List<AttemptSummary> rows = (totalFiltered > 0)
                ? quizAttemptDao.findPage(userId, query.categoryId(), query.difficulty(), query.sort(), query.direction(), page, pageSize)
                : Collections.emptyList();
        OverallStats overallStats = analyticsDao.overallStats(userId);
        return new HistoryPage(rows, totalFiltered, page, pageCount, overallStats);
    }
}

