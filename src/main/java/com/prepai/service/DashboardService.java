package com.prepai.service;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Category;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.OverallStats;
import com.prepai.model.ScorePoint;
import com.prepai.model.SortDirection;
import com.prepai.model.SubjectRank;
import com.prepai.util.SubjectRanking;
import com.prepai.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DashboardService {

    public record SequencedScorePoint(
            int sequenceNumber,
            int attemptId,
            String submittedAt,
            double scorePercent
    ) {
    }

    public record SubjectMapRow(
            CategoryPerformance performance,
            String tag
    ) {
    }

    public record DashboardData(
            OverallStats overallStats,
            int questionsAnsweredLast7Days,
            List<SequencedScorePoint> scoreHistory,
            List<SubjectMapRow> subjectMap,
            List<AttemptSummary> recentAttempts,
            AttemptSummary bestAttempt
    ) {
    }

    private final AnalyticsDao analyticsDao;
    private final QuizAttemptDao quizAttemptDao;
    private final CategoryDao categoryDao;

    public DashboardService(AnalyticsDao analyticsDao, QuizAttemptDao quizAttemptDao, CategoryDao categoryDao) {
        this.analyticsDao = Objects.requireNonNull(analyticsDao, "AnalyticsDao cannot be null");
        this.quizAttemptDao = Objects.requireNonNull(quizAttemptDao, "QuizAttemptDao cannot be null");
        this.categoryDao = Objects.requireNonNull(categoryDao, "CategoryDao cannot be null");
    }

    public DashboardData loadDashboard(int userId) throws DatabaseException {
        OverallStats overallStats = analyticsDao.overallStats(userId);
        int questions7Days = analyticsDao.questionsAnsweredSince(userId, TimeUtil.cutoffDaysAgo(7));

        List<ScorePoint> rawScores = analyticsDao.recentScores(userId, 10);
        int startSeq = overallStats.attemptsCount() - rawScores.size() + 1;
        List<SequencedScorePoint> scoreHistory = new ArrayList<>(rawScores.size());
        for (int i = 0; i < rawScores.size(); i++) {
            ScorePoint pt = rawScores.get(i);
            scoreHistory.add(new SequencedScorePoint(
                    startSeq + i,
                    pt.attemptId(),
                    pt.submittedAt(),
                    pt.scorePercent()
            ));
        }

        List<SubjectMapRow> subjectMap = buildSubjectMap(userId);
        List<AttemptSummary> recentAttempts = quizAttemptDao.findPage(
                userId, null, null, AttemptSort.DATE, SortDirection.DESC, 1, 5
        );

        List<AttemptSummary> bestList = quizAttemptDao.findPage(
                userId, null, null, AttemptSort.SCORE, SortDirection.DESC, 1, 1
        );
        AttemptSummary bestAttempt = bestList.isEmpty() ? null : bestList.get(0);

        return new DashboardData(
                overallStats,
                questions7Days,
                scoreHistory,
                subjectMap,
                recentAttempts,
                bestAttempt
        );
    }

    private List<SubjectMapRow> buildSubjectMap(int userId) throws DatabaseException {
        List<Category> allCategories = categoryDao.findAll();
        List<CategoryPerformance> queriedPerf = analyticsDao.categoryPerformance(userId);
        List<SubjectRank> ranked = SubjectRanking.rank(allCategories, queriedPerf);

        List<SubjectMapRow> rows = new ArrayList<>(ranked.size());
        for (SubjectRank r : ranked) {
            rows.add(new SubjectMapRow(r.toCategoryPerformance(), r.tag()));
        }
        return rows;
    }
}
