package com.prepai.util;

import com.prepai.util.ScreenNavigator.Screen;

public final class AccessPolicy {

    private AccessPolicy() {
    }

    public static boolean canOpen(Screen screen, boolean loggedIn) {
        if (screen == null) {
            return false;
        }
        if (!screen.isAuthRequired()) {
            return true;
        }
        return loggedIn;
    }
}
