package com.prepai.model;

public class NavigationState {

    private QuizSetup pendingQuizSetup;
    private Integer targetAttemptId;
    private String targetSection;

    public NavigationState() {
    }

    public QuizSetup getPendingQuizSetup() {
        return pendingQuizSetup;
    }

    public void setPendingQuizSetup(QuizSetup pendingQuizSetup) {
        this.pendingQuizSetup = pendingQuizSetup;
    }

    public Integer getTargetAttemptId() {
        return targetAttemptId;
    }

    public void setTargetAttemptId(Integer targetAttemptId) {
        this.targetAttemptId = targetAttemptId;
    }

    public String getTargetSection() {
        return targetSection;
    }

    public void setTargetSection(String targetSection) {
        this.targetSection = targetSection;
    }

    public void clear() {
        this.pendingQuizSetup = null;
        this.targetAttemptId = null;
        this.targetSection = null;
    }
}

