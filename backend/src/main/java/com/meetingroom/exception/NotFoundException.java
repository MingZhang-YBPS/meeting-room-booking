package com.meetingroom.exception;

/**
 * Exception thrown when a requested resource is not found.
 * Results in HTTP 404 Not Found response.
 * 
 * Used when:
 * - Room ID does not exist
 * - Reservation ID does not exist
 * 
 * Requirements: 6.5, 7.5, 9.4
 */
public class NotFoundException extends RuntimeException {
    
    /**
     * Constructs a new not found exception with the specified detail message.
     * 
     * @param message the detail message explaining what was not found
     */
    public NotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new not found exception with the specified detail message and cause.
     * 
     * @param message the detail message explaining what was not found
     * @param cause the cause of the error
     */
    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
