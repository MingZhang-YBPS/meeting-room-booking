package com.meetingroom.repository;

import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Reservation entity data access operations.
 * 
 * Provides CRUD operations and custom query methods for managing reservations.
 * This interface extends JpaRepository to leverage Spring Data JPA's automatic
 * implementation generation.
 * 
 * Validates Requirements: 5.1, 10.5
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    /**
     * Find reservations for a specific room that overlap with a given time period.
     * 
     * This method implements the time conflict detection logic by finding all reservations
     * where the reservation's time period overlaps with the requested time period.
     * Two time periods overlap when: startTime < requestedEnd AND endTime > requestedStart
     * 
     * The method parameters are intentionally named to match the overlap detection logic:
     * - endTime parameter is compared with existing startTime (startTime < endTime)
     * - startTime parameter is compared with existing endTime (endTime > startTime)
     * 
     * @param meetingRoom the meeting room to check for reservations
     * @param endTime the end time of the requested period (compared with existing startTime)
     * @param startTime the start time of the requested period (compared with existing endTime)
     * @return list of reservations that overlap with the requested time period
     * 
     * Validates Requirement 5.1: Query reservations by room and time range
     * Validates Requirement 10.5: Room-specific conflict detection
     */
    List<Reservation> findByMeetingRoomAndStartTimeLessThanAndEndTimeGreaterThan(
        MeetingRoom meetingRoom, 
        LocalDateTime endTime, 
        LocalDateTime startTime
    );
    
    /**
     * Find all reservations created by a specific user.
     * 
     * This method is used to retrieve a user's reservation history and to verify
     * ownership during cancellation operations.
     * 
     * @param userId the identifier of the user
     * @return list of all reservations created by the specified user
     * 
     * Validates Requirement 5.1: Query reservations by user
     */
    List<Reservation> findByUserId(String userId);
}
