package com.openclassrooms.chatop.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.model.Response.ErrorResponse;
import com.openclassrooms.chatop.model.Response.MessageResponse;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotValidException_shouldReturnBadRequestWithEmptyBody() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);

        ResponseEntity<Map<String, Object>> response = handler.handleNotValidException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void handleLoginException_shouldReturnUnauthorizedWithErrorMessage() {
        LoginFailedException exception = new LoginFailedException();

        ResponseEntity<MessageResponse> response = handler.handleLoginException(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("error", response.getBody().getMessage());
    }

    @Test
    void handleForbiddenException_shouldReturnForbidden() {
        ForbiddenException exception = new ForbiddenException("Forbidden");

        ResponseEntity<ErrorResponse> response = handler.handleForbiddenException(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("FORBIDDEN", response.getBody().getErrorCode());
    }

    @Test
    void handleResourceNotFoundException_shouldReturnNotFound() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Not found");

        ResponseEntity<ErrorResponse> response = handler.handleResourceNotFoundException(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("NOT_FOUND", response.getBody().getErrorCode());
    }

    @Test
    void handleGenericException_shouldReturnInternalServerError() {
        ResponseEntity<ErrorResponse> response = handler.handleGenericException(new Exception("Unexpected"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().getErrorCode());
        assertEquals("Internal server error", response.getBody().getMessage());
    }
}
