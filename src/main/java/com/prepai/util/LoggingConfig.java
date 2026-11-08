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

    public static synchronized void configureFileLogging(String dbPath) {
        if (activeFileHandler != null) {
            return;
        }

        try {
            File dbFile = new File(dbPath != null && !dbPath.isBlank() ? dbPath : "data/prepai.db").getAbsoluteFile();
            File dir = dbFile.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }

            if (dir == null || (!dir.canWrite() && dir.exists())) {
                LOGGER.warning("Log directory is not writable: " + (dir != null ? dir.getAbsolutePath() : "null") + ". Console logging only.");
                return;
            }

            String pattern = new File(dir, "prepai.%g.log").getAbsolutePath();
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

