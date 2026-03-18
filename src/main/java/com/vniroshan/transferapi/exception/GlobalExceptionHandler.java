package com.vniroshan.transferapi.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestControllerAdvice              // handles exceptions globally across all controllers
public class GlobalExceptionHandler {

    // 404 — Transfer not found
    @ExceptionHandler(TransferNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            TransferNotFoundException ex, HttpServletRequest req) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.builder()
                .status(404).error("Not Found")
                .message(ex.getMessage())
                .path(req.getRequestURI())
                .build());
    }

    // 400 — Validation failure (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .toList();

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.builder()
                .status(400).error("Validation Failed")
                .message("Request validation failed")
                .path(req.getRequestURI())
                .validationErrors(errors)
                .build());
    }

    // 401 — Bad credentials (wrong password)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest req) {
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse.builder()
                .status(401).error("Unauthorized")
                .message("Invalid email or password")
                .path(req.getRequestURI())
                .build());
    }

    // 400 — Generic bad request (e.g. duplicate email)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntime(
            RuntimeException ex, HttpServletRequest req) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.builder()
                .status(400).error("Bad Request")
                .message(ex.getMessage())
                .path(req.getRequestURI())
                .build());
    }

    // 500 — Catch-all
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex, HttpServletRequest req) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.builder()
                .status(500).error("Internal Server Error")
                .message("An unexpected error occurred")
                .path(req.getRequestURI())
                .build());
    }
}
