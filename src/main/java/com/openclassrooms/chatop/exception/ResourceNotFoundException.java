package com.openclassrooms.chatop.exception;

/**
 * Exception thrown when a requested resource (e.g., Rental or User) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
