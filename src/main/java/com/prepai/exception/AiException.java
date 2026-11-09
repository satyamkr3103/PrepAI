package com.prepai.exception;

import com.prepai.util.Messages;

import java.util.Objects;

public class AiException extends PrepAIException {

    public enum Reason {
        NOT_CONFIGURED(Messages.AI_ERROR_NOT_CONFIGURED),
        INVALID_KEY(Messages.AI_ERROR_INVALID_KEY),
        MODEL_UNAVAILABLE(Messages.AI_ERROR_MODEL_UNAVAILABLE),
        RATE_LIMITED(Messages.AI_ERROR_RATE_LIMITED),
        SERVER_ERROR(Messages.AI_ERROR_SERVER_ERROR),
        NETWORK(Messages.AI_ERROR_NETWORK),
        TIMEOUT(Messages.AI_ERROR_TIMEOUT),
        OFF_TOPIC(Messages.AI_ERROR_OFF_TOPIC),
        BAD_RESPONSE(Messages.AI_ERROR_BAD_RESPONSE);

        private final String defaultUserMessage;

        Reason(String defaultUserMessage) {
            this.defaultUserMessage = defaultUserMessage;
        }

        public String getDefaultUserMessage() {
            return defaultUserMessage;
        }
    }

    private final Reason reason;
    private final String customDetail;

    public AiException(Reason reason) {
        this(reason, (reason != null) ? reason.getDefaultUserMessage() : null, null);
    }

    public AiException(Reason reason, String message) {
        this(reason, message, null);
    }

    public AiException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = Objects.requireNonNull(reason, "Reason cannot be null");
        this.customDetail = message;
    }

    public Reason getReason() {
        return reason;
    }

    public String getUserMessage() {
        if (reason == Reason.OFF_TOPIC && customDetail != null && !customDetail.isBlank()) {
            return customDetail;
        }
        return reason.getDefaultUserMessage();
    }
}

