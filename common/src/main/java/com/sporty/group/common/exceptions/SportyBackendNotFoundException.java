package com.sporty.group.common.exceptions;

public class SportyBackendNotFoundException extends RuntimeException {

    public SportyBackendNotFoundException() {
    }

    public SportyBackendNotFoundException(String message) {
        super(message);
    }

    public SportyBackendNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public SportyBackendNotFoundException(Throwable cause) {
        super(cause);
    }

    public SportyBackendNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
