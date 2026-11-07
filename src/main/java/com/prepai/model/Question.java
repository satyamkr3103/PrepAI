package com.prepai.model;

import java.util.Objects;

public abstract class Question {

    protected final int id;
    protected final int categoryId;
    protected final Difficulty difficulty;
    protected final String text;
    protected final String explanation;

    protected Question(int id, int categoryId, Difficulty difficulty, String text, String explanation) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Category ID must be positive");
        }
        this.id = id;
        this.categoryId = categoryId;
        this.difficulty = Objects.requireNonNull(difficulty, "Difficulty cannot be null");
        this.text = Objects.requireNonNull(text, "Question text cannot be null").trim();
        if (this.text.isEmpty()) {
            throw new IllegalArgumentException("Question text cannot be empty");
        }
        this.explanation = Objects.requireNonNull(explanation, "Explanation cannot be null").trim();
        if (this.explanation.isEmpty()) {
            throw new IllegalArgumentException("Explanation cannot be empty");
        }
    }

    public int getId() {
        return id;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getText() {
        return text;
    }

    public String getExplanation() {
        return explanation;
    }
}

