package com.prepai.util;

import com.prepai.config.AppContext;
import com.prepai.database.DatabaseManager;
import com.prepai.service.QuizTimer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppShutdownTest {

    @Test
    void testAppExecutorShutdownTwiceIsSafe() {
        AppExecutor executor = new AppExecutor();
        executor.shutdown();
        assertTrue(executor.isShutdown());

        executor.shutdown();
        assertTrue(executor.isShutdown());
    }

    @Test
    void testAppContextShutdownCancelsTimerAndShutsDownExecutor(@TempDir Path tempDir) {
        Path dbPath = tempDir.resolve("shutdown_test.db");
        DatabaseManager dbManager = new DatabaseManager(dbPath.toString());
        AppContext context = new AppContext(dbManager);

        QuizTimer timer = new QuizTimer(60, sec -> {}, () -> {});
        timer.start();
        context.registerActiveQuizTimer(timer);

        assertFalse(timer.isCancelled());

        context.shutdown();

        assertTrue(timer.isCancelled());
        assertTrue(context.getAppExecutor().isShutdown());

        context.shutdown();
        assertTrue(context.getAppExecutor().isShutdown());
    }
}
