package com.prepai.util;

import com.prepai.exception.DatabaseException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorReporterTest {

    private static class MutableClock extends Clock {
        private final AtomicLong currentMillis;
        private final ZoneId zone = ZoneId.of("UTC");

        public MutableClock(long startMillis) {
            this.currentMillis = new AtomicLong(startMillis);
        }

        public void advanceMillis(long millis) {
            currentMillis.addAndGet(millis);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(currentMillis.get());
        }

        @Override
        public long millis() {
            return currentMillis.get();
        }
    }

    @Test
    void testFirstErrorInvokesSink() {
        MutableClock clock = new MutableClock(1_000_000L);
        List<String> messages = new ArrayList<>();
        ErrorReporter reporter = new ErrorReporter(clock, messages::add);

        boolean reported = reporter.report(new DatabaseException("DB failure"));

        assertTrue(reported);
        assertEquals(1, messages.size());
        assertEquals(Messages.DATA_LOAD_ERROR, messages.get(0));
    }

    @Test
    void testThrottleWithinTenSeconds() {
        MutableClock clock = new MutableClock(1_000_000L);
        List<String> messages = new ArrayList<>();
        ErrorReporter reporter = new ErrorReporter(clock, messages::add);

        assertTrue(reporter.report(new DatabaseException("First failure")));
        assertEquals(1, messages.size());

        clock.advanceMillis(5_000L);
        assertFalse(reporter.report(new RuntimeException("Second failure")));
        assertEquals(1, messages.size());

        clock.advanceMillis(4_999L);
        assertFalse(reporter.report(new RuntimeException("Third failure at 9999ms")));
        assertEquals(1, messages.size());

        clock.advanceMillis(100L);
        assertTrue(reporter.report(new RuntimeException("Fourth failure at 10099ms")));
        assertEquals(2, messages.size());
        assertEquals(Messages.GENERIC_ERROR, messages.get(1));
    }

    @Test
    void testNeverThrowsWhenSinkThrows() {
        MutableClock clock = new MutableClock(1_000_000L);
        ErrorReporter reporter = new ErrorReporter(clock, msg -> {
            throw new RuntimeException("UI sink failure");
        });

        boolean result = reporter.report(new RuntimeException("Boom"));
        assertFalse(result);
    }

    @Test
    void testNullThrowableReportsGenericError() {
        MutableClock clock = new MutableClock(1_000_000L);
        List<String> messages = new ArrayList<>();
        ErrorReporter reporter = new ErrorReporter(clock, messages::add);

        assertTrue(reporter.report(null));
        assertEquals(1, messages.size());
        assertEquals(Messages.GENERIC_ERROR, messages.get(0));
    }
}

