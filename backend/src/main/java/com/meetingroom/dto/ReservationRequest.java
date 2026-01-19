package com.meetingroom.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for reservation creation requests.
 * 
 * This DTO encapsulates all required information for creating a new meeting room reservation.
 * All fields are validated to ensure data integrity before processing.
 * 
 * Validates Requirements: 2.1, 2.2, 2.3, 5.1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {
    
    /**
     * The ID of the meeting room to reserve.
     * Must reference an existing room in the system.
     * 
     * Validates Requirement 2.1: Valid room ID required for reservation
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    /**
     * The identifier of the user making the reservation.
     * Cannot be null or blank.
     * 
     * Validates Requirement 2.1: User identifier required for reservation
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "User ID is required")
    @NotBlank(message = "User ID cannot be blank")
    private String userId;
    
    /**
     * The start time of the reservation.
     * Must be in the future to prevent booking past time slots.
     * 
     * Validates Requirement 2.1: Start time required for reservation
     * Validates Requirement 2.3: Start time must be in the future
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;
    
    /**
     * The end time of the reservation.
     * Must be after the start time (validated in service layer).
     * 
     * Validates Requirement 2.1: End time required for reservation
     * Validates Requirement 2.2: End time must be after start time (service validation)
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "End time is required")
    private LocalDateTime endTime;
}
