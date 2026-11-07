package com.prepai.model;

public enum AttemptSort {
    DATE("submitted_at"),
    DIFFICULTY("difficulty"),
    SCORE("score_percent"),
    CORRECT("correct_count"),
    TIME("time_taken_seconds");

    private final String columnName;

    AttemptSort(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }
}
