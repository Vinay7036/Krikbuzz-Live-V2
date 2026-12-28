package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleResponseStatusException(
            ResponseStatusException exception) {

        String message = exception.getReason();

        return ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("error",
                        message == null ? "Request failed" : message));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(
            RuntimeException exception) {

        String message = exception.getMessage();
        HttpStatus status = HttpStatus.BAD_REQUEST;

        if ("You have already predicted for this over".equals(message)
                || "Predictions are locked because this over has started".equals(message)) {
            status = HttpStatus.CONFLICT;
        }

        if ("Match not found".equals(message)
                || "User not found".equals(message)) {
            status = HttpStatus.NOT_FOUND;
        }

        return ResponseEntity.status(status)
                .body(Map.of("error",
                        message == null ? "Request failed" : message));
    }
}