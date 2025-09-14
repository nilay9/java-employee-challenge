package com.reliaquest.api.exception.customeExceptionHandler;

import com.reliaquest.api.exception.EmployeeServiceUnavailableException;
import com.reliaquest.api.model.ApiError;
import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Global exception handler for the application.
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Handle validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError<List<String>>> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        log.warn("Validation failed with {} errors: {}", errors.size(), errors);

        ApiError<List<String>> apiError = new ApiError<>(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ApiError<Void>> handleNotFound(EmployeeNotFoundException ex) {
        log.warn("Employee not found: {}", ex.getMessage());
        ApiError<Void> apiError = new ApiError<>(HttpStatus.NOT_FOUND.value(), ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
    }

    @ExceptionHandler(EmployeeDeletionException.class)
    public ResponseEntity<ApiError<Void>> handleDeletion(EmployeeDeletionException ex) {
        log.error("Failed to delete employee: {}", ex.getMessage(), ex);
        ApiError<Void> apiError = new ApiError<>(HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
    }

    @ExceptionHandler(EmployeeServiceUnavailableException.class)
    public ResponseEntity<ApiError<String>> handleServiceUnavailable(EmployeeServiceUnavailableException ex) {
        log.error("Employee service unavailable: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(
                new ApiError<>(HttpStatus.SERVICE_UNAVAILABLE.value(), ex.getMessage(), null),
                HttpStatus.SERVICE_UNAVAILABLE
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError<Void>> handleGeneric(Exception ex) {
        log.error("Unexpected error occurred", ex);
        ApiError<Void> apiError = new ApiError<>(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Unexpected error occurred",
                null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
    }
}
