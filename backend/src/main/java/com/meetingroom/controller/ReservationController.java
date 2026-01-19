package com.meetingroom.controller;

import com.meetingroom.dto.MeetingRoomDTO;
import com.meetingroom.dto.ReservationRequest;
import com.meetingroom.dto.ReservationResponse;
import com.meetingroom.dto.RoomFilterRequest;
import com.meetingroom.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for meeting room filtering and reservation operations.
 * 
 * This controller provides endpoints for:
 * - Filtering meeting rooms by combined capacity and equipment requirements
 * - Creating new reservations
 * 
 * All endpoints validate input using Jakarta Validation annotations and
 * return consistent error responses through GlobalExceptionHandler.
 * 
 * Requirements: 1.1, 2.1
 */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    
    private final ReservationService reservationService;
    
    /**
     * Filters meeting rooms based on combined capacity and equipment requirements.
     * 
     * POST /api/reservations/filter
     * 
     * All filter criteria must be provided together - single-condition filtering
     * is not supported. Returns only rooms that meet ALL specified criteria.
     * 
     * @param filterRequest the filter criteria (validated)
     * @return list of meeting rooms matching all filter criteria
     * 
     * Requirements: 1.1, 3.1
     */
    @PostMapping("/filter")
    public ResponseEntity<List<MeetingRoomDTO>> filterRooms(
            @Valid @RequestBody RoomFilterRequest filterRequest) {
        List<MeetingRoomDTO> rooms = reservationService.filterRooms(filterRequest);
        return ResponseEntity.ok(rooms);
    }
    
    /**
     * Creates a new meeting room reservation.
     * 
     * POST /api/reservations
     * 
     * Validates business rules:
     * - End time must be after start time
     * - Start time must be in the future
     * - Room must exist
     * 
     * @param reservationRequest the reservation details (validated)
     * @return the created reservation with complete details
     * 
     * Requirements: 2.1, 4.1
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest reservationRequest) {
        ReservationResponse response = reservationService.createReservation(reservationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
