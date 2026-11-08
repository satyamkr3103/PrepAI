package com.prepai.model;

public record SubjectRank(
        int categoryId,
        String name,
        int sortOrder,
        int answered,
        int correct,
        double accuracyPercent,
        String tag
) {

    public CategoryPerformance toCategoryPerformance() {
        return new CategoryPerformance(categoryId, name, answered, correct);
    }

    public boolean isAttempted() {
        return answered > 0;
    }

    public boolean isEligibleForTag() {
        return answered >= 5;
    }
}

