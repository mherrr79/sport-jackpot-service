package com.sporty.group.common.exceptions;

public class SportyBackendProcessingException extends RuntimeException {

    public SportyBackendProcessingException() {
    }

    public SportyBackendProcessingException(String message) {
        super(message);
    }

    public SportyBackendProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    public SportyBackendProcessingException(Throwable cause) {
        super(cause);
    }

    public SportyBackendProcessingException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
