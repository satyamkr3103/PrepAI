package com.prepai.util;

import com.prepai.model.Theme;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ThemeSaveCoordinatorTest {

    @Test
    void testRapidSequenceEndsWithLastRequestSaved() {
        AtomicReference<Theme> dbTheme = new AtomicReference<>(Theme.LIGHT);
        List<Theme> saveHistory = new ArrayList<>();

        ThemeSaveCoordinator coordinator = new ThemeSaveCoordinator(
                (userId, theme) -> {
                    dbTheme.set(theme);
                    saveHistory.add(theme);
                },
                Runnable::run,
                null
        );

        coordinator.requestSave(1, Theme.DARK);
        assertEquals(Theme.DARK, dbTheme.get());

        coordinator.requestSave(1, Theme.LIGHT);
        assertEquals(Theme.LIGHT, dbTheme.get());

        coordinator.requestSave(1, Theme.DARK);
        assertEquals(Theme.DARK, dbTheme.get());

        assertEquals(List.of(Theme.DARK, Theme.LIGHT, Theme.DARK), saveHistory);
    }

    @Test
    void testNeverTwoSavesInFlight() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        AtomicInteger activeConcurrentSaves = new AtomicInteger(0);
        AtomicInteger maxConcurrentSaves = new AtomicInteger(0);
        AtomicInteger completedCount = new AtomicInteger(0);

        CountDownLatch firstSaveBlocker = new CountDownLatch(1);

        ThemeSaveCoordinator coordinator = new ThemeSaveCoordinator(
                (userId, theme) -> {
                    int cur = activeConcurrentSaves.incrementAndGet();
                    maxConcurrentSaves.updateAndGet(max -> Math.max(max, cur));
                    if (completedCount.get() == 0) {
                        firstSaveBlocker.await(2, TimeUnit.SECONDS);
                    }
                    activeConcurrentSaves.decrementAndGet();
                    completedCount.incrementAndGet();
                },
                pool,
                null
        );

        coordinator.requestSave(1, Theme.DARK);
        coordinator.requestSave(1, Theme.LIGHT);
        coordinator.requestSave(1, Theme.DARK);

        firstSaveBlocker.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(3, TimeUnit.SECONDS));

        assertEquals(1, maxConcurrentSaves.get());
        assertEquals(Theme.DARK, coordinator.getDesiredTheme());
        assertFalse(coordinator.isSaving());
    }

    @Test
    void testFailureReportedAndRetrySucceeds() {
        AtomicBoolean shouldFail = new AtomicBoolean(true);
        AtomicReference<Theme> lastSaved = new AtomicReference<>();
        AtomicReference<Throwable> lastError = new AtomicReference<>();

        ThemeSaveCoordinator coordinator = new ThemeSaveCoordinator(
                (userId, theme) -> {
                    if (shouldFail.get()) {
                        throw new RuntimeException("Simulated database timeout");
                    }
                    lastSaved.set(theme);
                },
                Runnable::run,
                new ThemeSaveCoordinator.ThemeSaveListener() {
                    @Override
                    public void onSaveSuccess(Theme savedTheme) {
                        lastSaved.set(savedTheme);
                    }

                    @Override
                    public void onSaveFailure(Theme attemptedTheme, Throwable error) {
                        lastError.set(error);
                    }
                }
        );

        coordinator.requestSave(1, Theme.DARK);
        assertEquals(null, lastSaved.get());
        assertEquals("Simulated database timeout", lastError.get().getMessage());
        assertFalse(coordinator.isSaving());

        shouldFail.set(false);
        coordinator.retry();
        assertEquals(Theme.DARK, lastSaved.get());
    }

    @Test
    void testOutOfOrderCannotOverwriteLatestChoice() throws InterruptedException {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        List<Theme> committedSaves = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch latch = new CountDownLatch(1);

        ThemeSaveCoordinator coordinator = new ThemeSaveCoordinator(
                (userId, theme) -> {
                    Thread.sleep(10);
                    committedSaves.add(theme);
                },
                pool,
                new ThemeSaveCoordinator.ThemeSaveListener() {
                    @Override
                    public void onSaveSuccess(Theme savedTheme) {
                        if (savedTheme == Theme.DARK && committedSaves.size() >= 2) {
                            latch.countDown();
                        }
                    }

                    @Override
                    public void onSaveFailure(Theme attemptedTheme, Throwable error) {
                    }
                }
        );

        coordinator.requestSave(1, Theme.LIGHT);
        coordinator.requestSave(1, Theme.DARK);

        latch.await(2, TimeUnit.SECONDS);
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        assertEquals(Theme.DARK, committedSaves.get(committedSaves.size() - 1));
        assertEquals(Theme.DARK, coordinator.getDesiredTheme());
    }
}

