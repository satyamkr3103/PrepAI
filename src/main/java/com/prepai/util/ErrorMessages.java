package com.prepai.util;

import com.prepai.exception.DatabaseException;
import com.prepai.exception.PrepAIException;

public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static String forThrowable(Throwable t) {
        if (t == null) {
            return Messages.GENERIC_ERROR;
        }

        Throwable current = t;
        while (current != null) {
            if (current instanceof DatabaseException) {
                return Messages.DATA_LOAD_ERROR;
            }
            current = current.getCause();
        }

        current = t;
        while (current != null) {
            if (current instanceof PrepAIException && current.getMessage() != null && !current.getMessage().isBlank()) {
                return current.getMessage();
            }
            current = current.getCause();
        }

        return Messages.GENERIC_ERROR;
    }
}

