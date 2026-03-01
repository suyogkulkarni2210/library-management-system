package com.example.library.exception;

/**
 * Custom exception to indicate an attempt to create a resource with a unique field
 * that already exists (e.g., a duplicate username, email, or ISBN).
 * This maps to an HTTP 409 Conflict status.
 */
public class DuplicateEntryException extends RuntimeException {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
