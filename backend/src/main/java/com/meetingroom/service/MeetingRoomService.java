package com.meetingroom.service;

import com.meetingroom.entity.MeetingRoom;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing meeting room operations.
 * Provides business logic layer for meeting room data access.
 */
public interface MeetingRoomService {
    
    /**
     * Retrieves all meeting rooms from the database.
     * 
     * @return List of all meeting rooms
     */
    List<MeetingRoom> getAllRooms();
    
    /**
     * Retrieves a specific meeting room by its room number.
     * 
     * @param roomNumber The unique room number identifier (e.g., "201", "202")
     * @return Optional containing the meeting room if found, empty otherwise
     */
    Optional<MeetingRoom> getRoomByNumber(String roomNumber);
}
