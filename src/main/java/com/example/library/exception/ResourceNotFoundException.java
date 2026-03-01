package com.example.library.exception;

/**
 * Custom exception to indicate that a requested resource (e.g., User, Book, Genre)
 * could not be found in the system.
 * This maps to an HTTP 404 Not Found status.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
