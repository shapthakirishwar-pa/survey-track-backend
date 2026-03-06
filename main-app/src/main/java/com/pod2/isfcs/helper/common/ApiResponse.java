package com.pod2.isfcs.helper.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@SuperBuilder
public abstract class ApiResponse {
    private int code;
    private String status;
    private String message;

    @Builder.Default
    private LocalDateTime timeStamp = LocalDateTime.now();

    protected ApiResponse(HttpStatus code, String status, String message) {
        this.code = code.value();
        this.status = status;
        this.message = message;
    }

//    public abstract ResponseEntity<?> response();
}
