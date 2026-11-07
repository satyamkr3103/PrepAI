package com.prepai.service;

import com.prepai.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionManagerTest {

    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManager();
    }

    @Test
    void testInitialStateLoggedOut() {
        assertFalse(sessionManager.isLoggedIn());
        assertNull(sessionManager.getCurrentUser());
    }

    @Test
    void testSetCurrentUserStoresWithoutHash() {
        User user = new User(1, "Ananya Kumar", "ananya@university.edu", "pbkdf2$secret-hash", "2026-11-08T00:00:00Z");
        sessionManager.setCurrentUser(user);

        assertTrue(sessionManager.isLoggedIn());
        User sessionUser = sessionManager.getCurrentUser();
        assertNotNull(sessionUser);
        assertEquals(1, sessionUser.getId());
        assertEquals("Ananya Kumar", sessionUser.getFullName());
        assertEquals("ananya@university.edu", sessionUser.getEmail());
        assertNull(sessionUser.getPasswordHash());
    }

    @Test
    void testClearSession() {
        User user = new User(1, "Ananya Kumar", "ananya@university.edu", "pbkdf2$hash", "2026-11-08T00:00:00Z");
        sessionManager.setCurrentUser(user);
        assertTrue(sessionManager.isLoggedIn());

        sessionManager.clear();
        assertFalse(sessionManager.isLoggedIn());
        assertNull(sessionManager.getCurrentUser());
    }

    @Test
    void testSetNullUserLogsOut() {
        User user = new User(1, "Ananya Kumar", "ananya@university.edu", null, "2026-11-08T00:00:00Z");
        sessionManager.setCurrentUser(user);
        assertTrue(sessionManager.isLoggedIn());

        sessionManager.setCurrentUser(null);
        assertFalse(sessionManager.isLoggedIn());
        assertNull(sessionManager.getCurrentUser());
    }
}

