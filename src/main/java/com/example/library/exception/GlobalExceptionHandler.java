package com.example.library.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.dao.DataIntegrityViolationException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Global exception handler for the Library Management System API.
 * This class uses @ControllerAdvice to provide centralized exception handling
 * across all @RequestMapping methods. It ensures consistent and informative
 * error responses for API consumers.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // --- Custom Business Exceptions ---


    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
        LOGGER.warn("Resource not found: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles custom DuplicateEntryException.
     * This exception is thrown when an attempt is made to create a resource
     * with a unique field that already exists (e.g., a genre name, a book ISBN).
     * Maps to HTTP 409 Conflict.
     *
     * @param ex      The DuplicateEntryException instance.
     * @param request The current web request.
     * @return A ResponseEntity with a structured error body and HTTP 409 status.
     */
    @ExceptionHandler(DuplicateEntryException.class)
    public ResponseEntity<Object> handleDuplicateEntryException(DuplicateEntryException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
        LOGGER.warn("Duplicate entry attempt: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    /**
     * Handles custom UnauthorizedException.
     * This exception signifies that the request requires user authentication.
     * Maps to HTTP 401 Unauthorized.
     *
     * @param ex      The UnauthorizedException instance.
     * @param request The current web request.
     * @return A ResponseEntity with a structured error body and HTTP 401 status.
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> handleUnauthorizedException(UnauthorizedException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request);
        LOGGER.warn("Unauthorized access attempt: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles custom ForbiddenException.
     * This exception signifies that the user is authenticated but does not have
     * the necessary permissions to access a resource or perform an action.
     * Maps to HTTP 403 Forbidden.
     *
     * @param ex      The ForbiddenException instance.
     * @param request The current web request.
     * @return A ResponseEntity with a structured error body and HTTP 403 status.
     */
    @ExceptionHandler(BadCredentialsException.class)
public ResponseEntity<?> handleBadCredentials(BadCredentialsException ex) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body("Invalid email or password");
}
     @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Object> handleForbiddenException(ForbiddenException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request);
        LOGGER.warn("Forbidden access attempt: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
    }

    /**
     * Handles custom BookUnavailableException.
     * This exception is specific to the library domain, indicating a book
     * cannot be borrowed/reserved due to its current status (e.g., already checked out).
     * Maps to HTTP 409 Conflict.
     *
     * @param ex      The BookUnavailableException instance.
     * @param request The current web request.
     * @return A ResponseEntity with a structured error body and HTTP 409 status.
     */
    @ExceptionHandler(BookUnavailableException.class)
    public ResponseEntity<Object> handleBookUnavailableException(BookUnavailableException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
        LOGGER.warn("Book unavailable: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    // --- Core Java Exceptions (often represent client errors or specific business states) ---

    /**
     * Handles IllegalArgumentException.
     * This exception signifies that an illegal or inappropriate argument was passed to a method.
     * In the context of a REST API, this often indicates a client-side error (e.g., invalid input,
     * non-unique data when uniqueness is required).
     * Maps to HTTP 400 Bad Request.
     *
     * @param ex      The IllegalArgumentException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 400 status.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
        LOGGER.error("Illegal argument: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles IllegalStateException.
     * This exception indicates that a method has been invoked at an illegal or inappropriate time,
     * meaning the application is not in an appropriate state for the requested operation.
     * For example, trying to perform an action on a resource that is in a conflicting state.
     * Maps to HTTP 409 Conflict.
     *
     * @param ex      The IllegalStateException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 409 status.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleIllegalStateException(IllegalStateException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
        LOGGER.error("Illegal state: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    /**
     * Handles NoSuchElementException.
     * This exception is often thrown by `Optional.get()` or `Stream.findFirst().get()`
     * if the element is not present. Can sometimes be mapped to 404 if it represents
     * a resource not found.
     * Maps to HTTP 404 Not Found.
     *
     * @param ex The NoSuchElementException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 404 status.
     */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Object> handleNoSuchElementException(NoSuchElementException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.NOT_FOUND, "Not Found", "The requested element could not be found.", request);
        LOGGER.warn("No such element: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles NullPointerException.
     * While ideally prevented by good coding, if it occurs, it indicates a server-side issue.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The NullPointerException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<Object> handleNullPointerException(NullPointerException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected server error occurred.", request);
        LOGGER.error("NullPointerException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles IndexOutOfBoundsException.
     * Indicates an array or list index is out of bounds, typically a server-side programming error.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The IndexOutOfBoundsException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(IndexOutOfBoundsException.class)
    public ResponseEntity<Object> handleIndexOutOfBoundsException(IndexOutOfBoundsException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected server error occurred.", request);
        LOGGER.error("IndexOutOfBoundsException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles ClassCastException.
     * Occurs when attempting to cast an object to an incompatible type, typically a server-side programming error.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The ClassCastException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(ClassCastException.class)
    public ResponseEntity<Object> handleClassCastException(ClassCastException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected server error occurred due to data type mismatch.", request);
        LOGGER.error("ClassCastException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles ArithmeticException.
     * Occurs for exceptional arithmetic conditions, most commonly division by zero. Server-side error.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The ArithmeticException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<Object> handleArithmeticException(ArithmeticException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected arithmetic error occurred.", request);
        LOGGER.error("ArithmeticException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles UnsupportedOperationException.
     * Indicates that the requested operation is not supported by the current implementation. Server-side error.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The UnsupportedOperationException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Object> handleUnsupportedOperationException(UnsupportedOperationException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "The requested operation is not supported.", request);
        LOGGER.error("UnsupportedOperationException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles NumberFormatException.
     * Occurs when attempting to convert a string to a numeric type but the string format is invalid.
     * This often indicates client-side input error.
     * Maps to HTTP 400 Bad Request.
     *
     * @param ex The NumberFormatException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 400 status.
     */
    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<Object> handleNumberFormatException(NumberFormatException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.BAD_REQUEST, "Bad Request", "Invalid number format in request.", request);
        LOGGER.error("NumberFormatException occurred: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // --- Spring MVC Specific Exceptions ---

    /**
     * Handles HttpMessageNotReadableException.
     * Occurs when the request body cannot be read or is malformed (e.g., invalid JSON).
     * Maps to HTTP 400 Bad Request.
     *
     * @param ex      The HttpMessageNotReadableException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 400 status.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.BAD_REQUEST, "Bad Request", "Malformed JSON request body.", request);
        LOGGER.error("Malformed JSON: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles MethodArgumentNotValidException (Spring Validation).
     * This exception is thrown when `@Valid` or `@Validated` annotated arguments fail validation.
     * It provides detailed information about validation errors.
     * Maps to HTTP 400 Bad Request.
     *
     * @param ex The MethodArgumentNotValidException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body with validation details and HTTP 400 status.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Error");
        body.put("message", "Validation failed for request parameters.");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        body.put("details", errors); // Add detailed field errors

        LOGGER.warn("Validation failed for request: {}", errors);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles MissingServletRequestParameterException.
     * Occurs when a required request parameter is missing from the request.
     * Maps to HTTP 400 Bad Request.
     *
     * @param ex The MissingServletRequestParameterException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 400 status.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Object> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
        LOGGER.error("Missing request parameter: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles MethodArgumentTypeMismatchException.
     * Occurs when a method argument (like a path variable or request parameter)
     * cannot be converted to the required type.
     * Maps to HTTP 400 Bad Request.
     *
     * @param ex The MethodArgumentTypeMismatchException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 400 status.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String message = String.format("Parameter '%s' has an invalid value '%s'. Expected type is '%s'.",
                ex.getName(), ex.getValue(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");
        Map<String, Object> body = createErrorBody(HttpStatus.BAD_REQUEST, "Bad Request", message, request);
        LOGGER.error("Method argument type mismatch: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles NoHandlerFoundException.
     * Occurs when no handler (controller method) is found for a given request URL.
     * Maps to HTTP 404 Not Found.
     *
     * @param ex The NoHandlerFoundException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 404 status.
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.NOT_FOUND, "Not Found", String.format("No handler found for %s %s", ex.getHttpMethod(), ex.getRequestURL()), request);
        LOGGER.warn("No handler found: {} {}", ex.getHttpMethod(), ex.getRequestURL());
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles HttpRequestMethodNotSupportedException.
     * Occurs when a request is made with an HTTP method not supported by the handler.
     * Maps to HTTP 405 Method Not Allowed.
     *
     * @param ex      The HttpRequestMethodNotSupportedException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 405 status.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed", ex.getMessage(), request);
        LOGGER.error("Method not allowed: {}", ex.getMessage());
        return new ResponseEntity<>(body, HttpStatus.METHOD_NOT_ALLOWED);
    }

    // --- I/O and Networking Exceptions ---

    /**
     * Handles IOException (General I/O failures).
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The IOException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(IOException.class)
    public ResponseEntity<Object> handleIOException(IOException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An I/O error occurred on the server.", request);
        LOGGER.error("IOException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles FileNotFoundException.
     * Maps to HTTP 500 Internal Server Error (as this is a server-side file access issue).
     *
     * @param ex The FileNotFoundException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<Object> handleFileNotFoundException(FileNotFoundException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "A required file was not found on the server.", request);
        LOGGER.error("FileNotFoundException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles SocketTimeoutException (Networking timeout issues).
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The SocketTimeoutException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(SocketTimeoutException.class)
    public ResponseEntity<Object> handleSocketTimeoutException(SocketTimeoutException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "A network operation timed out.", request);
        LOGGER.error("SocketTimeoutException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles ConnectException (Networking connection issues).
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The ConnectException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(ConnectException.class)
    public ResponseEntity<Object> handleConnectException(ConnectException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Failed to connect to an external service.", request);
        LOGGER.error("ConnectException occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // --- Data Access Exceptions ---

    /**
     * Handles DataIntegrityViolationException.
     * Occurs when a database constraint (e.g., unique constraint, foreign key constraint) is violated.
     * This often stems from a client sending conflicting data, or a race condition.
     * Maps to HTTP 409 Conflict.
     *
     * @param ex The DataIntegrityViolationException instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 409 status.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolationException(DataIntegrityViolationException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.CONFLICT, "Conflict", "Data integrity violation: The operation violates a unique constraint or foreign key constraint.", request);
        LOGGER.error("DataIntegrityViolationException: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    // --- Fallback Handler for Any Other Unexpected Exceptions ---

    /**
     * A general exception handler for any other unhandled exceptions.
     * This acts as a fallback to prevent raw stack traces from being exposed to the client,
     * which is a security best practice. It provides a generic error message.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex      The generic Exception instance.
     * @param request The current web request.
     * @return A ResponseEntity containing a structured error body and HTTP 500 status.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAllOtherExceptions(Exception ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected error occurred. Please try again later.", request);
        LOGGER.error("An unexpected error occurred: {}", ex.getMessage(), ex); // Log the full exception!
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // --- Helper Method to Create Consistent Error Body ---

    /**
     * Helper method to create a consistent error response map.
     *
     * @param status   The HTTP status to be used.
     * @param error    A short, client-facing error description.
     * @param message  A more detailed, client-facing message from the exception.
     * @param request  The web request to extract the path.
     * @return A Map representing the error response body.
     */
    private Map<String, Object> createErrorBody(HttpStatus status, String error, String message, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", request.getDescription(false).replace("uri=", ""));
        return body;
    }
}
