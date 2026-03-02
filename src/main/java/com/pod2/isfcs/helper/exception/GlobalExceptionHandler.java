package com.pod2.isfcs.helper.exception;

import com.pod2.isfcs.helper.common.ErrorResponse;
import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.security.sasl.AuthenticationException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ==================== Custom Business Exceptions ====================

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleUserNotFound(UserNotFoundException ex) {
        HttpStatus code = HttpStatus.NOT_FOUND;
        return ErrorResponse.of(
                code,
                "USER_NOT_FOUND_ERR",
                ex.getMessage()
        );
    }

    @ExceptionHandler(SurveyNotFoundException.class)
    public ResponseEntity<?> handleSurveyNotFound(SurveyNotFoundException ex) {
        HttpStatus code = HttpStatus.NOT_FOUND;
        return ErrorResponse.of(
                code,
                "RESOURCE_NOT_FOUND",
                ex.getMessage()
        );
    }

    @ExceptionHandler(SurveyExpiredException.class)
    public ResponseEntity<?> handleSurveyExpired(SurveyExpiredException ex) {
        HttpStatus code = HttpStatus.BAD_REQUEST;
        return ErrorResponse.of(
                code,
                "SURVEY_CLOSED",
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateSubmissionException.class)
    public ResponseEntity<?> handleDuplicateSubmission(DuplicateSubmissionException ex) {
        HttpStatus code = HttpStatus.BAD_REQUEST;
        return ErrorResponse.of(
                code,
                "ALREADY_SUBMITTED_ERR",
                ex.getMessage()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        HttpStatus code = HttpStatus.FORBIDDEN;
        return ErrorResponse.of(
                code,
                "INSUFFICIENT_PERMISSIONS",
                ex.getMessage()
        );
    }

    @ExceptionHandler(ExportFailedException.class)
    public ResponseEntity<?> handleExportFailed(ExportFailedException ex) {
        HttpStatus code = HttpStatus.INTERNAL_SERVER_ERROR;
        return ErrorResponse.of(
                code,
                "EXPORT_OPERATION_FAILED",
                ex.getMessage()
        );
    }

    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<?> handleTokenRefresh(TokenRefreshException ex) {
        HttpStatus code = HttpStatus.UNAUTHORIZED;
        return ErrorResponse.of(
                code,
                "TOKEN_REFRESH_FAILED",
                ex.getMessage()
        );
    }

    // ==================== Validation & Authentication Exceptions ====================

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<?> handleValidationException(ValidationException ex) {
        HttpStatus code = HttpStatus.BAD_REQUEST;
        return ErrorResponse.of(
                code,
                "VALIDATION_FAILED",
                ex.getMessage()
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<?> handleAuthenticationException(AuthenticationException ex) {
        HttpStatus code = HttpStatus.UNAUTHORIZED;
        return ErrorResponse.of(
                code,
                "AUTHENTICATION_FAILED",
                ex.getMessage()
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "status", "ERROR",
                        "message", "Invalid email or password"
                ));
    }

    // ==================== Validation & Constraint Exceptions ====================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage()));

        return ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                fieldErrors
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
        String message = ex.getMessage();

        if (message != null && message.contains("No enum constant")) {
            String invalidValue = message.substring(message.lastIndexOf(".") + 1);
            message = "Invalid selection: '" + invalidValue + "' is not a valid option.";
        }

        return ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                null,
                message
        );
    }

    // ==================== Generic Exception Handler ====================

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException ex) {
        return ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                null,
                ex.getMessage()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGlobalException(Exception ex) {
        return ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                null,
                "An unexpected error occurred: " + ex.getMessage()
        );
    }
}