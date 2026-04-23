package com.react.app.exception;

/**
 * Thrown when a requested entity does not exist.
 * The global exception handler maps this to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
