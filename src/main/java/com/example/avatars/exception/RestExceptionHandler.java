package com.example.avatars.exception;

import com.example.avatars.jsend.JSend;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<JSend<?>> handleApi(ApiException ex) {
        if ("fail".equals(ex.getJsendStatus())) {
            Map<String, Object> data = normalizeFailData(ex.getMessage(), ex.getData());
            return ResponseEntity.status(ex.getStatus()).body(JSend.fail(data));
        }
        return ResponseEntity.status(ex.getStatus()).body(JSend.error(ex.getMessage(), ex.getCode(), ex.getData()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<JSend<?>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.put(fe.getField(), fe.getDefaultMessage());
        }
        Map<String, Object> data = Map.of("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(JSend.fail(data));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<JSend<?>> handleConstraint(ConstraintViolationException ex) {
        Map<String, Object> data = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(JSend.fail(data));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<JSend<?>> handleBadJson(HttpMessageNotReadableException ex) {
        Map<String, Object> data = Map.of("message", "Malformed JSON request");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(JSend.fail(data));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<JSend<?>> handleAny(Exception ex) {
        // Avoid leaking details in production; keep it simple.
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(JSend.error("Internal server error", 500, null));
    }

    private Map<String, Object> normalizeFailData(String message, Object data) {
        if (data == null) {
            return Map.of("message", message);
        }
        if (data instanceof Map<?, ?> map) {
            Map<String, Object> merged = new HashMap<>();
            for (var e : map.entrySet()) {
                merged.put(String.valueOf(e.getKey()), e.getValue());
            }
            merged.putIfAbsent("message", message);
            return merged;
        }
        return Map.of("message", message, "details", data);
    }
}
