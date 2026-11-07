package com.prepai.controller.quiz;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubmitGuardTest {

    @Test
    void testGuardTransitionsFromIdleToSavingOnce() {
        SubmitGuard guard = new SubmitGuard();
        assertEquals(SubmitGuard.State.IDLE, guard.getState());

        assertTrue(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVING, guard.getState());

        assertFalse(guard.tryAcquire());
        assertFalse(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVING, guard.getState());
    }

    @Test
    void testGuardSavedCannotReacquire() {
        SubmitGuard guard = new SubmitGuard();
        assertTrue(guard.tryAcquire());
        guard.markSaved();
        assertEquals(SubmitGuard.State.SAVED, guard.getState());

        assertFalse(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVED, guard.getState());
    }

    @Test
    void testGuardFailedCanRetry() {
        SubmitGuard guard = new SubmitGuard();
        assertTrue(guard.tryAcquire());
        guard.markFailed();
        assertEquals(SubmitGuard.State.FAILED, guard.getState());

        assertTrue(guard.tryAcquire());
        assertEquals(SubmitGuard.State.SAVING, guard.getState());
    }
}

