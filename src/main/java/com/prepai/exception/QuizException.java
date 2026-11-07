package com.prepai.exception;

public class QuizException extends PrepAIException {

    public QuizException(String message) {
        super(message);
    }

    public QuizException(String message, Throwable cause) {
        super(message, cause);
    }
}

