package com.prepai.util;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScoreComparisonTest {

    @Test
    void testAbovePlural() {
        Optional<String> res = ScoreComparison.compare(85.0, OptionalDouble.of(72.0));
        assertTrue(res.isPresent());
        assertEquals("13 points above your average of 72%", res.get());
    }

    @Test
    void testAboveSingular() {
        Optional<String> res = ScoreComparison.compare(73.0, OptionalDouble.of(72.0));
        assertTrue(res.isPresent());
        assertEquals("1 point above your average of 72%", res.get());
    }

    @Test
    void testBelowPlural() {
        Optional<String> res = ScoreComparison.compare(70.0, OptionalDouble.of(72.0));
        assertTrue(res.isPresent());
        assertEquals("2 points below your average of 72%", res.get());
    }

    @Test
    void testBelowSingular() {
        Optional<String> res = ScoreComparison.compare(71.0, OptionalDouble.of(72.0));
        assertTrue(res.isPresent());
        assertEquals("1 point below your average of 72%", res.get());
    }

    @Test
    void testEqual() {
        Optional<String> res = ScoreComparison.compare(72.0, OptionalDouble.of(72.0));
        assertTrue(res.isPresent());
        assertEquals("In line with your average of 72%", res.get());
    }

    @Test
    void testNone() {
        Optional<String> resEmpty = ScoreComparison.compare(85.0, OptionalDouble.empty());
        assertTrue(resEmpty.isEmpty());

        Optional<String> resNull = ScoreComparison.compare(85.0, null);
        assertTrue(resNull.isEmpty());
    }
}

