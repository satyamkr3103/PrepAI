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
                + "AND difficulty = ?";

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
        String sql = "SELECT COUNT(*) FROM questions WHERE category_id IN (" + placeholders + ") AND difficulty = ?";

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
}

