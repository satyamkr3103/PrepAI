package com.prepai.database;

import com.prepai.exception.DatabaseException;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());

    private static final String DEFAULT_DB_DIR =
            System.getProperty("user.home") + File.separator + ".prepai";
    private static final String DEFAULT_DB_PATH =
            DEFAULT_DB_DIR + File.separator + "prepai.db";

    private static final String[] SEED_FILES = {
            "/db/seed/00_categories.sql",
            "/db/seed/01_java.sql",
            "/db/seed/02_oop.sql",
            "/db/seed/03_dsa.sql",
            "/db/seed/04_algorithms.sql",
            "/db/seed/05_dbms.sql",
            "/db/seed/06_os.sql",
            "/db/seed/07_networks.sql",
            "/db/seed/08_aptitude.sql"
    };

    private static DatabaseManager defaultInstance;

    private final String dbPath;

    public DatabaseManager() {
        this(resolveDbPath());
    }

    public DatabaseManager(String dbPath) {
        this.dbPath = Objects.requireNonNull(dbPath, "Database path cannot be null");
        ensureDirectoryExists(this.dbPath);
    }

    public static synchronized DatabaseManager getInstance() {
        if (defaultInstance == null) {
            defaultInstance = new DatabaseManager();
        }
        return defaultInstance;
    }

    public static synchronized void setInstance(DatabaseManager instance) {
        defaultInstance = instance;
    }

    public static String getDefaultDbPath() {
        return DEFAULT_DB_PATH;
    }

    private static String resolveDbPath() {
        String prop = System.getProperty("prepai.db");
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        return DEFAULT_DB_PATH;
    }

    private void ensureDirectoryExists(String path) {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    public String getDbPath() {
        return dbPath;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    public synchronized void initialize() throws DatabaseException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                int currentVersion = 0;
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
                    if (rs.next()) {
                        currentVersion = rs.getInt(1);
                    }
                }

                if (currentVersion == 0) {
                    executeScript(conn, "/db/schema.sql");

                    int questionCount = countBankQuestions(conn);
                    if (questionCount == 0) {
                        for (String seedFile : SEED_FILES) {
                            executeScript(conn, seedFile);
                        }
                    }

                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute("PRAGMA user_version = 2;");
                    }
                } else if (currentVersion == 1) {
                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute("ALTER TABLE questions ADD COLUMN source TEXT NOT NULL DEFAULT 'BANK' CHECK (source IN ('BANK', 'AI'));");
                        stmt.execute("ALTER TABLE quiz_attempts ADD COLUMN topic TEXT NULL;");
                        stmt.execute("PRAGMA user_version = 2;");
                    }
                }

                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("DELETE FROM questions WHERE source = 'AI' AND id NOT IN (SELECT DISTINCT question_id FROM attempt_answers);");
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Transaction rollback during database initialization", e);
                throw new DatabaseException("Failed to initialize database: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connection error during initialization", e);
            throw new DatabaseException("Could not connect to database for initialization", e);
        }
    }

    public int getUserVersion() throws DatabaseException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to read user_version", e);
        }
    }

    public int getQuestionCount() throws DatabaseException {
        try (Connection conn = getConnection()) {
            return countBankQuestions(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count questions", e);
        }
    }

    public int getCategoryCount() throws DatabaseException {
        try (Connection conn = getConnection()) {
            return countRows(conn, "categories");
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count categories", e);
        }
    }

    private int countBankQuestions(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM questions WHERE source = 'BANK'")) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private int countRows(Connection conn, String tableName) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private void executeScript(Connection conn, String resourcePath) throws IOException, SQLException {
        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IOException("Resource script not found: " + resourcePath);
        }
        String sql;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            sql = sb.toString();
        }

        List<String> statements = splitSqlStatements(sql);
        try (Statement stmt = conn.createStatement()) {
            for (String statementSql : statements) {
                stmt.execute(statementSql);
            }
        }
    }

    public static List<String> splitSqlStatements(String script) {
        List<String> statements = new ArrayList<>();
        if (script == null || script.isBlank()) {
            return statements;
        }

        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        int len = script.length();

        for (int i = 0; i < len; i++) {
            char c = script.charAt(i);

            if (c == '\'') {
                current.append(c);
                if (inSingleQuote) {
                    if (i + 1 < len && script.charAt(i + 1) == '\'') {
                        current.append('\'');
                        i++;
                    } else {
                        inSingleQuote = false;
                    }
                } else {
                    inSingleQuote = true;
                }
            } else if (c == ';' && !inSingleQuote) {
                String stmt = current.toString().trim();
                if (!stmt.isEmpty()) {
                    statements.add(stmt);
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        String remaining = current.toString().trim();
        if (!remaining.isEmpty()) {
            statements.add(remaining);
        }

        return statements;
    }
}

