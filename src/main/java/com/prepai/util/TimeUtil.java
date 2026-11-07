package com.prepai.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class TimeUtil {

    private static final DateTimeFormatter UTC_FORMATTER = DateTimeFormatter.ISO_INSTANT;
    private static final DateTimeFormatter LOCAL_DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a");

    private TimeUtil() {
    }

    public static String nowUtc() {
        return UTC_FORMATTER.format(Instant.now().truncatedTo(ChronoUnit.SECONDS));
    }

    public static Instant parse(String utcIsoString) {
        if (utcIsoString == null || utcIsoString.isBlank()) {
            return null;
        }
        return Instant.parse(utcIsoString);
    }

    public static String toLocalDisplay(String utcIsoString) {
        Instant instant = parse(utcIsoString);
        if (instant == null) {
            return "";
        }
        return LOCAL_DISPLAY_FORMATTER.format(instant.atZone(ZoneId.systemDefault()));
    }

    public static String cutoffDaysAgo(int days) {
        return UTC_FORMATTER.format(
                Instant.now().minus(days, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS));
    }
}

