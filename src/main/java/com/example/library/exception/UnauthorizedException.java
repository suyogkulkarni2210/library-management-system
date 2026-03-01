package com.example.library.exception;

/**
 * Custom exception to indicate that a request requires user authentication,
 * but the user is not authenticated or the authentication is invalid.
 * This maps to an HTTP 401 Unauthorized status.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
