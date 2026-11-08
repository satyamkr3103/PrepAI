package com.prepai.config;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public final class LaunchOptions {

    private static final Logger LOGGER = Logger.getLogger(LaunchOptions.class.getName());

    private final boolean devMode;
    private final boolean snapshotMode;
    private final boolean seedDemo;
    private final int secondsPerQuestion;
    private final String dbPath;

    public LaunchOptions(boolean devMode, boolean snapshotMode, boolean seedDemo,
                         int secondsPerQuestion, String dbPath) {
        this.devMode = devMode;
        this.snapshotMode = snapshotMode;
        this.seedDemo = seedDemo;
        this.secondsPerQuestion = secondsPerQuestion;
        this.dbPath = dbPath;
    }

    public static LaunchOptions defaults() {
        return new LaunchOptions(false, false, false, AppConfig.SECONDS_PER_QUESTION, null);
    }

    public static LaunchOptions parse(String... args) {
        List<String> tokens = new ArrayList<>();
        if (args != null) {
            for (String arg : args) {
                if (arg == null) {
                    continue;
                }
                for (String part : arg.split("\\s+")) {
                    String clean = part.replace("'", "").replace("\"", "").trim();
                    if (!clean.isEmpty()) {
                        tokens.add(clean);
                    }
                }
            }
        }

        boolean snapshot = tokens.contains("--snapshot");
        boolean dev = snapshot || tokens.contains("--dev");
        boolean seedDemo = tokens.contains("--seed-demo");

        int seconds = AppConfig.SECONDS_PER_QUESTION;
        String rawSeconds = null;
        for (String t : tokens) {
            if (t.startsWith("--seconds-per-question=")) {
                rawSeconds = t.substring("--seconds-per-question=".length()).trim();
            }
        }

        if (rawSeconds != null) {
            if (!dev) {
                LOGGER.info("Ignoring --seconds-per-question without --dev");
            } else {
                try {
                    int parsed = Integer.parseInt(rawSeconds);
                    if (parsed >= 1 && parsed <= 75) {
                        seconds = parsed;
                        LOGGER.info("DEV: seconds per question = " + seconds);
                    } else {
                        LOGGER.warning("Invalid seconds-per-question value: " + rawSeconds + " (must be 1..75)");
                    }
                } catch (NumberFormatException e) {
                    LOGGER.warning("Invalid seconds-per-question value: " + rawSeconds + " (must be 1..75)");
                }
            }
        }

        String db = null;
        String rawDb = null;
        for (String t : tokens) {
            if (t.startsWith("--db=")) {
                rawDb = t.substring("--db=".length()).trim();
            }
        }

        if (rawDb != null) {
            if (!dev) {
                LOGGER.info("Ignoring --db without --dev");
            } else if (!rawDb.isEmpty()) {
                db = rawDb;
                LOGGER.info("DEV: database = " + db);
            }
        }

        return new LaunchOptions(dev, snapshot, seedDemo, seconds, db);
    }

    public boolean isDevMode() {
        return devMode;
    }

    public boolean isSnapshotMode() {
        return snapshotMode;
    }

    public boolean isSeedDemo() {
        return seedDemo;
    }

    public int secondsPerQuestion() {
        return secondsPerQuestion;
    }

    public String dbPath() {
        return dbPath;
    }
}

