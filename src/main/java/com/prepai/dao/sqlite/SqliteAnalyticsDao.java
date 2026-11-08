package com.prepai.dao.sqlite;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.OverallStats;
import com.prepai.model.ScorePoint;
import com.prepai.model.SortDirection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SqliteAnalyticsDao implements AnalyticsDao {

    private static final Logger LOGGER = Logger.getLogger(SqliteAnalyticsDao.class.getName());

    private final DatabaseManager databaseManager;
    private final QuizAttemptDao quizAttemptDao;

    public SqliteAnalyticsDao(DatabaseManager databaseManager, QuizAttemptDao quizAttemptDao) {
        this.databaseManager = databaseManager;
        this.quizAttemptDao = quizAttemptDao;
    }

    @Override
    public OverallStats overallStats(int userId) throws DatabaseException {
        String sql = "SELECT COUNT(*) AS total_attempts, "
                + "(SELECT COUNT(*) FROM attempt_answers aa JOIN quiz_attempts qa ON qa.id = aa.attempt_id WHERE qa.user_id = ? AND aa.selected_option IS NOT NULL) AS total_answered, "
                + "COALESCE(AVG(score_percent), 0.0) AS avg_score, "
                + "COALESCE(MAX(score_percent), 0.0) AS max_score "
                + "FROM quiz_attempts WHERE user_id = ?";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new OverallStats(
                            rs.getInt("total_attempts"),
                            rs.getInt("total_answered"),
                            rs.getDouble("avg_score"),
                            rs.getDouble("max_score")
                    );
                }
            }
            return new OverallStats(0, 0, 0.0, 0.0);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating overall stats for user: " + userId, e);
            throw new DatabaseException("Failed to calculate overall stats", e);
        }
    }

    @Override
    public OptionalDouble averageScoreExcluding(int userId, int attemptId) throws DatabaseException {
        String sql = "SELECT COUNT(qa.id), AVG(qa.score_percent) "
                + "FROM quiz_attempts cur "
                + "JOIN quiz_attempts qa ON qa.user_id = cur.user_id "
                + "  AND (qa.submitted_at < cur.submitted_at OR (qa.submitted_at = cur.submitted_at AND qa.id < cur.id)) "
                + "WHERE cur.id = ? AND cur.user_id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return OptionalDouble.of(rs.getDouble(2));
                }
            }
            return OptionalDouble.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating prior average score for user " + userId, e);
            throw new DatabaseException("Failed to calculate prior average score", e);
        }
    }

    @Override
    public List<ScorePoint> recentScores(int userId, int limit) throws DatabaseException {
        String sql = "SELECT id, submitted_at, score_percent FROM ("
                + "SELECT id, submitted_at, score_percent FROM quiz_attempts "
                + "WHERE user_id = ? "
                + "ORDER BY submitted_at DESC, id DESC "
                + "LIMIT ?"
                + ") ORDER BY submitted_at ASC, id ASC";

        List<ScorePoint> points = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    points.add(new ScorePoint(
                            rs.getInt("id"),
                            rs.getString("submitted_at"),
                            rs.getDouble("score_percent")
                    ));
                }
            }
            return points;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving recent scores for user " + userId, e);
            throw new DatabaseException("Failed to retrieve recent scores", e);
        }
    }

    @Override
    public List<ScorePoint> allScores(int userId) throws DatabaseException {
        String sql = "SELECT id, submitted_at, score_percent FROM quiz_attempts "
                + "WHERE user_id = ? "
                + "ORDER BY submitted_at ASC, id ASC";

        List<ScorePoint> points = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    points.add(new ScorePoint(
                            rs.getInt("id"),
                            rs.getString("submitted_at"),
                            rs.getDouble("score_percent")
                    ));
                }
            }
            return points;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all scores for user " + userId, e);
            throw new DatabaseException("Failed to retrieve all scores", e);
        }
    }

    @Override
    public List<CategoryPerformance> categoryPerformance(int userId) throws DatabaseException {
        String sql = "SELECT c.id, c.name, "
                + "COUNT(CASE WHEN aa.selected_option IS NOT NULL THEN 1 END) AS answered, "
                + "COUNT(CASE WHEN aa.is_correct = 1 THEN 1 END) AS correct "
                + "FROM categories c "
                + "LEFT JOIN questions q ON q.category_id = c.id "
                + "LEFT JOIN attempt_answers aa ON aa.question_id = q.id "
                + "AND aa.attempt_id IN (SELECT id FROM quiz_attempts WHERE user_id = ?) "
                + "GROUP BY c.id, c.name, c.sort_order "
                + "ORDER BY c.sort_order ASC";

        List<CategoryPerformance> list = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CategoryPerformance(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("answered"),
                            rs.getInt("correct")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading category performance for user " + userId, e);
            throw new DatabaseException("Failed to calculate category performance", e);
        }
    }

    @Override
    public int questionsAnsweredSince(int userId, String cutoffIsoString) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM attempt_answers aa "
                + "JOIN quiz_attempts qa ON qa.id = aa.attempt_id "
                + "WHERE qa.user_id = ? AND qa.submitted_at >= ? AND aa.selected_option IS NOT NULL";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, cutoffIsoString);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error querying questions answered since cutoff", e);
            throw new DatabaseException("Failed to count questions answered since cutoff", e);
        }
    }

    @Override
    public List<AttemptSummary> recentAttempts(int userId, int limit) throws DatabaseException {
        return quizAttemptDao.findPage(userId, null, null, AttemptSort.DATE, SortDirection.DESC, 1, limit);
    }
}

