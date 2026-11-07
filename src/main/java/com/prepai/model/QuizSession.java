package com.prepai.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class QuizSession {

    private final List<McqQuestion> questions;
    private final QuizSetup setup;
    private final int timeLimitSeconds;
    private final Map<Integer, AnswerOption> selectedAnswers;
    private int currentIndex;

    public QuizSession(List<McqQuestion> questions, QuizSetup setup, int timeLimitSeconds) {
        Objects.requireNonNull(questions, "Questions list cannot be null");
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Questions list cannot be empty");
        }
        this.questions = List.copyOf(questions);
        this.setup = setup;
        this.timeLimitSeconds = timeLimitSeconds;
        this.selectedAnswers = new HashMap<>();
        this.currentIndex = 0;
    }

    public List<McqQuestion> getQuestions() {
        return questions;
    }

    public QuizSetup getSetup() {
        return setup;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public McqQuestion getCurrentQuestion() {
        return questions.get(currentIndex);
    }

    public boolean isFirst() {
        return currentIndex == 0;
    }

    public boolean isLast() {
        return currentIndex == questions.size() - 1;
    }

    public void goTo(int index) {
        if (index >= 0 && index < questions.size()) {
            this.currentIndex = index;
        }
    }

    public void next() {
        if (!isLast()) {
            this.currentIndex++;
        }
    }

    public void previous() {
        if (!isFirst()) {
            this.currentIndex--;
        }
    }

    public void select(int position, AnswerOption option) {
        validatePosition(position);
        if (option != null) {
            selectedAnswers.put(position, option);
        } else {
            selectedAnswers.remove(position);
        }
    }

    public void clear(int position) {
        validatePosition(position);
        selectedAnswers.remove(position);
    }

    public AnswerOption getSelectedAnswer(int position) {
        validatePosition(position);
        return selectedAnswers.get(position);
    }

    public boolean isAnswered(int position) {
        validatePosition(position);
        return selectedAnswers.containsKey(position);
    }

    public int answeredCount() {
        return selectedAnswers.size();
    }

    public List<Integer> unansweredPositions() {
        List<Integer> list = new ArrayList<>();
        for (int pos = 1; pos <= questions.size(); pos++) {
            if (!selectedAnswers.containsKey(pos)) {
                list.add(pos);
            }
        }
        return Collections.unmodifiableList(list);
    }

    public Map<Integer, AnswerOption> getAnswersSnapshot() {
        return Map.copyOf(selectedAnswers);
    }

    private void validatePosition(int position) {
        if (position < 1 || position > questions.size()) {
            throw new IndexOutOfBoundsException("Position out of bounds: " + position + " (1.." + questions.size() + ")");
        }
    }
}

