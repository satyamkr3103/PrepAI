package com.prepai.model;

import java.util.List;

public record ReviewData(
        AttemptSummary summary,
        List<ReviewItem> items,
        int correctCount,
        int incorrectCount,
        int notAnsweredCount
) {
}

