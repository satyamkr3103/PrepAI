package com.prepai.util;

import com.prepai.util.ScreenNavigator.Screen;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccessPolicyTest {

    @Test
    void testPublicScreensAlwaysAllowed() {
        assertTrue(AccessPolicy.canOpen(Screen.SIGN_IN, false));
        assertTrue(AccessPolicy.canOpen(Screen.SIGN_IN, true));
        assertTrue(AccessPolicy.canOpen(Screen.CREATE_ACCOUNT, false));
        assertTrue(AccessPolicy.canOpen(Screen.CREATE_ACCOUNT, true));
    }

    @Test
    void testProtectedScreensRequireLogin() {
        assertFalse(AccessPolicy.canOpen(Screen.APP_SHELL, false));
        assertFalse(AccessPolicy.canOpen(Screen.ACTIVE_QUIZ, false));

        assertTrue(AccessPolicy.canOpen(Screen.APP_SHELL, true));
        assertTrue(AccessPolicy.canOpen(Screen.ACTIVE_QUIZ, true));
    }

    @Test
    void testNullScreenReturnsFalse() {
        assertFalse(AccessPolicy.canOpen(null, false));
        assertFalse(AccessPolicy.canOpen(null, true));
    }
}
