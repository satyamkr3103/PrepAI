package com.prepai.database;

import com.prepai.exception.DatabaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DatabaseMigrationTest {

    @Test
    public void testMigrateV1ToV2(@TempDir Path tempDir) throws Exception {
        String dbPath = tempDir.resolve("migration_test.db").toString();

        Process process = new ProcessBuilder("git", "show", "before-ai:src/main/resources/db/schema.sql").start();
        StringBuilder schemaV1 = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                schemaV1.append(line).append("\n");
            }
        }
        int exitCode = process.waitFor();
        assertEquals(0, exitCode, "git show before-ai schema.sql should succeed");

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
             Statement stmt = conn.createStatement()) {
            for (String statement : schemaV1.toString().split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
            stmt.execute("PRAGMA user_version = 1;");

            stmt.execute("INSERT INTO users (id, full_name, email, password_hash, created_at) "
                    + "VALUES (1, 'Student Test', 'student@test.com', 'dummy_hash', '2026-11-09T00:00:00Z');");
            stmt.execute("INSERT INTO categories (id, name, sort_order) VALUES (1, 'Java Programming', 1);");
            stmt.execute("INSERT INTO questions (id, category_id, difficulty, question_text, option_a, option_b, option_c, option_d, correct_option, explanation) "
                    + "VALUES (1, 1, 'EASY', 'What is JVM?', 'Java Virtual Machine', 'Java Vector Machine', 'Joint Virtual Mode', 'None', 'A', 'JVM executes bytecode.');");
            stmt.execute("INSERT INTO quiz_attempts (id, user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at) "
                    + "VALUES (1, 1, 'EASY', 1, 75, 45, 1, 0, 0, 100.0, 0, '2026-11-09T00:05:00Z');");
            stmt.execute("INSERT INTO attempt_answers (id, attempt_id, question_id, position, selected_option, is_correct) "
                    + "VALUES (1, 1, 1, 1, 'A', 1);");
        }

        DatabaseManager dbManager = new DatabaseManager(dbPath);
        assertEquals(1, dbManager.getUserVersion());

        dbManager.initialize();

        assertEquals(2, dbManager.getUserVersion());

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("SELECT full_name, email FROM users WHERE id = 1")) {
                assertTrue(rs.next());
                assertEquals("Student Test", rs.getString("full_name"));
                assertEquals("student@test.com", rs.getString("email"));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT source, question_text FROM questions WHERE id = 1")) {
                assertTrue(rs.next());
                assertEquals("BANK", rs.getString("source"));
                assertEquals("What is JVM?", rs.getString("question_text"));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT topic, score_percent FROM quiz_attempts WHERE id = 1")) {
                assertTrue(rs.next());
                assertNull(rs.getString("topic"));
                assertEquals(100.0, rs.getDouble("score_percent"), 0.001);
            }

            try (ResultSet rs = stmt.executeQuery("SELECT position, is_correct FROM attempt_answers WHERE id = 1")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt("position"));
                assertEquals(1, rs.getInt("is_correct"));
            }
        }

        dbManager.initialize();
        assertEquals(2, dbManager.getUserVersion());

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM questions")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }
}

