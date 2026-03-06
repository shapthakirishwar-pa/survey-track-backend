package com.pod2.isfcs.helper.exception;

public class SurveyNotFoundException extends RuntimeException {
    public SurveyNotFoundException(Long id) {
        super(String.format("Survey with ID %d could not be found.", id));
    }
}
