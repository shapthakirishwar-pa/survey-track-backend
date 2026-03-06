package com.pod2.isfcs.helper.exception;

public class DuplicateSubmissionException extends RuntimeException {
    public DuplicateSubmissionException() {
        super("You have already submitted a response to this survey");
    }
}
