package com.prepai.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LaunchOptionsTest {

    @AfterEach
    void resetConfig() {
        AppConfig.init(LaunchOptions.defaults());
    }

    @Test
    void testDefaults() {
        LaunchOptions opt = LaunchOptions.defaults();
        assertFalse(opt.isDevMode());
        assertFalse(opt.isSnapshotMode());
        assertFalse(opt.isSeedDemo());
        assertEquals(75, opt.secondsPerQuestion());
        assertNull(opt.dbPath());
    }

    @Test
    void testSnapshotImpliesDev() {
        LaunchOptions opt = LaunchOptions.parse("--snapshot");
        assertTrue(opt.isSnapshotMode());
        assertTrue(opt.isDevMode());
    }

    @Test
    void testDevFlag() {
        LaunchOptions opt = LaunchOptions.parse("--dev");
        assertTrue(opt.isDevMode());
        assertFalse(opt.isSnapshotMode());
    }

    @Test
    void testSeedDemo() {
        LaunchOptions opt = LaunchOptions.parse("--seed-demo");
        assertTrue(opt.isSeedDemo());
    }

    @Test
    void testSecondsPerQuestionIgnoredWithoutDev() {
        LaunchOptions opt = LaunchOptions.parse("--seconds-per-question=10");
        assertFalse(opt.isDevMode());
        assertEquals(75, opt.secondsPerQuestion());
    }

    @Test
    void testSecondsPerQuestionValidWithDev() {
        LaunchOptions opt = LaunchOptions.parse("--dev", "--seconds-per-question=2");
        assertTrue(opt.isDevMode());
        assertEquals(2, opt.secondsPerQuestion());

        LaunchOptions optMin = LaunchOptions.parse("--dev", "--seconds-per-question=1");
        assertEquals(1, optMin.secondsPerQuestion());

        LaunchOptions optMax = LaunchOptions.parse("--dev", "--seconds-per-question=75");
        assertEquals(75, optMax.secondsPerQuestion());
    }

    @Test
    void testSecondsPerQuestionInvalidRangeWithDev() {
        LaunchOptions optZero = LaunchOptions.parse("--dev", "--seconds-per-question=0");
        assertEquals(75, optZero.secondsPerQuestion());

        LaunchOptions optNegative = LaunchOptions.parse("--dev", "--seconds-per-question=-5");
        assertEquals(75, optNegative.secondsPerQuestion());

        LaunchOptions optTooLarge = LaunchOptions.parse("--dev", "--seconds-per-question=76");
        assertEquals(75, optTooLarge.secondsPerQuestion());
    }

    @Test
    void testSecondsPerQuestionInvalidFormatWithDev() {
        LaunchOptions opt = LaunchOptions.parse("--dev", "--seconds-per-question=invalid");
        assertEquals(75, opt.secondsPerQuestion());
    }

    @Test
    void testDbPathIgnoredWithoutDev() {
        LaunchOptions opt = LaunchOptions.parse("--db=test.db");
        assertFalse(opt.isDevMode());
        assertNull(opt.dbPath());
    }

    @Test
    void testDbPathWithDev() {
        LaunchOptions opt = LaunchOptions.parse("--dev", "--db=custom_app.db");
        assertTrue(opt.isDevMode());
        assertEquals("custom_app.db", opt.dbPath());
    }

    @Test
    void testAppConfigIntegration() {
        LaunchOptions opt = LaunchOptions.parse("--dev", "--seconds-per-question=5", "--db=test_int.db");
        AppConfig.init(opt);
        assertTrue(AppConfig.isDevMode());
        assertEquals(5, AppConfig.secondsPerQuestion());
        assertEquals(5, AppConfig.getSecondsPerQuestion());
        assertEquals("test_int.db", AppConfig.getDbPath());
    }
}

