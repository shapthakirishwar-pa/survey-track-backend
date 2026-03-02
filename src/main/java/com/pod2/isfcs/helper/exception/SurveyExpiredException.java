package com.pod2.isfcs.helper.exception;

public class SurveyExpiredException extends RuntimeException {
    public SurveyExpiredException() {
        super("This survey has expired and is no longer accepting responses");
    }
}
