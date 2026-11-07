package com.prepai.exception;

public class PrepAIException extends Exception {

    public PrepAIException(String message) {
        super(message);
    }

    public PrepAIException(String message, Throwable cause) {
        super(message, cause);
    }
}

