package com.prepai.database;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlScriptRunnerTest {

    @Test
    void testSplitStatementsHandlesQuotesAndEscapedApostrophes() {
        String script = "INSERT INTO sample VALUES ('Item 1');\n"
                + "INSERT INTO questions (text, explanation) VALUES ('What is SQL?', 'It''s a language; used for databases; very common.');\n"
                + "SELECT * FROM sample;";

        List<String> stmts = DatabaseManager.splitSqlStatements(script);

        assertEquals(3, stmts.size(), "Should have exactly 3 statements");
        assertEquals("INSERT INTO sample VALUES ('Item 1')", stmts.get(0));
        assertTrue(stmts.get(1).contains("It''s a language; used for databases; very common."));
        assertEquals("SELECT * FROM sample", stmts.get(2));
    }

    @Test
    void testEmptyAndWhitespaceScripts() {
        assertTrue(DatabaseManager.splitSqlStatements(null).isEmpty());
        assertTrue(DatabaseManager.splitSqlStatements("   \n\t  ").isEmpty());
    }
}

