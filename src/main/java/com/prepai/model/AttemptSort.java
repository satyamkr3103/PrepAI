package com.prepai.model;

public enum AttemptSort {
    DATE("submitted_at"),
    SCORE("score_percent"),
    DURATION("time_taken_seconds");

    private final String columnName;

    AttemptSort(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }
}

