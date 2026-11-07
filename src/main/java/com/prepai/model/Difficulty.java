package com.prepai.model;

public enum Difficulty {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    private final String displayName;

    Difficulty(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Difficulty fromString(String text) {
        if (text == null) {
            return null;
        }
        for (Difficulty d : values()) {
            if (d.name().equalsIgnoreCase(text) || d.displayName.equalsIgnoreCase(text)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Unknown difficulty: " + text);
    }
}

