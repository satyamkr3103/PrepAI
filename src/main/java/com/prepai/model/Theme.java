package com.prepai.model;

public enum Theme {
    LIGHT,
    DARK;

    public static Theme fromString(String name) {
        if (name == null) {
            return LIGHT;
        }
        try {
            return Theme.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return LIGHT;
        }
    }
}

