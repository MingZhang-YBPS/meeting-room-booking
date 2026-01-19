package com.meetingroom.service;

import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.repository.MeetingRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of MeetingRoomService interface.
 * 
 * Provides business logic for meeting room operations with read-only
 * transactional support. This service acts as an intermediary between
 * the controller layer and the data access layer.
 * 
 * Validates Requirements: 1.1, 2.4
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MeetingRoomServiceImpl implements MeetingRoomService {
    
    private final MeetingRoomRepository repository;
    
    /**
     * Retrieves all meeting rooms from the database.
     * 
     * This method delegates to the repository's findAll() method to fetch
     * all meeting room records. The @Transactional(readOnly = true) annotation
     * ensures optimal performance for read operations.
     * 
     * Validates Requirement 1.1: System retrieves all meeting rooms from database
     * Validates Requirement 2.4: System returns all stored attributes accurately
     * 
     * @return List of all meeting rooms with their complete attributes
     */
    @Override
    public List<MeetingRoom> getAllRooms() {
        return repository.findAll();
    }
    
    /**
     * Retrieves a specific meeting room by its room number.
     * 
     * This method uses the repository's custom query method to find a room
     * by its unique room number identifier.
     * 
     * Validates Requirement 2.4: System returns all stored attributes accurately
     * 
     * @param roomNumber The unique room number identifier (e.g., "201", "202")
     * @return Optional containing the meeting room if found, empty otherwise
     */
    @Override
    public Optional<MeetingRoom> getRoomByNumber(String roomNumber) {
        return repository.findByRoomNumber(roomNumber);
    }
}
