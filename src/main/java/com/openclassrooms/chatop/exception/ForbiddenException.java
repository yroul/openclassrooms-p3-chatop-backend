package com.openclassrooms.chatop.exception;

/**
 * Exception thrown when an authenticated user attempts to modify a resource they do not own.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
