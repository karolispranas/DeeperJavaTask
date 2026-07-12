package com.example.deeperjavatask.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, InvalidGeometryException.class})
    public ResponseEntity<Map<String, Object>> handleValidationErrors(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException manve) {
            Map<String, String> errors = new HashMap<>();
            manve.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            log.warn("Request failed field validation: {}", errors);
            return ResponseEntity.badRequest().body(Map.of("error", "Validation Error", "details", errors));
        }

        log.warn("Request rejected: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of("error", "Validation Error", "message", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpectedError(Exception ex) {
        log.error("Unexpected error handling request", ex);
        return ResponseEntity.internalServerError()
                .body(Map.of("error", "Internal Server Error", "message", "An unexpected error occurred"));
    }
}
