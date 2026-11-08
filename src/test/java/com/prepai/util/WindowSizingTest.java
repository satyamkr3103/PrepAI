package com.prepai.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WindowSizingTest {

    @Test
    void testFullHd1920x1080() {
        WindowSizing.Dimensions initial = WindowSizing.calculateInitialSize(1920.0, 1080.0);
        assertEquals(1440.0, initial.width(), 0.001);
        assertEquals(900.0, initial.height(), 0.001);

        WindowSizing.Dimensions min = WindowSizing.calculateMinimumSize(1920.0, 1080.0);
        assertEquals(1100.0, min.width(), 0.001);
        assertEquals(680.0, min.height(), 0.001);
    }

    @Test
    void testLaptop1366x768() {
        WindowSizing.Dimensions initial = WindowSizing.calculateInitialSize(1366.0, 768.0);
        assertEquals(1366.0 * 0.90, initial.width(), 0.001);
        assertEquals(768.0 * 0.90, initial.height(), 0.001);

        WindowSizing.Dimensions min = WindowSizing.calculateMinimumSize(1366.0, 768.0);
        assertEquals(1100.0, min.width(), 0.001);
        assertEquals(680.0, min.height(), 0.001);
    }

    @Test
    void testScaled1280x720() {
        WindowSizing.Dimensions initial = WindowSizing.calculateInitialSize(1280.0, 720.0);
        assertEquals(1280.0 * 0.90, initial.width(), 0.001);
        assertEquals(680.0, initial.height(), 0.001);

        WindowSizing.Dimensions min = WindowSizing.calculateMinimumSize(1280.0, 720.0);
        assertEquals(1100.0, min.width(), 0.001);
        assertEquals(680.0, min.height(), 0.001);
    }

    @Test
    void testTinyScreenNeverExceedsVisualBounds() {
        WindowSizing.Dimensions initial = WindowSizing.calculateInitialSize(800.0, 600.0);
        assertTrue(initial.width() <= 800.0);
        assertTrue(initial.height() <= 600.0);

        WindowSizing.Dimensions min = WindowSizing.calculateMinimumSize(800.0, 600.0);
        assertEquals(800.0, min.width(), 0.001);
        assertEquals(600.0, min.height(), 0.001);
        assertTrue(min.width() <= 800.0);
        assertTrue(min.height() <= 600.0);
    }

    @Test
    void testCalculateCenteredPosition() {
        WindowSizing.WindowBounds bounds = WindowSizing.calculateCenteredPosition(0.0, 0.0, 1920.0, 1080.0, 1440.0, 900.0);
        assertEquals(240.0, bounds.x(), 0.001);
        assertEquals(90.0, bounds.y(), 0.001);
        assertEquals(1440.0, bounds.width(), 0.001);
        assertEquals(900.0, bounds.height(), 0.001);
    }
}

