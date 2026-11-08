package com.prepai.service;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnalyticsData;
import com.prepai.model.Category;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.OverallStats;
import com.prepai.model.ScorePoint;
import com.prepai.model.SequencedScorePoint;
import com.prepai.model.SubjectRank;
import com.prepai.util.SubjectRanking;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

public class AnalyticsService {

    private final AnalyticsDao analyticsDao;
    private final CategoryDao categoryDao;

    public AnalyticsService(AnalyticsDao analyticsDao, CategoryDao categoryDao) {
        this.analyticsDao = Objects.requireNonNull(analyticsDao, "AnalyticsDao cannot be null");
        this.categoryDao = Objects.requireNonNull(categoryDao, "CategoryDao cannot be null");
    }

    public AnalyticsData loadAnalytics(int userId) throws DatabaseException {
        OverallStats overallStats = analyticsDao.overallStats(userId);

        List<ScorePoint> rawScores = analyticsDao.allScores(userId);
        List<SequencedScorePoint> sequencedScores = new ArrayList<>(rawScores.size());
        for (int i = 0; i < rawScores.size(); i++) {
            ScorePoint pt = rawScores.get(i);
            sequencedScores.add(new SequencedScorePoint(
                    i + 1,
                    pt.attemptId(),
                    pt.submittedAt(),
                    pt.scorePercent()
            ));
        }

        OptionalDouble allTimeAverage = overallStats.attemptsCount() > 0
                ? OptionalDouble.of(overallStats.averageScore())
                : OptionalDouble.empty();

        List<Category> allCategories = categoryDao.findAll();
        List<CategoryPerformance> queriedPerf = analyticsDao.categoryPerformance(userId);
        List<SubjectRank> rankedSubjects = SubjectRanking.rank(allCategories, queriedPerf);

        Optional<SubjectRank> strongest = SubjectRanking.findStrongest(rankedSubjects);
        Optional<SubjectRank> weakest = SubjectRanking.findWeakest(rankedSubjects);

        return new AnalyticsData(
                overallStats,
                sequencedScores,
                allTimeAverage,
                rankedSubjects,
                strongest,
                weakest
        );
    }
}

