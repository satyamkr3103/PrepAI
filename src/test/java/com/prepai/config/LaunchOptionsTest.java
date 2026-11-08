package com.prepai.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaunchOptionsTest {

    @AfterEach
    void resetConfig() {
        AppConfig.init(LaunchOptions.defaults());
    }

    @Test
    void testDefaults() {
        LaunchOptions opt = LaunchOptions.defaults();
        assertFalse(opt.isSeedDemo());
        assertEquals(75, opt.secondsPerQuestion());
        assertNull(opt.dbPath());
    }

    @Test
    void testSeedDemo() {
        LaunchOptions opt = LaunchOptions.parse("--seed-demo");
        assertTrue(opt.isSeedDemo());
    }

    @Test
    void testSecondsPerQuestionValid() {
        LaunchOptions opt = LaunchOptions.parse("--seconds-per-question=2");
        assertEquals(2, opt.secondsPerQuestion());

        LaunchOptions optMin = LaunchOptions.parse("--seconds-per-question=1");
        assertEquals(1, optMin.secondsPerQuestion());

        LaunchOptions optMax = LaunchOptions.parse("--seconds-per-question=75");
        assertEquals(75, optMax.secondsPerQuestion());
    }

    @Test
    void testSecondsPerQuestionInvalidRange() {
        LaunchOptions optZero = LaunchOptions.parse("--seconds-per-question=0");
        assertEquals(75, optZero.secondsPerQuestion());

        LaunchOptions optNegative = LaunchOptions.parse("--seconds-per-question=-5");
        assertEquals(75, optNegative.secondsPerQuestion());

        LaunchOptions optTooLarge = LaunchOptions.parse("--seconds-per-question=76");
        assertEquals(75, optTooLarge.secondsPerQuestion());
    }

    @Test
    void testSecondsPerQuestionInvalidFormat() {
        LaunchOptions opt = LaunchOptions.parse("--seconds-per-question=invalid");
        assertEquals(75, opt.secondsPerQuestion());
    }

    @Test
    void testDbPath() {
        LaunchOptions opt = LaunchOptions.parse("--db=custom_app.db");
        assertEquals("custom_app.db", opt.dbPath());
    }

    @Test
    void testAppConfigIntegration() {
        LaunchOptions opt = LaunchOptions.parse("--seconds-per-question=5", "--db=test_int.db");
        AppConfig.init(opt);
        assertEquals(5, AppConfig.secondsPerQuestion());
        assertEquals(5, AppConfig.getSecondsPerQuestion());
        assertEquals("test_int.db", AppConfig.getDbPath());
    }
}
