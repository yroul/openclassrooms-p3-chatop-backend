package com.openclassrooms.chatop.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.model.Response.ErrorResponse;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotValidException_shouldReturnBadRequest() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);

        ResponseEntity<ErrorResponse> response = handler.handleNotValidException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().getErrorCode());
        assertEquals("Invalid request", response.getBody().getMessage());
    }

    @Test
    void handleLoginException_shouldReturnUnauthorized() {
        LoginFailedException exception = new LoginFailedException();

        ResponseEntity<ErrorResponse> response = handler.handleLoginException(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("AUTHENTICATION_ERROR", response.getBody().getErrorCode());
        assertEquals("Authentication failed", response.getBody().getMessage());
    }

    @Test
    void handleGenericException_shouldReturnBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleGenericException();

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("UNKNOWN_ERROR", response.getBody().getErrorCode());
        assertEquals("Unknown error", response.getBody().getMessage());
    }
}
