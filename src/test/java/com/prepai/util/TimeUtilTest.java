package com.prepai.util;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class TimeUtilTest {

    @Test
    void testNowUtcFormatAndSortability() {
        String ts1 = TimeUtil.nowUtc();
        assertNotNull(ts1);
        assertTrue(ts1.endsWith("Z"), "Timestamp must end with Z for UTC");

        Instant parsed = TimeUtil.parse(ts1);
        assertNotNull(parsed);

        String ts2 = TimeUtil.nowUtc();
        assertTrue(ts1.compareTo(ts2) <= 0, "ISO-8601 UTC strings must be chronologically sortable");
    }

    @Test
    void testDaysAgoIso() {
        String sinceDate = TimeUtil.daysAgoIso(7);
        assertNotNull(sinceDate);
        assertTrue(sinceDate.endsWith("Z"));

        Instant sinceInstant = TimeUtil.parse(sinceDate);
        Instant now = Instant.now();
        long daysDiff = ChronoUnit.DAYS.between(sinceInstant, now);
        assertEquals(7, daysDiff);
    }

    @Test
    void testToLocalDisplay() {
        String utc = "2026-11-08T10:30:00Z";
        String display = TimeUtil.toLocalDisplay(utc);
        assertNotNull(display);
        assertFalse(display.isBlank());
        assertTrue(display.contains("2026"));
    }
}

