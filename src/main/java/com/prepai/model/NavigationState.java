package com.prepai.model;

public class NavigationState {

    private QuizSetup pendingQuizSetup;
    private Integer targetAttemptId;
    private Integer lastAttemptId;
    private Integer startPosition;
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

    public Integer getLastAttemptId() {
        return lastAttemptId;
    }

    public void setLastAttemptId(Integer lastAttemptId) {
        this.lastAttemptId = lastAttemptId;
    }

    public Integer getStartPosition() {
        return startPosition;
    }

    public void setStartPosition(Integer startPosition) {
        this.startPosition = startPosition;
    }

    public String getTargetSection() {
        return targetSection;
    }

    public void setTargetSection(String targetSection) {
        this.targetSection = targetSection;
    }

    public void clear() {
        reset();
    }

    public void reset() {
        this.pendingQuizSetup = null;
        this.targetAttemptId = null;
        this.lastAttemptId = null;
        this.startPosition = null;
        this.targetSection = null;
    }
}
