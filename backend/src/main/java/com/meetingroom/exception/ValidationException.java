package com.meetingroom.exception;

/**
 * Exception thrown when validation errors occur.
 * Results in HTTP 400 Bad Request response.
 * 
 * Used for business validation errors such as:
 * - Start time not before end time
 * - Start time in the past
 * - Invalid participant count
 * - Room capacity insufficient
 * 
 * Requirements: 6.5, 7.5, 9.4
 */
public class ValidationException extends RuntimeException {
    
    /**
     * Constructs a new validation exception with the specified detail message.
     * 
     * @param message the detail message explaining the validation error
     */
    public ValidationException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new validation exception with the specified detail message and cause.
     * 
     * @param message the detail message explaining the validation error
     * @param cause the cause of the validation error
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
