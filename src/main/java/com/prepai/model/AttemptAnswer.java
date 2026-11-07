package com.prepai.model;

public class AttemptAnswer {

    private final int id;
    private final int attemptId;
    private final int questionId;
    private final int position;
    private final AnswerOption selectedOption;
    private final boolean isCorrect;

    public AttemptAnswer(int id, int attemptId, int questionId, int position,
                         AnswerOption selectedOption, boolean isCorrect) {
        if (position <= 0) {
            throw new IllegalArgumentException("Position must be positive");
        }
        if (selectedOption == null && isCorrect) {
            throw new IllegalArgumentException("Unanswered question cannot be marked correct");
        }
        this.id = id;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.position = position;
        this.selectedOption = selectedOption;
        this.isCorrect = isCorrect;
    }

    public int getId() {
        return id;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public int getPosition() {
        return position;
    }

    public AnswerOption getSelectedOption() {
        return selectedOption;
    }

    public boolean isCorrect() {
        return isCorrect;
    }
}

