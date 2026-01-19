package com.meetingroom.exception;

/**
 * Exception thrown when authorization checks fail.
 * Results in HTTP 403 Forbidden response.
 * 
 * Used when:
 * - User attempts to cancel another user's reservation
 * - User lacks permission to perform an operation
 * 
 * Requirements: 6.5, 7.5, 9.4
 */
public class AuthorizationException extends RuntimeException {
    
    /**
     * Constructs a new authorization exception with the specified detail message.
     * 
     * @param message the detail message explaining the authorization failure
     */
    public AuthorizationException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new authorization exception with the specified detail message and cause.
     * 
     * @param message the detail message explaining the authorization failure
     * @param cause the cause of the authorization failure
     */
    public AuthorizationException(String message, Throwable cause) {
        super(message, cause);
    }
}
