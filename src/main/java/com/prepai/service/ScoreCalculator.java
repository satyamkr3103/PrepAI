package com.prepai.service;

import com.prepai.model.AttemptAnswer;

import java.util.List;

public final class ScoreCalculator {

    public record ScoreResult(
            int totalQuestions,
            int correctCount,
            int wrongCount,
            int unansweredCount,
            double scorePercent
    ) {
    }

    private ScoreCalculator() {
    }

    public static ScoreResult calculate(int totalQuestions, List<AttemptAnswer> answers) {
        if (totalQuestions <= 0) {
            throw new IllegalArgumentException("Total questions must be greater than zero");
        }

        int correct = 0;
        int wrong = 0;
        int unanswered = 0;

        if (answers != null) {
            for (AttemptAnswer ans : answers) {
                if (ans.getSelectedOption() == null) {
                    unanswered++;
                } else if (ans.isCorrect()) {
                    correct++;
                } else {
                    wrong++;
                }
            }
            if (answers.size() < totalQuestions) {
                unanswered += (totalQuestions - answers.size());
            }
        } else {
            unanswered = totalQuestions;
        }

        double percent = ((double) correct / (double) totalQuestions) * 100.0;
        return new ScoreResult(totalQuestions, correct, wrong, unanswered, percent);
    }
}

