package com.meetingroom.service;

import com.meetingroom.dto.MeetingRoomDTO;
import com.meetingroom.dto.ReservationRequest;
import com.meetingroom.dto.ReservationResponse;
import com.meetingroom.dto.RoomFilterRequest;

import java.util.List;

/**
 * Service interface for meeting room filtering and reservation operations.
 * 
 * This interface defines the business logic contract for:
 * - Filtering meeting rooms by combined capacity and equipment requirements
 * - Creating new reservations with validation
 * 
 * Validates Requirements: 1.1, 2.1
 */
public interface ReservationService {
    
    /**
     * Filters meeting rooms based on combined capacity and equipment requirements.
     * 
     * All filter criteria must be provided together - single-condition filtering
     * is not supported. The method returns only rooms that meet ALL specified criteria:
     * - Room capacity >= required capacity
     * - Room has audio equipment (if required)
     * - Room has video equipment (if required)
     * 
     * @param filterRequest the filter criteria containing capacity and equipment requirements
     * @return list of meeting rooms matching all filter criteria
     * @throws IllegalArgumentException if capacity is <= 0
     * 
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    List<MeetingRoomDTO> filterRooms(RoomFilterRequest filterRequest);
    
    /**
     * Creates a new meeting room reservation.
     * 
     * Validates business rules:
     * - End time must be after start time
     * - Start time must be in the future
     * - Room must exist
     * 
     * @param reservationRequest the reservation details including room ID, user ID, and time period
     * @return the created reservation with complete details including room name
     * @throws IllegalArgumentException if time validation fails
     * @throws com.meetingroom.exception.NotFoundException if room does not exist
     * 
     * Validates Requirement 2.1: Create reservation with validation
     */
    ReservationResponse createReservation(ReservationRequest reservationRequest);
}
