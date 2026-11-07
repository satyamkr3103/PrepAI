package com.prepai.database;

import com.prepai.exception.DatabaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SchemaInitTest {

    @Test
    void testInitializeIsIdempotentAndSetsVersion(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("test_idempotence.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);

        dbManager.initialize();
        assertEquals(1, dbManager.getUserVersion());
        int firstCount = dbManager.getQuestionCount();
        assertTrue(firstCount >= 240, "Initial seed should have at least 240 questions");

        dbManager.initialize();
        assertEquals(1, dbManager.getUserVersion());
        int secondCount = dbManager.getQuestionCount();
        assertEquals(firstCount, secondCount, "Second initialization must not duplicate records");
    }
}

