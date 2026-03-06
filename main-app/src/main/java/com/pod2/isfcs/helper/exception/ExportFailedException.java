package com.pod2.isfcs.helper.exception;

public class ExportFailedException extends RuntimeException {
    public ExportFailedException() {
        super("An error occurred while generating the survey report.");
    }
}
