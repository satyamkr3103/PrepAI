package com.prepai.model;

import java.util.List;

public record AttemptSummary(
        int id,
        String submittedAt,
        Difficulty difficulty,
        List<String> categoryNames,
        int correct,
        int total,
        double scorePercent,
        int timeTaken,
        boolean autoSubmitted
) {
}

