package com.prepai.dao.sqlite;

import com.prepai.dao.QuizAttemptDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ReviewItem;
import com.prepai.model.SortDirection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SqliteQuizAttemptDao implements QuizAttemptDao {

    private static final Logger LOGGER = Logger.getLogger(SqliteQuizAttemptDao.class.getName());

    private final DatabaseManager databaseManager;

    public SqliteQuizAttemptDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public int saveAttempt(QuizAttempt attempt, Set<Integer> categoryIds, List<AttemptAnswer> answers)
            throws DatabaseException {
        String insertAttemptSql = "INSERT INTO quiz_attempts (user_id, difficulty, question_count, "
                + "time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, "
                + "score_percent, auto_submitted, submitted_at, topic) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String insertCategorySql = "INSERT INTO quiz_attempt_categories (attempt_id, category_id) VALUES (?, ?)";

        String insertAnswerSql = "INSERT INTO attempt_answers (attempt_id, question_id, position, selected_option, "
                + "is_correct) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = databaseManager.getConnection()) {
            conn.setAutoCommit(false);
            int attemptId;
            try {
                try (PreparedStatement ps = conn.prepareStatement(insertAttemptSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, attempt.getUserId());
                    ps.setString(2, attempt.getDifficulty().name());
                    ps.setInt(3, attempt.getQuestionCount());
                    ps.setInt(4, attempt.getTimeLimitSeconds());
                    ps.setInt(5, attempt.getTimeTakenSeconds());
                    ps.setInt(6, attempt.getCorrectCount());
                    ps.setInt(7, attempt.getWrongCount());
                    ps.setInt(8, attempt.getUnansweredCount());
                    ps.setDouble(9, attempt.getScorePercent());
                    ps.setInt(10, attempt.isAutoSubmitted() ? 1 : 0);
                    ps.setString(11, attempt.getSubmittedAt());
                    if (attempt.getTopic() != null) {
                        ps.setString(12, attempt.getTopic());
                    } else {
                        ps.setNull(12, java.sql.Types.VARCHAR);
                    }

                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            attemptId = rs.getInt(1);
                        } else {
                            throw new SQLException("Failed to get generated attempt ID");
                        }
                    }
                }

                if (categoryIds != null) {
                    try (PreparedStatement psCat = conn.prepareStatement(insertCategorySql)) {
                        for (Integer catId : categoryIds) {
                            psCat.setInt(1, attemptId);
                            psCat.setInt(2, catId);
                            psCat.addBatch();
                        }
                        psCat.executeBatch();
                    }
                }

                if (answers != null && !answers.isEmpty()) {
                    try (PreparedStatement psAns = conn.prepareStatement(insertAnswerSql)) {
                        for (AttemptAnswer ans : answers) {
                            psAns.setInt(1, attemptId);
                            psAns.setInt(2, ans.getQuestionId());
                            psAns.setInt(3, ans.getPosition());
                            if (ans.getSelectedOption() != null) {
                                psAns.setString(4, ans.getSelectedOption().name());
                            } else {
                                psAns.setNull(4, java.sql.Types.VARCHAR);
                            }
                            psAns.setInt(5, ans.isCorrect() ? 1 : 0);
                            psAns.addBatch();
                        }
                        psAns.executeBatch();
                    }
                }

                conn.commit();
                return attemptId;
            } catch (Exception e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Transaction rollback while saving quiz attempt", e);
                throw new DatabaseException("Failed to save quiz attempt: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Connection error saving quiz attempt", e);
            throw new DatabaseException("Database error saving quiz attempt", e);
        }
    }

    @Override
    public Optional<QuizAttempt> findById(int id) throws DatabaseException {
        String sql = "SELECT id, user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, "
                + "correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at, topic "
                + "FROM quiz_attempts WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new QuizAttempt(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            Difficulty.fromString(rs.getString("difficulty")),
                            rs.getInt("question_count"),
                            rs.getInt("time_limit_seconds"),
                            rs.getInt("time_taken_seconds"),
                            rs.getInt("correct_count"),
                            rs.getInt("wrong_count"),
                            rs.getInt("unanswered_count"),
                            rs.getDouble("score_percent"),
                            rs.getInt("auto_submitted") == 1,
                            rs.getString("submitted_at"),
                            rs.getString("topic")
                    ));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding quiz attempt by ID: " + id, e);
            throw new DatabaseException("Database error finding attempt by ID", e);
        }
    }

    @Override
    public List<AttemptSummary> findPage(int userId, Integer categoryId, Difficulty difficulty,
                                         AttemptSort sort, SortDirection direction, int page, int pageSize)
            throws DatabaseException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT qa.id, qa.submitted_at, qa.difficulty, qa.correct_count, qa.question_count, ")
                .append("qa.score_percent, qa.time_taken_seconds, qa.auto_submitted ")
                .append("FROM quiz_attempts qa WHERE qa.user_id = ? ");

        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (categoryId != null) {
            sql.append("AND EXISTS (SELECT 1 FROM quiz_attempt_categories qac WHERE qac.attempt_id = qa.id AND qac.category_id = ?) ");
            params.add(categoryId);
        }

        if (difficulty != null) {
            sql.append("AND qa.difficulty = ? ");
            params.add(difficulty.name());
        }

        String dir = (direction == SortDirection.ASC) ? "ASC" : "DESC";
        if (sort == AttemptSort.DIFFICULTY) {
            sql.append("ORDER BY CASE qa.difficulty WHEN 'EASY' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'HARD' THEN 3 END ").append(dir);
        } else {
            String sortCol = (sort != null) ? sort.getColumnName() : "submitted_at";
            sql.append("ORDER BY qa.").append(sortCol).append(" ").append(dir);
        }
        if (sort != AttemptSort.DATE) {
            sql.append(", qa.submitted_at DESC");
        }
        sql.append(", qa.id DESC");
        sql.append(" LIMIT ? OFFSET ?");

        int offset = Math.max(0, (page - 1) * pageSize);
        params.add(pageSize);
        params.add(offset);

        List<AttemptSummary> results = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int attemptId = rs.getInt("id");
                    List<String> catNames = findCategoryNamesForAttempt(conn, attemptId);

                    results.add(new AttemptSummary(
                            attemptId,
                            rs.getString("submitted_at"),
                            Difficulty.fromString(rs.getString("difficulty")),
                            catNames,
                            rs.getInt("correct_count"),
                            rs.getInt("question_count"),
                            rs.getDouble("score_percent"),
                            rs.getInt("time_taken_seconds"),
                            rs.getInt("auto_submitted") == 1
                    ));
                }
            }
            return results;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error querying attempt page", e);
            throw new DatabaseException("Database error finding attempt page", e);
        }
    }

    @Override
    public int countFiltered(int userId, Integer categoryId, Difficulty difficulty) throws DatabaseException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM quiz_attempts qa WHERE qa.user_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (categoryId != null) {
            sql.append("AND EXISTS (SELECT 1 FROM quiz_attempt_categories qac WHERE qac.attempt_id = qa.id AND qac.category_id = ?) ");
            params.add(categoryId);
        }

        if (difficulty != null) {
            sql.append("AND qa.difficulty = ? ");
            params.add(difficulty.name());
        }

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting filtered attempts", e);
            throw new DatabaseException("Database error counting attempts", e);
        }
    }

    @Override
    public List<ReviewItem> findReviewItems(int attemptId) throws DatabaseException {
        String sql = "SELECT aa.position, aa.selected_option, aa.is_correct, "
                + "q.id AS q_id, q.category_id, q.difficulty, q.question_text, "
                + "q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option, q.explanation "
                + "FROM attempt_answers aa "
                + "JOIN questions q ON aa.question_id = q.id "
                + "WHERE aa.attempt_id = ? "
                + "ORDER BY aa.position ASC";

        List<ReviewItem> items = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    McqQuestion q = new McqQuestion(
                            rs.getInt("q_id"),
                            rs.getInt("category_id"),
                            Difficulty.fromString(rs.getString("difficulty")),
                            rs.getString("question_text"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            AnswerOption.fromString(rs.getString("correct_option")),
                            rs.getString("explanation")
                    );

                    String selOptStr = rs.getString("selected_option");
                    AnswerOption selectedOpt = (selOptStr != null) ? AnswerOption.fromString(selOptStr) : null;
                    boolean isCorrect = rs.getInt("is_correct") == 1;

                    items.add(new ReviewItem(
                            rs.getInt("position"),
                            q,
                            selectedOpt,
                            isCorrect
                    ));
                }
            }
            return items;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading review items for attempt " + attemptId, e);
            throw new DatabaseException("Database error loading review items", e);
        }
    }

    @Override
    public List<String> findCategoryNamesByAttemptId(int attemptId) throws DatabaseException {
        try (Connection conn = databaseManager.getConnection()) {
            return findCategoryNamesForAttempt(conn, attemptId);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading categories for attempt " + attemptId, e);
            throw new DatabaseException("Database error loading categories for attempt", e);
        }
    }

    @Override
    public Set<Integer> findCategoryIdsByAttemptId(int attemptId) throws DatabaseException {
        String sql = "SELECT category_id FROM quiz_attempt_categories WHERE attempt_id = ?";
        Set<Integer> ids = new java.util.HashSet<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
            return ids;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading category IDs for attempt " + attemptId, e);
            throw new DatabaseException("Database error loading category IDs", e);
        }
    }

    private List<String> findCategoryNamesForAttempt(Connection conn, int attemptId) throws SQLException {
        String sql = "SELECT c.name FROM quiz_attempt_categories qac "
                + "JOIN categories c ON qac.category_id = c.id "
                + "WHERE qac.attempt_id = ? "
                + "ORDER BY c.sort_order ASC";

        List<String> names = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    names.add(rs.getString("name"));
                }
            }
        }
        return names;
    }
}

