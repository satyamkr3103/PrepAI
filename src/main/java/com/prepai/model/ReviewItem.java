package com.prepai.model;

public record ReviewItem(
        int position,
        McqQuestion question,
        AnswerOption selectedOption,
        boolean isCorrect
) {
}

