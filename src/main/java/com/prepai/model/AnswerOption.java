package com.prepai.model;

public enum AnswerOption {
    A, B, C, D;

    public static AnswerOption fromString(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return valueOf(text.trim().toUpperCase());
    }
}

