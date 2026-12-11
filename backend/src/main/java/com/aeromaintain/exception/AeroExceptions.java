package com.aeromaintain.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class AeroExceptions {
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) { super(message); }
    }
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
    public static class BadRequestException extends RuntimeException {
        public BadRequestException(String message) { super(message); }
    }
    public static class ForbiddenOperationException extends RuntimeException {
        public ForbiddenOperationException(String message) { super(message); }
    }

    @RestControllerAdvice
    public static class GlobalExceptionHandler {
        private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("success", false);
            body.put("status", status.value());
            body.put("message", message);
            body.put("timestamp", Instant.now().toString());
            return ResponseEntity.status(status).body(body);
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
            return build(HttpStatus.NOT_FOUND, ex.getMessage());
        }

        @ExceptionHandler({ConflictException.class, DataIntegrityViolationException.class})
        public ResponseEntity<Map<String, Object>> handleConflict(RuntimeException ex) {
            return build(HttpStatus.CONFLICT, ex.getMessage());
        }

        @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class, ConstraintViolationException.class})
        public ResponseEntity<Map<String, Object>> handleBadRequest(Exception ex) {
            return build(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
            String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage()).findFirst().orElse("Validation error");
            return build(HttpStatus.BAD_REQUEST, msg);
        }

        @ExceptionHandler({ForbiddenOperationException.class, AccessDeniedException.class})
        public ResponseEntity<Map<String, Object>> handleForbidden(Exception ex) {
            return build(HttpStatus.FORBIDDEN, ex.getMessage());
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
            return build(HttpStatus.INTERNAL_SERVER_ERROR, "Server error: " + ex.getMessage());
        }
    }
}
