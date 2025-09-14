package com.reliaquest.api.exception.customeExceptionHandler;

import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceUnavailableException;
import com.reliaquest.api.model.ApiError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiExceptionHandlerTest {

    private ApiExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ApiExceptionHandler();
    }

    @Test
    void testHandleValidationErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(new FieldError("obj", "field", "must not be blank")));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiError<List<String>>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().getMessage());
        assertNotNull(response.getBody().getDetails());
        assertEquals(1, response.getBody().getDetails().size());
        assertTrue(response.getBody().getDetails().contains("must not be blank"));
    }

    @Test
    void testHandleNotFound() {
        EmployeeNotFoundException ex = new EmployeeNotFoundException("Employee not found");

        ResponseEntity<ApiError<Void>> response = handler.handleNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Employee not found", response.getBody().getMessage());
        assertNull(response.getBody().getDetails());
    }

    @Test
    void testHandleDeletion() {
        EmployeeDeletionException ex = new EmployeeDeletionException("Delete failed");

        ResponseEntity<ApiError<Void>> response = handler.handleDeletion(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Delete failed", response.getBody().getMessage());
        assertNull(response.getBody().getDetails());
    }

    @Test
    void testHandleServiceUnavailable() {
        EmployeeServiceUnavailableException ex =
                new EmployeeServiceUnavailableException("Service is down");

        ResponseEntity<ApiError<String>> response = handler.handleServiceUnavailable(ex);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("Service is down", response.getBody().getMessage());
        assertNull(response.getBody().getDetails());
    }

    @Test
    void testHandleGeneric() {
        Exception ex = new RuntimeException("Something went wrong");

        ResponseEntity<ApiError<Void>> response = handler.handleGeneric(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected error occurred", response.getBody().getMessage());
        assertNull(response.getBody().getDetails());
    }
}
