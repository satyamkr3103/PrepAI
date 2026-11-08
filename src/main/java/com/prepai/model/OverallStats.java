package com.prepai.model;

public record OverallStats(
        int attemptsCount,
        int questionsAnswered,
        double averageScore,
        double bestScore
) {
    public int quizzesTaken() {
        return attemptsCount;
    }
}

