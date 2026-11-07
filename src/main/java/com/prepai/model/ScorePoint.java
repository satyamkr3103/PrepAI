package com.prepai.model;

public record ScorePoint(
        int attemptId,
        String submittedAt,
        double scorePercent
) {
}

