package com.example.deeperjavatask.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> handleValidationErrors(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException manve) {
            Map<String, String> errors = new HashMap<>();
            manve.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of("error", "Validation Error", "details", errors));
        }

        return ResponseEntity.badRequest().body(Map.of("error", "Validation Error", "message", ex.getMessage()));
    }
}
