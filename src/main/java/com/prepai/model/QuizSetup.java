package com.prepai.model;

import java.util.Collections;
import java.util.Set;

public record QuizSetup(
        Set<Integer> categoryIds,
        Difficulty difficulty,
        int questionCount
) {
    public QuizSetup {
        categoryIds = categoryIds != null ? Collections.unmodifiableSet(categoryIds) : Collections.emptySet();
    }
}

