package com.meetingroom.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for meeting room filter requests.
 * 
 * This DTO encapsulates the combined filtering criteria for meeting rooms.
 * All fields are required - single-condition filtering is not supported.
 * Users must specify capacity, audio, and video requirements together.
 * 
 * Validates Requirements: 1.1, 1.2, 1.3, 5.1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomFilterRequest {
    
    /**
     * Required capacity for the meeting room.
     * Must be at least 1 person.
     * 
     * Validates Requirement 1.1: Filter by capacity
     * Validates Requirement 1.3: Reject zero or negative capacity
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "Required capacity must be specified")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer requiredCapacity;
    
    /**
     * Whether audio equipment is required.
     * Must be explicitly specified (true or false).
     * 
     * Validates Requirement 1.1: Filter by audio equipment
     * Validates Requirement 1.2: All conditions must be provided
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "Audio requirement must be specified")
    private Boolean requiresAudio;
    
    /**
     * Whether video equipment is required.
     * Must be explicitly specified (true or false).
     * 
     * Validates Requirement 1.1: Filter by video equipment
     * Validates Requirement 1.2: All conditions must be provided
     * Validates Requirement 5.1: Required field validation
     */
    @NotNull(message = "Video requirement must be specified")
    private Boolean requiresVideo;
}
