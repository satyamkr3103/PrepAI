package com.prepai.dao.sqlite;

import com.prepai.dao.UserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SqliteUserDao implements UserDao {

    private static final Logger LOGGER = Logger.getLogger(SqliteUserDao.class.getName());

    private final DatabaseManager databaseManager;

    public SqliteUserDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public User insert(String fullName, String email, String passwordHash, String createdAt) throws DatabaseException {
        String sql = "INSERT INTO users (full_name, email, password_hash, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, createdAt);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    return new User(id, fullName, email, passwordHash, createdAt);
                }
            }
            throw new DatabaseException("Failed to retrieve generated key for user");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error inserting user account", e);
            throw new DatabaseException("Failed to create user account: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) throws DatabaseException {
        String sql = "SELECT id, full_name, email, password_hash, created_at FROM users WHERE email = ? COLLATE NOCASE";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error looking up user by email", e);
            throw new DatabaseException("Database error looking up user by email", e);
        }
    }

    @Override
    public Optional<User> findById(int id) throws DatabaseException {
        String sql = "SELECT id, full_name, email, password_hash, created_at FROM users WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error looking up user by ID", e);
            throw new DatabaseException("Database error looking up user by ID", e);
        }
    }

    @Override
    public boolean emailExists(String email) throws DatabaseException {
        String sql = "SELECT 1 FROM users WHERE email = ? COLLATE NOCASE LIMIT 1";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error checking email existence", e);
            throw new DatabaseException("Database error checking email", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("created_at")
        );
    }
}

