package com.prepai.util;

import java.time.Clock;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ErrorReporter {

    private static final Logger LOGGER = Logger.getLogger(ErrorReporter.class.getName());
    private static final long THROTTLE_INTERVAL_MILLIS = 10_000L;

    private final Clock clock;
    private final Consumer<String> sink;
    private final AtomicLong lastReportTimeMillis = new AtomicLong(0L);

    public ErrorReporter(Clock clock, Consumer<String> sink) {
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
        this.sink = Objects.requireNonNull(sink, "Sink cannot be null");
    }

    public boolean report(Throwable throwable) {
        try {
            long now = clock.millis();
            long last = lastReportTimeMillis.get();

            if (last != 0L && (now - last) < THROTTLE_INTERVAL_MILLIS) {
                LOGGER.log(Level.FINE, "Error dialog throttled (reported within last 10s)");
                return false;
            }

            boolean updated = lastReportTimeMillis.compareAndSet(last, now);
            if (!updated) {
                return false;
            }

            String message = ErrorMessages.forThrowable(throwable);
            sink.accept(message);
            return true;
        } catch (Throwable t) {
            try {
                LOGGER.log(Level.SEVERE, "ErrorReporter failed to process error", t);
            } catch (Throwable ignored) {
            }
            return false;
        }
    }

    public long getLastReportTimeMillis() {
        return lastReportTimeMillis.get();
    }
}

