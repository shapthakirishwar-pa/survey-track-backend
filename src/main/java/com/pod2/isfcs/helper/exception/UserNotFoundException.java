package com.pod2.isfcs.helper.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super(String.format("User with ID %d could not be found in the system.", id));
    }
}
