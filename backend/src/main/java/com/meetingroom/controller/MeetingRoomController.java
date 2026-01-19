package com.meetingroom.controller;

import com.meetingroom.dto.MeetingRoomDTO;
import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.service.MeetingRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for meeting room operations.
 * 
 * This controller exposes RESTful API endpoints for accessing meeting room data.
 * It follows the three-tier architecture pattern by delegating business logic
 * to the service layer and transforming entities to DTOs for API responses.
 * 
 * Validates Requirements: 4.1, 4.3, 4.4
 */
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class MeetingRoomController {
    
    private final MeetingRoomService service;
    
    /**
     * Retrieves all meeting rooms.
     * 
     * This endpoint returns a list of all meeting rooms with their complete
     * information including room number, audio/video equipment status, and capacity.
     * The response is formatted as JSON with HTTP status 200 OK.
     * 
     * Validates Requirement 4.1: System provides GET endpoint that returns all meeting rooms
     * Validates Requirement 4.3: System returns HTTP status 200 on successful call
     * Validates Requirement 4.4: System includes room number, audio/video status, and capacity
     * 
     * @return ResponseEntity containing list of MeetingRoomDTO objects with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<List<MeetingRoomDTO>> getAllRooms() {
        List<MeetingRoom> rooms = service.getAllRooms();
        List<MeetingRoomDTO> dtos = rooms.stream()
                .map(MeetingRoomDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}
