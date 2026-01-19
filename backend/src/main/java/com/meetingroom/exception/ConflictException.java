package com.meetingroom.exception;

/**
 * Exception thrown when a time conflict occurs with existing reservations.
 * Results in HTTP 409 Conflict response.
 * 
 * Used when:
 * - A reservation overlaps with an existing reservation for the same room
 * - Time conflict detected during reservation creation
 * 
 * Requirements: 6.5, 7.5, 9.4
 */
public class ConflictException extends RuntimeException {
    
    /**
     * Constructs a new conflict exception with the specified detail message.
     * 
     * @param message the detail message explaining the conflict
     */
    public ConflictException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new conflict exception with the specified detail message and cause.
     * 
     * @param message the detail message explaining the conflict
     * @param cause the cause of the conflict
     */
    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
