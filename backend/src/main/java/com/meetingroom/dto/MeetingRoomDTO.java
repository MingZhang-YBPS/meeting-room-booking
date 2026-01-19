package com.meetingroom.dto;

import com.meetingroom.entity.MeetingRoom;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for meeting room information.
 * 
 * This DTO decouples the internal entity structure from the external API contract,
 * providing a clean interface for API responses without exposing database implementation details.
 * 
 * Validates Requirements: 4.2, 4.4
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingRoomDTO {
    
    /**
     * Unique room identifier.
     * 
     * Validates Requirement 4.4: Include room ID in API response
     */
    private Long id;
    
    /**
     * Room number identifier (e.g., "201", "202").
     * 
     * Validates Requirement 4.4: Include room number in API response
     */
    private String roomNumber;
    
    /**
     * Room name (alias for roomNumber for frontend compatibility).
     * 
     * Validates Requirement 4.4: Include room name in API response
     */
    private String name;
    
    /**
     * Indicates whether the room has audio equipment.
     * 
     * Validates Requirement 4.4: Include audio equipment status in API response
     */
    private Boolean hasAudio;
    
    /**
     * Indicates whether the room has video equipment.
     * 
     * Validates Requirement 4.4: Include video equipment status in API response
     */
    private Boolean hasVideo;
    
    /**
     * Maximum number of people that can be accommodated in the room.
     * 
     * Validates Requirement 4.4: Include capacity in API response
     */
    private Integer capacity;
    
    /**
     * Static factory method to create a DTO from a MeetingRoom entity.
     * 
     * This method provides a clean conversion from the persistence layer entity
     * to the presentation layer DTO, ensuring proper separation of concerns.
     * 
     * @param entity the MeetingRoom entity to convert
     * @return a new MeetingRoomDTO with data from the entity
     * @throws IllegalArgumentException if entity is null
     */
    public static MeetingRoomDTO fromEntity(MeetingRoom entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        return new MeetingRoomDTO(
            entity.getId(),
            entity.getRoomNumber(),
            entity.getRoomNumber(), // name is same as roomNumber
            entity.getHasAudio(),
            entity.getHasVideo(),
            entity.getCapacity()
        );
    }
}
