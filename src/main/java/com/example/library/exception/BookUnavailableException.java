package com.example.library.exception;

/**
 * Custom exception specific to the library domain, indicating that a book
 * cannot be borrowed, reserved, or otherwise actioned due to its current status
 * (e.g., no available copies, already on loan, etc.).
 * This maps to an HTTP 409 Conflict status.
 */
public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(String message) {
        super(message);
    }
}
