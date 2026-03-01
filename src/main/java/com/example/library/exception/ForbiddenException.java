package com.example.library.exception;

/**
 * Custom exception to indicate that the user is authenticated,
 * but does not have the necessary permissions (authorization)
 * to perform the requested action or access the resource.
 * This maps to an HTTP 403 Forbidden status.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
