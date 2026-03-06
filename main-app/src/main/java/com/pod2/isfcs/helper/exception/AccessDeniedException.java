package com.pod2.isfcs.helper.exception;

public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException() {
        super("You do not have the required permissions to perform this action.");
    }

    public AccessDeniedException(String message) {
        super(message);
    }
}
