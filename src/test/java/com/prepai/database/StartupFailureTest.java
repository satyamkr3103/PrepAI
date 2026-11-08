package com.prepai.database;

import com.prepai.exception.DatabaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class StartupFailureTest {

    @Test
    void testCorruptDatabaseThrowsDatabaseException(@TempDir Path tempDir) throws IOException {
        Path corruptDb = tempDir.resolve("corrupt.db");
        try (FileOutputStream fos = new FileOutputStream(corruptDb.toFile())) {
            fos.write("THIS_IS_NOT_A_VALID_SQLITE_HEADER_DATA_12345".getBytes());
        }

        DatabaseManager manager = new DatabaseManager(corruptDb.toString());
        assertThrows(DatabaseException.class, manager::initialize);
    }

    @Test
    void testUnwritablePathThrowsDatabaseException(@TempDir Path tempDir) throws IOException {
        File blockingFile = tempDir.resolve("blocker").toFile();
        blockingFile.createNewFile();

        Path unwritableDb = blockingFile.toPath().resolve("subfolder/cannot_create.db");
        DatabaseManager manager = new DatabaseManager(unwritableDb.toString());
        assertThrows(DatabaseException.class, manager::initialize);
    }
}

