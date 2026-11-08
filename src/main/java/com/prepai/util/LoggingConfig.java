package com.prepai.util;

import java.io.File;
import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public final class LoggingConfig {

    private static final Logger LOGGER = Logger.getLogger(LoggingConfig.class.getName());
    private static FileHandler activeFileHandler;

    private LoggingConfig() {
    }

    public static synchronized void configureFileLogging() {
        if (activeFileHandler != null) {
            return;
        }

        try {
            String userHome = System.getProperty("user.home");
            File prepaiDir = new File(userHome != null ? userHome : ".", ".prepai");
            File logDir = new File(prepaiDir, "logs");

            if (!logDir.exists()) {
                boolean created = logDir.mkdirs();
                if (!created && !logDir.exists()) {
                    LOGGER.warning("Could not create log directory: " + logDir.getAbsolutePath() + ". Console logging only.");
                    return;
                }
            }

            if (!logDir.canWrite()) {
                LOGGER.warning("Log directory is not writable: " + logDir.getAbsolutePath() + ". Console logging only.");
                return;
            }

            String pattern = new File(logDir, "prepai.%g.log").getAbsolutePath();
            FileHandler fileHandler = new FileHandler(pattern, 1_000_000, 2, true);
            System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS %4$s %2$s - %5$s%6$s%n");
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.ALL);

            Logger rootLogger = Logger.getLogger("");
            rootLogger.addHandler(fileHandler);
            activeFileHandler = fileHandler;
        } catch (IOException | SecurityException e) {
            LOGGER.log(Level.WARNING, "Failed to initialize file logging; continuing with console only", e);
        }
    }

    public static synchronized void configureFileLogging(String ignoredDbPath) {
        configureFileLogging();
    }

    public static synchronized void closeFileLogging() {
        if (activeFileHandler != null) {
            try {
                Logger rootLogger = Logger.getLogger("");
                rootLogger.removeHandler(activeFileHandler);
                activeFileHandler.close();
            } catch (Exception ignored) {
            }
            activeFileHandler = null;
        }
    }
}
