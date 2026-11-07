package com.prepai.model;

import java.util.Objects;

public class QuizAttempt {

    private final int id;
    private final int userId;
    private final Difficulty difficulty;
    private final int questionCount;
    private final int timeLimitSeconds;
    private final int timeTakenSeconds;
    private final int correctCount;
    private final int wrongCount;
    private final int unansweredCount;
    private final double scorePercent;
    private final boolean autoSubmitted;
    private final String submittedAt;

    public QuizAttempt(int id, int userId, Difficulty difficulty, int questionCount,
                       int timeLimitSeconds, int timeTakenSeconds, int correctCount,
                       int wrongCount, int unansweredCount, double scorePercent,
                       boolean autoSubmitted, String submittedAt) {
        if (correctCount + wrongCount + unansweredCount != questionCount) {
            throw new IllegalArgumentException("Sum of answers must equal questionCount");
        }
        this.id = id;
        this.userId = userId;
        this.difficulty = Objects.requireNonNull(difficulty, "Difficulty cannot be null");
        this.questionCount = questionCount;
        this.timeLimitSeconds = timeLimitSeconds;
        this.timeTakenSeconds = timeTakenSeconds;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.unansweredCount = unansweredCount;
        this.scorePercent = scorePercent;
        this.autoSubmitted = autoSubmitted;
        this.submittedAt = Objects.requireNonNull(submittedAt, "Submitted at timestamp cannot be null");
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public int getUnansweredCount() {
        return unansweredCount;
    }

    public double getScorePercent() {
        return scorePercent;
    }

    public boolean isAutoSubmitted() {
        return autoSubmitted;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }
}

