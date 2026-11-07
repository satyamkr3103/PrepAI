package com.prepai.exception;

public class DatabaseException extends PrepAIException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}

