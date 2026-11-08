package com.prepai.util;

public final class WindowSizing {

    public static final double MAX_INITIAL_WIDTH = 1440.0;
    public static final double MAX_INITIAL_HEIGHT = 900.0;
    public static final double MIN_WIDTH = 1100.0;
    public static final double MIN_HEIGHT = 680.0;
    public static final double BOUNDS_FRACTION = 0.90;

    public record Dimensions(double width, double height) {
    }

    public record WindowBounds(double x, double y, double width, double height) {
    }

    private WindowSizing() {
    }

    public static Dimensions calculateInitialSize(double visualWidth, double visualHeight) {
        double targetWidth = Math.min(MAX_INITIAL_WIDTH, visualWidth * BOUNDS_FRACTION);
        double targetHeight = Math.min(MAX_INITIAL_HEIGHT, visualHeight * BOUNDS_FRACTION);

        double effectiveMinWidth = Math.min(MIN_WIDTH, visualWidth);
        double effectiveMinHeight = Math.min(MIN_HEIGHT, visualHeight);

        double width = Math.max(effectiveMinWidth, targetWidth);
        double height = Math.max(effectiveMinHeight, targetHeight);

        width = Math.min(width, visualWidth);
        height = Math.min(height, visualHeight);

        return new Dimensions(width, height);
    }

    public static Dimensions calculateMinimumSize(double visualWidth, double visualHeight) {
        double width = Math.min(MIN_WIDTH, visualWidth);
        double height = Math.min(MIN_HEIGHT, visualHeight);
        return new Dimensions(width, height);
    }

    public static WindowBounds calculateCenteredPosition(double visualMinX, double visualMinY,
                                                         double visualWidth, double visualHeight,
                                                         double windowWidth, double windowHeight) {
        double x = visualMinX + Math.max(0.0, (visualWidth - windowWidth) / 2.0);
        double y = visualMinY + Math.max(0.0, (visualHeight - windowHeight) / 2.0);
        return new WindowBounds(x, y, windowWidth, windowHeight);
    }
}

