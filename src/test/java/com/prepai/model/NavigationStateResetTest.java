package com.prepai.model;

import com.prepai.service.SessionManager;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class NavigationStateResetTest {

    @Test
    void testNavigationStateResetClearsAllFields() {
        NavigationState state = new NavigationState();
        QuizSetup setup = new QuizSetup(Set.of(1, 2), Difficulty.HARD, 20);
        state.setPendingQuizSetup(setup);
        state.setTargetAttemptId(42);
        state.setLastAttemptId(99);
        state.setStartPosition(5);
        state.setTargetSection("appearance");

        assertEquals(setup, state.getPendingQuizSetup());
        assertEquals(42, state.getTargetAttemptId());
        assertEquals(99, state.getLastAttemptId());
        assertEquals(5, state.getStartPosition());
        assertEquals("appearance", state.getTargetSection());

        state.reset();

        assertNull(state.getPendingQuizSetup());
        assertNull(state.getTargetAttemptId());
        assertNull(state.getLastAttemptId());
        assertNull(state.getStartPosition());
        assertNull(state.getTargetSection());
    }

    @Test
    void testPracticeSetupNotPrefilledAfterLogoutAndNewLogin() {
        SessionManager sessionManager = new SessionManager();
        NavigationState navigationState = new NavigationState();

        User userA = new User(1, "User A", "a@example.com", "hash", "2026-11-08T00:00:00Z");
        User userB = new User(2, "User B", "b@example.com", "hash", "2026-11-08T00:00:00Z");

        sessionManager.setCurrentUser(userA);
        QuizSetup setupA = new QuizSetup(Set.of(1, 3, 5), Difficulty.HARD, 30);
        navigationState.setPendingQuizSetup(setupA);

        assertEquals(setupA, navigationState.getPendingQuizSetup());

        sessionManager.clear();
        navigationState.reset();

        assertNull(sessionManager.getCurrentUser());
        assertNull(navigationState.getPendingQuizSetup());

        sessionManager.setCurrentUser(userB);

        assertNull(navigationState.getPendingQuizSetup());
    }
}
