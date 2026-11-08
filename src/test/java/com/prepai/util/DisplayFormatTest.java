package com.prepai.util;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DisplayFormatTest {

    @Test
    public void testGreetingBoundaries() {
        ZoneId zone = ZoneOffset.UTC;

        DisplayFormat df0459 = new DisplayFormat(Clock.fixed(Instant.parse("2026-10-21T04:59:00Z"), zone), zone);
        assertEquals("Good evening", df0459.greeting());

        DisplayFormat df0500 = new DisplayFormat(Clock.fixed(Instant.parse("2026-10-21T05:00:00Z"), zone), zone);
        assertEquals("Good morning", df0500.greeting());

        DisplayFormat df1159 = new DisplayFormat(Clock.fixed(Instant.parse("2026-10-21T11:59:59Z"), zone), zone);
        assertEquals("Good morning", df1159.greeting());

        DisplayFormat df1200 = new DisplayFormat(Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), zone), zone);
        assertEquals("Good afternoon", df1200.greeting());

        DisplayFormat df1659 = new DisplayFormat(Clock.fixed(Instant.parse("2026-10-21T16:59:59Z"), zone), zone);
        assertEquals("Good afternoon", df1659.greeting());

        DisplayFormat df1700 = new DisplayFormat(Clock.fixed(Instant.parse("2026-10-21T17:00:00Z"), zone), zone);
        assertEquals("Good evening", df1700.greeting());
    }

    @Test
    public void testRelativeDate() {
        ZoneId zone = ZoneOffset.UTC;
        Clock clock = Clock.fixed(Instant.parse("2026-10-21T15:00:00Z"), zone);
        DisplayFormat df = new DisplayFormat(clock, zone);

        assertEquals("Today, 15:10", df.relativeDate("2026-10-21T15:10:00Z"));
        assertEquals("Yesterday, 21:04", df.relativeDate("2026-10-20T21:04:00Z"));
        assertEquals("12 May, 11:22", df.relativeDate("2026-05-12T11:22:00Z"));
        assertEquals("21 Oct 2025", df.relativeDate("2025-10-21T10:00:00Z"));
        assertEquals("", df.relativeDate(null));
        assertEquals("", df.relativeDate(""));
    }

    @Test
    public void testFullDate() {
        ZoneId zone = ZoneOffset.UTC;
        Clock clock = Clock.fixed(Instant.parse("2026-11-08T12:00:00Z"), zone);
        DisplayFormat df = new DisplayFormat(clock, zone);

        assertEquals("8 Nov 2026", df.fullDate("2026-11-08T10:30:00Z"));
        assertEquals("1 Jan 2025", df.fullDate("2025-01-01T00:00:00Z"));
        assertEquals("", df.fullDate(null));
        assertEquals("", df.fullDate(""));
    }

    @Test
    public void testDuration() {
        assertEquals("14m 22s", DisplayFormat.duration(862));
        assertEquals("0m 0s", DisplayFormat.duration(0));
        assertEquals("0m 0s", DisplayFormat.duration(-5));
        assertEquals("1m 15s", DisplayFormat.duration(75));
        assertEquals("25m 0s", DisplayFormat.duration(1500));
    }

    @Test
    public void testPercent() {
        assertEquals("72%", DisplayFormat.percent(71.6));
        assertEquals("71%", DisplayFormat.percent(71.4));
        assertEquals("72%", DisplayFormat.percent(71.5));
        assertEquals("0%", DisplayFormat.percent(0.0));
        assertEquals("100%", DisplayFormat.percent(100.0));
    }

    @Test
    public void testTimeLimit() {
        assertEquals("12:30", DisplayFormat.timeLimit(10));
        assertEquals("25:00", DisplayFormat.timeLimit(20));
        assertEquals("37:30", DisplayFormat.timeLimit(30));
    }

    @Test
    public void testFormatMmSs() {
        assertEquals("00:00", DisplayFormat.formatMmSs(0));
        assertEquals("00:00", DisplayFormat.formatMmSs(-10));
        assertEquals("01:45", DisplayFormat.formatMmSs(105));
        assertEquals("25:00", DisplayFormat.formatMmSs(1500));
    }
}
