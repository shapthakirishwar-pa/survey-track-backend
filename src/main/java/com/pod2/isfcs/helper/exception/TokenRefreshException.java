package com.pod2.isfcs.helper.exception;

public class TokenRefreshException extends RuntimeException {
    public TokenRefreshException() {
        super("Refresh token has expired. Please log in again.");
    }
}
