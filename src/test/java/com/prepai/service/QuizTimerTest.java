package com.prepai.service;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizTimerTest {

    @Test
    void testRemainingSecondsCalculation() {
        long now = 10_000_000_000L;

        assertEquals(0, QuizTimer.remainingSeconds(now, now));
        assertEquals(0, QuizTimer.remainingSeconds(now - 1_000_000_000L, now));
        assertEquals(1, QuizTimer.remainingSeconds(now + 1_000_000_000L, now));
        assertEquals(1, QuizTimer.remainingSeconds(now + 500_000_000L, now));
        assertEquals(2, QuizTimer.remainingSeconds(now + 1_000_000_001L, now));
        assertEquals(5, QuizTimer.remainingSeconds(now + 5_000_000_000L, now));
    }

    @Test
    void testCancelPreventsExpiry() throws InterruptedException {
        AtomicBoolean expired = new AtomicBoolean(false);
        QuizTimer timer = new QuizTimer(1, s -> {}, () -> expired.set(true));
        timer.start();
        timer.cancel();

        Thread.sleep(1200);
        assertFalse(expired.get());
        assertTrue(timer.isCancelled());
    }

    @Test
    void testExpiryFiresExactlyOnce() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger expireCount = new AtomicInteger(0);

        QuizTimer timer = new QuizTimer(1, s -> {}, () -> {
            expireCount.incrementAndGet();
            latch.countDown();
        });
        timer.start();

        boolean reachedZero = latch.await(2500, TimeUnit.MILLISECONDS);
        assertTrue(reachedZero);
        Thread.sleep(1200);

        assertEquals(1, expireCount.get());
        timer.cancel();
    }
}

