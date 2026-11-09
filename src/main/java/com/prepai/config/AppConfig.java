package com.prepai.config;

public final class AppConfig {

    public static final String APP_NAME = "PrepAI";
    public static final String VERSION = "1.0";
    public static final String APP_SUBTITLE = "Interview preparation for students and job seekers.";

    public static final double DEFAULT_WINDOW_WIDTH = 1440.0;
    public static final double DEFAULT_WINDOW_HEIGHT = 900.0;
    public static final double MIN_WINDOW_WIDTH = 1100.0;
    public static final double MIN_WINDOW_HEIGHT = 680.0;

    public static final int SECONDS_PER_QUESTION = 75;
    public static final int MIN_QUESTIONS = 5;
    public static final int MAX_QUESTIONS = 30;
    public static final int AI_MIN_QUESTIONS = 5;
    public static final int AI_MAX_QUESTIONS = 20;
    public static final int TIMER_WARNING_SECONDS = 120;
    public static final int PBKDF2_ITERATIONS = 600000;

    private static LaunchOptions options = LaunchOptions.defaults();

    public static void init(LaunchOptions launchOptions) {
        options = (launchOptions != null) ? launchOptions : LaunchOptions.defaults();
    }

    public static int secondsPerQuestion() {
        return options.secondsPerQuestion();
    }

    public static int getSecondsPerQuestion() {
        return options.secondsPerQuestion();
    }

    public static String getDbPath() {
        return options.dbPath();
    }

    private AppConfig() {
    }
}
