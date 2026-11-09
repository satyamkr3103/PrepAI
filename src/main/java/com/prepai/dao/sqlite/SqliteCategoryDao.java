package com.prepai.dao.sqlite;

import com.prepai.dao.CategoryDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SqliteCategoryDao implements CategoryDao {

    private static final Logger LOGGER = Logger.getLogger(SqliteCategoryDao.class.getName());

    private final DatabaseManager databaseManager;

    public SqliteCategoryDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<Category> findAll() throws DatabaseException {
        String sql = "SELECT id, name, sort_order FROM categories ORDER BY sort_order ASC";
        List<Category> list = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("sort_order")
                ));
            }
            return list;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all categories", e);
            throw new DatabaseException("Failed to retrieve categories", e);
        }
    }

    @Override
    public Map<Integer, Map<Difficulty, Integer>> questionCountsByCategoryAndDifficulty() throws DatabaseException {
        String sql = "SELECT category_id, difficulty, COUNT(*) AS cnt FROM questions WHERE source = 'BANK' GROUP BY category_id, difficulty";
        Map<Integer, Map<Difficulty, Integer>> result = new HashMap<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int catId = rs.getInt("category_id");
                Difficulty diff = Difficulty.fromString(rs.getString("difficulty"));
                int count = rs.getInt("cnt");

                result.computeIfAbsent(catId, k -> new EnumMap<>(Difficulty.class)).put(diff, count);
            }
            return result;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting questions by category and difficulty", e);
            throw new DatabaseException("Failed to count category questions", e);
        }
    }
}

