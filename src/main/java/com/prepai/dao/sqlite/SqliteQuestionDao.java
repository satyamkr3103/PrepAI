package com.prepai.dao.sqlite;

import com.prepai.dao.QuestionDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SqliteQuestionDao implements QuestionDao {

    private static final Logger LOGGER = Logger.getLogger(SqliteQuestionDao.class.getName());

    private final DatabaseManager databaseManager;

    public SqliteQuestionDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<McqQuestion> findByCategoriesAndDifficulty(Set<Integer> categoryIds, Difficulty difficulty)
            throws DatabaseException {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return Collections.emptyList();
        }

        String placeholders = String.join(",", Collections.nCopies(categoryIds.size(), "?"));
        String sql = "SELECT id, category_id, difficulty, question_text, option_a, option_b, option_c, option_d, "
                + "correct_option, explanation FROM questions WHERE category_id IN (" + placeholders + ") "
                + "AND difficulty = ? AND source = 'BANK'";

        List<McqQuestion> list = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idx = 1;
            for (Integer catId : categoryIds) {
                ps.setInt(idx++, catId);
            }
            ps.setString(idx, difficulty.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new McqQuestion(
                            rs.getInt("id"),
                            rs.getInt("category_id"),
                            Difficulty.fromString(rs.getString("difficulty")),
                            rs.getString("question_text"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            AnswerOption.fromString(rs.getString("correct_option")),
                            rs.getString("explanation")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error querying questions by categories and difficulty", e);
            throw new DatabaseException("Failed to query questions", e);
        }
    }

    @Override
    public int countAvailable(Set<Integer> categoryIds, Difficulty difficulty) throws DatabaseException {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return 0;
        }

        String placeholders = String.join(",", Collections.nCopies(categoryIds.size(), "?"));
        String sql = "SELECT COUNT(*) FROM questions WHERE category_id IN (" + placeholders + ") AND difficulty = ? AND source = 'BANK'";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idx = 1;
            for (Integer catId : categoryIds) {
                ps.setInt(idx++, catId);
            }
            ps.setString(idx, difficulty.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting available questions", e);
            throw new DatabaseException("Failed to count questions", e);
        }
    }

    @Override
    public List<McqQuestion> insertAiQuestions(int subjectId, Difficulty difficulty, List<McqQuestion> questions)
            throws DatabaseException {
        if (questions == null || questions.isEmpty()) {
            return Collections.emptyList();
        }

        String sql = "INSERT INTO questions (category_id, difficulty, question_text, option_a, option_b, "
                + "option_c, option_d, correct_option, explanation, source) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'AI')";

        List<McqQuestion> result = new ArrayList<>(questions.size());
        try (Connection conn = databaseManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (McqQuestion q : questions) {
                    ps.setInt(1, subjectId);
                    ps.setString(2, difficulty.name());
                    ps.setString(3, q.getText());
                    ps.setString(4, q.getOptionA());
                    ps.setString(5, q.getOptionB());
                    ps.setString(6, q.getOptionC());
                    ps.setString(7, q.getOptionD());
                    ps.setString(8, q.getCorrectOption().name());
                    ps.setString(9, q.getExplanation());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            int generatedId = rs.getInt(1);
                            result.add(new McqQuestion(
                                    generatedId,
                                    subjectId,
                                    difficulty,
                                    q.getText(),
                                    q.getOptionA(),
                                    q.getOptionB(),
                                    q.getOptionC(),
                                    q.getOptionD(),
                                    q.getCorrectOption(),
                                    q.getExplanation()
                            ));
                        } else {
                            throw new SQLException("Failed to retrieve generated id for AI question");
                        }
                    }
                }
                conn.commit();
                return result;
            } catch (SQLException e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Transaction rollback during insertAiQuestions", e);
                throw new DatabaseException("Failed to insert AI questions: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Connection error during insertAiQuestions", e);
            throw new DatabaseException("Database error inserting AI questions", e);
        }
    }

    @Override
    public int deleteUnreferencedAiQuestions() throws DatabaseException {
        String sql = "DELETE FROM questions WHERE source = 'AI' AND id NOT IN (SELECT DISTINCT question_id FROM attempt_answers)";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete unreferenced AI questions", e);
            throw new DatabaseException("Database error deleting unreferenced AI questions", e);
        }
    }
}
