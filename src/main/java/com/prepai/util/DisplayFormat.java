package com.prepai.util;

import com.prepai.config.AppConfig;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DisplayFormat {

    private static final DisplayFormat DEFAULT_INSTANCE = new DisplayFormat();

    private static final DateTimeFormatter SAME_YEAR_FORMAT =
            DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter PREVIOUS_YEAR_FORMAT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final Clock clock;
    private final ZoneId zoneId;

    public DisplayFormat() {
        this(Clock.systemDefaultZone(), ZoneId.systemDefault());
    }

    public DisplayFormat(Clock clock, ZoneId zoneId) {
        this.clock = clock;
        this.zoneId = zoneId;
    }

    public static DisplayFormat getDefault() {
        return DEFAULT_INSTANCE;
    }

    public String greeting() {
        LocalTime time = LocalTime.now(clock.withZone(zoneId));
        if (!time.isBefore(LocalTime.of(5, 0)) && time.isBefore(LocalTime.of(12, 0))) {
            return "Good morning";
        }
        if (!time.isBefore(LocalTime.of(12, 0)) && time.isBefore(LocalTime.of(17, 0))) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    public String relativeDate(String isoUtc) {
        if (isoUtc == null || isoUtc.isBlank()) {
            return "";
        }
        Instant instant = Instant.parse(isoUtc);
        ZonedDateTime zdt = instant.atZone(zoneId);
        ZonedDateTime now = ZonedDateTime.now(clock.withZone(zoneId));

        if (zdt.toLocalDate().isEqual(now.toLocalDate())) {
            return String.format(Locale.ENGLISH, "Today, %02d:%02d", zdt.getHour(), zdt.getMinute());
        }
        if (zdt.toLocalDate().isEqual(now.toLocalDate().minusDays(1))) {
            return String.format(Locale.ENGLISH, "Yesterday, %02d:%02d", zdt.getHour(), zdt.getMinute());
        }
        if (zdt.getYear() == now.getYear()) {
            return SAME_YEAR_FORMAT.format(zdt);
        }
        return PREVIOUS_YEAR_FORMAT.format(zdt);
    }

    public String fullDate(String isoUtc) {
        if (isoUtc == null || isoUtc.isBlank()) {
            return "";
        }
        Instant instant = Instant.parse(isoUtc);
        ZonedDateTime zdt = instant.atZone(zoneId);
        return FULL_DATE_FORMAT.format(zdt);
    }

    public static String formatFullDate(String isoUtc) {
        return DEFAULT_INSTANCE.fullDate(isoUtc);
    }

    public static String duration(int seconds) {
        if (seconds < 0) {
            seconds = 0;
        }
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format(Locale.ENGLISH, "%dm %ds", mins, secs);
    }

    public static String percent(double scorePercent) {
        return Math.round(scorePercent) + "%";
    }

    public static String formatMmSs(int seconds) {
        if (seconds < 0) {
            seconds = 0;
        }
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format(Locale.ENGLISH, "%02d:%02d", mins, secs);
    }

    public static String timeLimit(int questionCount) {
        return formatMmSs(questionCount * AppConfig.getSecondsPerQuestion());
    }
}
