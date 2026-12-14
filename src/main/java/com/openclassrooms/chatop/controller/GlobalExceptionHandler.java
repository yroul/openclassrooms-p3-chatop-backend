package com.openclassrooms.chatop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.openclassrooms.chatop.exception.BearerTokenException;
import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.model.Response.ErrorResponse;

/**
 * With @RestControllerAdvice, Spring identifies this as a kind of wrapper for handling exception in all @RestController
 * GlobalExceptionHandler
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * If a RestController throws MethodArgumentNotValidException (Mostly Spring on itself when using @valid), Spring automatically use this method
     * 
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleNotValidException(MethodArgumentNotValidException  exception){
        ErrorResponse errorResponse = new ErrorResponse("VALIDATION_ERROR","Invalid request" );
        return new ResponseEntity<ErrorResponse>(errorResponse,HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(LoginFailedException.class)
    public ResponseEntity<ErrorResponse> handleLoginException(LoginFailedException exception) {
        ErrorResponse errorResponse = new ErrorResponse("AUTHENTICATION_ERROR","Authentication failed" );
        return new ResponseEntity<ErrorResponse>(errorResponse,HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(BearerTokenException.class)
    public ResponseEntity<ErrorResponse> handleBearerException(BearerTokenException exception) {
        ErrorResponse errorResponse = new ErrorResponse("AUTHENTICATION_ERROR","Authentication failed" );
        return new ResponseEntity<ErrorResponse>(errorResponse,HttpStatus.UNAUTHORIZED);
    }

    /**
     * Generic handler
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException() {
        ErrorResponse errorResponse = new ErrorResponse("UNKNOWN_ERROR","Unknown error" );
        return new ResponseEntity<ErrorResponse>(errorResponse,HttpStatus.BAD_REQUEST);
    }
}
