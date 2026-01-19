package com.meetingroom.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard error response structure for API error responses.
 * Provides consistent error information to clients.
 * 
 * Requirements: 6.5, 7.5, 9.4
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    /**
     * Timestamp when the error occurred
     */
    private LocalDateTime timestamp;
    
    /**
     * HTTP status code
     */
    private Integer status;
    
    /**
     * HTTP error reason phrase (e.g., "Bad Request", "Not Found")
     */
    private String error;
    
    /**
     * User-friendly error message
     */
    private String message;
    
    /**
     * Request path where the error occurred
     */
    private String path;
    
    /**
     * Constructor with message only, sets timestamp to current time
     */
    public ErrorResponse(String message) {
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
