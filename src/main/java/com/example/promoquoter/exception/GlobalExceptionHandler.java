package com.example.promoquoter.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "NOT_FOUND",
                ex.getMessage(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateResource(DuplicateResourceException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
        problemDetail.setTitle("DUPLICATE_RESOURCE_CONFLICT");
        problemDetail.setType(URI.create("/errors/duplicate-resource"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }
    // Handles both inventory shortage and optimistic locking race conditions with 409 CONFLICT
    @ExceptionHandler({InsufficientStockException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ErrorResponse> handleStockConflict(Exception ex) {
        String msg = (ex instanceof OptimisticLockingFailureException)
                ? "Concurrent update conflict. Please retry your reservation."
                : ex.getMessage();

        ErrorResponse error = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "STOCK_RESERVATION_CONFLICT",
                msg,
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(MethodArgumentNotValidException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more request parameters failed validation."
        );
        problemDetail.setTitle("INVALID_INPUT");
        problemDetail.setType(URI.create("https://api.promoquoter.com/errors/invalid-input"));
        problemDetail.setProperty("timestamp", Instant.now());

        // Map field errors into structured invalidParams array
        List<Map<String, String>> invalidParams = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "reason", error.getDefaultMessage()
                ))
                .toList();

        problemDetail.setProperty("invalidParams", invalidParams);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }
}
