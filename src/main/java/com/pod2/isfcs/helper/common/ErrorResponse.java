package com.pod2.isfcs.helper.common;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Getter
@SuperBuilder
public class ErrorResponse extends ApiResponse {
    private final Object errors;

    public static ResponseEntity<ErrorResponse> of(HttpStatus status, String message, Object errors) {
        return ResponseEntity.status(status).body(
                ErrorResponse.builder()
                        .code(status.value())
                        .status("ERROR")
                        .message(message)
                        .errors(errors)
                        .build()
        );
    }
}
