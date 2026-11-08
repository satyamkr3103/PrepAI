package com.prepai.model;

public record SequencedScorePoint(
        int sequenceNumber,
        int attemptId,
        String submittedAt,
        double scorePercent
) {
}

