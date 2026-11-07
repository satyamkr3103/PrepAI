package com.prepai.model;

import java.util.Objects;

public class McqQuestion extends Question {

    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final String optionD;
    private final AnswerOption correctOption;

    public McqQuestion(int id, int categoryId, Difficulty difficulty, String text,
                       String optionA, String optionB, String optionC, String optionD,
                       AnswerOption correctOption, String explanation) {
        super(id, categoryId, difficulty, text, explanation);
        this.optionA = Objects.requireNonNull(optionA, "Option A cannot be null").trim();
        this.optionB = Objects.requireNonNull(optionB, "Option B cannot be null").trim();
        this.optionC = Objects.requireNonNull(optionC, "Option C cannot be null").trim();
        this.optionD = Objects.requireNonNull(optionD, "Option D cannot be null").trim();
        this.correctOption = Objects.requireNonNull(correctOption, "Correct option cannot be null");

        if (this.optionA.isEmpty() || this.optionB.isEmpty()
                || this.optionC.isEmpty() || this.optionD.isEmpty()) {
            throw new IllegalArgumentException("Options cannot be blank");
        }
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public AnswerOption getCorrectOption() {
        return correctOption;
    }

    public String getOption(AnswerOption option) {
        if (option == null) {
            return null;
        }
        return switch (option) {
            case A -> optionA;
            case B -> optionB;
            case C -> optionC;
            case D -> optionD;
        };
    }
}

