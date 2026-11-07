package com.prepai.controller.quiz;

import java.util.concurrent.atomic.AtomicReference;

public class SubmitGuard {

    public enum State {
        IDLE,
        SAVING,
        SAVED,
        FAILED
    }

    private final AtomicReference<State> state = new AtomicReference<>(State.IDLE);

    public boolean tryAcquire() {
        if (state.compareAndSet(State.IDLE, State.SAVING)) {
            return true;
        }
        if (state.get() == State.FAILED) {
            state.set(State.SAVING);
            return true;
        }
        return false;
    }

    public void markSaved() {
        state.set(State.SAVED);
    }

    public void markFailed() {
        state.set(State.FAILED);
    }

    public State getState() {
        return state.get();
    }
}

