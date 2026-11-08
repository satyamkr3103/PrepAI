package com.prepai.util;

import com.prepai.model.Theme;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

public class ThemeSaveCoordinator {

    @FunctionalInterface
    public interface ThemeSaver {
        void save(int userId, Theme theme) throws Exception;
    }

    public interface ThemeSaveListener {
        void onSaveSuccess(Theme savedTheme);
        void onSaveFailure(Theme attemptedTheme, Throwable error);
    }

    private final ThemeSaver themeSaver;
    private final Executor executor;
    private final ThemeSaveListener listener;

    private int userId;
    private Theme desiredTheme;
    private Theme inFlightTheme;
    private boolean saving = false;
    private final AtomicInteger inFlightCount = new AtomicInteger(0);

    public ThemeSaveCoordinator(ThemeSaver themeSaver, Executor executor, ThemeSaveListener listener) {
        this.themeSaver = Objects.requireNonNull(themeSaver, "themeSaver cannot be null");
        this.executor = Objects.requireNonNull(executor, "executor cannot be null");
        this.listener = listener;
    }

    public synchronized void requestSave(int userId, Theme theme) {
        this.userId = userId;
        this.desiredTheme = theme;
        if (!saving) {
            triggerSaveLocked();
        }
    }

    public synchronized void retry() {
        if (!saving && desiredTheme != null) {
            triggerSaveLocked();
        }
    }

    private void triggerSaveLocked() {
        if (desiredTheme == null) {
            return;
        }
        this.saving = true;
        this.inFlightTheme = this.desiredTheme;
        final int targetUserId = this.userId;
        final Theme targetTheme = this.inFlightTheme;

        inFlightCount.incrementAndGet();

        executor.execute(() -> {
            try {
                themeSaver.save(targetUserId, targetTheme);
                onSaveCompleted(targetUserId, targetTheme, null);
            } catch (Throwable t) {
                onSaveCompleted(targetUserId, targetTheme, t);
            }
        });
    }

    private synchronized void onSaveCompleted(int targetUserId, Theme targetTheme, Throwable error) {
        inFlightCount.decrementAndGet();
        this.inFlightTheme = null;

        if (error != null) {
            this.saving = false;
            if (listener != null) {
                listener.onSaveFailure(targetTheme, error);
            }
            if (desiredTheme != null && desiredTheme != targetTheme) {
                triggerSaveLocked();
            }
            return;
        }

        if (listener != null) {
            listener.onSaveSuccess(targetTheme);
        }

        if (desiredTheme != null && desiredTheme != targetTheme) {
            triggerSaveLocked();
        } else {
            this.saving = false;
        }
    }

    public synchronized boolean isSaving() {
        return saving;
    }

    public int getInFlightCount() {
        return inFlightCount.get();
    }

    public synchronized Theme getDesiredTheme() {
        return desiredTheme;
    }
}

