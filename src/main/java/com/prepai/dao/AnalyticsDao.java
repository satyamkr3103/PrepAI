package com.prepai.dao;

import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptSummary;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.OverallStats;
import com.prepai.model.ScorePoint;

import java.util.List;
import java.util.OptionalDouble;

public interface AnalyticsDao {

    OverallStats overallStats(int userId) throws DatabaseException;

    OptionalDouble averageScoreExcluding(int userId, int attemptId) throws DatabaseException;

    List<ScorePoint> recentScores(int userId, int limit) throws DatabaseException;

    List<ScorePoint> allScores(int userId) throws DatabaseException;

    List<CategoryPerformance> categoryPerformance(int userId) throws DatabaseException;

    int questionsAnsweredSince(int userId, String cutoffIsoString) throws DatabaseException;

    List<AttemptSummary> recentAttempts(int userId, int limit) throws DatabaseException;
}

