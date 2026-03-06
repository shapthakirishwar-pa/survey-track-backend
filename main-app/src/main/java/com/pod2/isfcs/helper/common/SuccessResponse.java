package com.pod2.isfcs.helper.common;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Getter
@SuperBuilder
public class SuccessResponse<T> extends ApiResponse {
    private final T data;

    public static <T> ResponseEntity<SuccessResponse<T>> response(HttpStatus code, String message, T data) {
        return ResponseEntity.ok(
                SuccessResponse.<T>builder()
                        .code(code.value())
                        .status("SUCCESS")
                        .message(message)
                        .data(data)
                        .build()
        );
    }
}
