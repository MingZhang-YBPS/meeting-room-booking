package com.meetingroom.repository;

import com.meetingroom.entity.MeetingRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for MeetingRoom entity.
 * 
 * Provides database access operations for meeting room data including
 * standard CRUD operations and custom query methods for room number lookups.
 * 
 * Validates Requirements: 2.1, 2.5
 */
@Repository
public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {
    
    /**
     * Finds a meeting room by its room number.
     * 
     * @param roomNumber the unique room identifier to search for
     * @return an Optional containing the meeting room if found, empty otherwise
     */
    Optional<MeetingRoom> findByRoomNumber(String roomNumber);
    
    /**
     * Checks if a meeting room exists with the given room number.
     * 
     * This method is useful for validating room number uniqueness before
     * creating new meeting room records.
     * 
     * Validates Requirement 2.5: Room numbers are unique identifiers
     * 
     * @param roomNumber the room identifier to check
     * @return true if a meeting room with this room number exists, false otherwise
     */
    boolean existsByRoomNumber(String roomNumber);
    
    /**
     * Finds meeting rooms that match combined capacity and equipment requirements.
     * 
     * This method supports filtering rooms based on all three criteria together:
     * - Minimum capacity requirement
     * - Audio equipment availability (if required)
     * - Video equipment availability (if required)
     * 
     * The query uses conditional logic to handle equipment requirements:
     * - If requiresAudio is false, audio equipment is not checked
     * - If requiresAudio is true, only rooms with audio equipment are returned
     * - Same logic applies for video equipment
     * 
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     * 
     * @param requiredCapacity the minimum capacity needed (must be >= 1)
     * @param requiresAudio whether audio equipment is required
     * @param requiresVideo whether video equipment is required
     * @return list of meeting rooms matching all specified criteria
     */
    @Query("SELECT m FROM MeetingRoom m WHERE " +
           "m.capacity >= :requiredCapacity AND " +
           "(:requiresAudio = false OR m.hasAudio = true) AND " +
           "(:requiresVideo = false OR m.hasVideo = true)")
    List<MeetingRoom> findByCapacityAndEquipment(
        @Param("requiredCapacity") Integer requiredCapacity,
        @Param("requiresAudio") Boolean requiresAudio,
        @Param("requiresVideo") Boolean requiresVideo
    );
}
