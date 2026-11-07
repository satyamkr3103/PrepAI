package com.prepai.dao.sqlite;

import com.prepai.dao.UserPreferenceDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SqliteUserPreferenceDao implements UserPreferenceDao {

    private static final Logger LOGGER = Logger.getLogger(SqliteUserPreferenceDao.class.getName());

    private final DatabaseManager databaseManager;

    public SqliteUserPreferenceDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public Optional<String> getTheme(int userId) throws DatabaseException {
        String sql = "SELECT theme FROM user_preferences WHERE user_id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getString("theme"));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving theme preference for user " + userId, e);
            throw new DatabaseException("Failed to load user theme preference", e);
        }
    }

    @Override
    public void saveTheme(int userId, String theme) throws DatabaseException {
        String sql = "INSERT INTO user_preferences (user_id, theme) VALUES (?, ?) "
                + "ON CONFLICT(user_id) DO UPDATE SET theme = excluded.theme";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, theme);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving theme preference for user " + userId, e);
            throw new DatabaseException("Failed to save user theme preference", e);
        }
    }
}

