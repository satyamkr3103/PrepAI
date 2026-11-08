package com.prepai.util;

import com.prepai.util.ScreenNavigator.Screen;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccessPolicyTest {

    @Test
    void testPublicScreensAlwaysAllowed() {
        assertTrue(AccessPolicy.canOpen(Screen.SIGN_IN, false, false));
        assertTrue(AccessPolicy.canOpen(Screen.SIGN_IN, false, true));
        assertTrue(AccessPolicy.canOpen(Screen.SIGN_IN, true, false));
        assertTrue(AccessPolicy.canOpen(Screen.CREATE_ACCOUNT, false, false));
        assertTrue(AccessPolicy.canOpen(Screen.CREATE_ACCOUNT, true, false));
    }

    @Test
    void testProtectedScreensRequireLoginWhenDevModeFalse() {
        assertFalse(AccessPolicy.canOpen(Screen.APP_SHELL, false, false));
        assertFalse(AccessPolicy.canOpen(Screen.ACTIVE_QUIZ, false, false));

        assertTrue(AccessPolicy.canOpen(Screen.APP_SHELL, true, false));
        assertTrue(AccessPolicy.canOpen(Screen.ACTIVE_QUIZ, true, false));
    }

    @Test
    void testProtectedScreensBypassedWhenDevModeTrue() {
        assertTrue(AccessPolicy.canOpen(Screen.APP_SHELL, false, true));
        assertTrue(AccessPolicy.canOpen(Screen.ACTIVE_QUIZ, false, true));
    }

    @Test
    void testNullScreenReturnsFalse() {
        assertFalse(AccessPolicy.canOpen(null, false, false));
        assertFalse(AccessPolicy.canOpen(null, true, true));
    }
}
