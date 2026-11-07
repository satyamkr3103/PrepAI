package com.prepai.config;

public final class AppConfig {

    public static final String APP_NAME = "PrepAI";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_SUBTITLE = "AI-Powered Interview Preparation Platform";

    public static final double DEFAULT_WINDOW_WIDTH = 1440.0;
    public static final double DEFAULT_WINDOW_HEIGHT = 900.0;
    public static final double MIN_WINDOW_WIDTH = 1280.0;
    public static final double MIN_WINDOW_HEIGHT = 800.0;

    public static final int SECONDS_PER_QUESTION = 75;
    public static final int PBKDF2_ITERATIONS = 600000;

    private static boolean devMode = false;

    public static boolean isDevMode() {
        return devMode;
    }

    public static void setDevMode(boolean dev) {
        devMode = dev;
    }

    private AppConfig() {
    }
}
