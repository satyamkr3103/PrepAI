package com.prepai.service;

import javafx.application.Platform;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class QuizTimer {

    private final ScheduledExecutorService scheduler;
    private final long deadlineNanos;
    private final Consumer<Integer> onTick;
    private final Runnable onExpired;
    private final AtomicBoolean expiredFired = new AtomicBoolean(false);
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private ScheduledFuture<?> tickTask;

    public static int remainingSeconds(long deadlineNanos, long nowNanos) {
        long diffNanos = deadlineNanos - nowNanos;
        if (diffNanos <= 0) {
            return 0;
        }
        return (int) ((diffNanos + 999_999_999L) / 1_000_000_000L);
    }

    public QuizTimer(int totalSeconds, Consumer<Integer> onTick, Runnable onExpired) {
        this.onTick = Objects.requireNonNull(onTick, "onTick callback cannot be null");
        this.onExpired = Objects.requireNonNull(onExpired, "onExpired callback cannot be null");
        this.deadlineNanos = System.nanoTime() + (totalSeconds * 1_000_000_000L);

        ThreadFactory threadFactory = r -> {
            Thread t = new Thread(r, "prepai-timer");
            t.setDaemon(true);
            return t;
        };
        this.scheduler = Executors.newSingleThreadScheduledExecutor(threadFactory);
    }

    public void start() {
        if (cancelled.get()) {
            return;
        }
        tickTask = scheduler.scheduleAtFixedRate(this::tick, 0, 1, TimeUnit.SECONDS);
    }

    private void tick() {
        if (cancelled.get()) {
            return;
        }
        int remaining = remainingSeconds(deadlineNanos, System.nanoTime());
        if (remaining <= 0) {
            if (expiredFired.compareAndSet(false, true)) {
                runOnFxThread(() -> {
                    onTick.accept(0);
                    onExpired.run();
                });
                cancel();
            }
        } else {
            runOnFxThread(() -> onTick.accept(remaining));
        }
    }

    public void cancel() {
        if (cancelled.compareAndSet(false, true)) {
            if (tickTask != null) {
                tickTask.cancel(false);
            }
            scheduler.shutdownNow();
        }
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    private static void runOnFxThread(Runnable action) {
        try {
            Platform.runLater(action);
        } catch (IllegalStateException e) {
            action.run();
        }
    }
}

