package com.prepai.service;

import com.prepai.model.User;

public class SessionManager {

    private volatile User currentUser;

    public SessionManager() {
        this.currentUser = null;
    }

    public void setCurrentUser(User user) {
        if (user != null) {
            this.currentUser = user.withoutPasswordHash();
        } else {
            this.currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void clear() {
        this.currentUser = null;
    }
}

