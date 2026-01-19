package com.meetingroom.service;

import com.meetingroom.dto.MeetingRoomDTO;
import com.meetingroom.dto.ReservationRequest;
import com.meetingroom.dto.ReservationResponse;
import com.meetingroom.dto.RoomFilterRequest;
import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.entity.Reservation;
import com.meetingroom.exception.NotFoundException;
import com.meetingroom.repository.MeetingRoomRepository;
import com.meetingroom.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ReservationService for meeting room filtering and reservation operations.
 * 
 * This service implements business logic for:
 * - Combined filtering of meeting rooms by capacity and equipment
 * - Creating reservations with comprehensive validation
 * 
 * Validates Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 2.4
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {
    
    private final MeetingRoomRepository meetingRoomRepository;
    private final ReservationRepository reservationRepository;
    
    /**
     * Filters meeting rooms based on combined capacity and equipment requirements.
     * 
     * All filter criteria must be provided together (enforced by @NotNull annotations on DTO).
     * This method validates capacity is positive and then queries for rooms matching
     * all specified criteria.
     * 
     * @param filterRequest the filter criteria containing capacity and equipment requirements
     * @return list of meeting rooms matching all filter criteria
     * @throws IllegalArgumentException if capacity is <= 0
     * 
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     * Validates Requirement 1.2: All filter fields must be provided (enforced by @NotNull)
     * Validates Requirement 1.3: Reject zero or negative capacity
     */
    @Override
    public List<MeetingRoomDTO> filterRooms(RoomFilterRequest filterRequest) {
        // Validate capacity is positive
        if (filterRequest.getRequiredCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        
        // Query filtered rooms with combined criteria
        // Note: All fields are required by @NotNull annotations on RoomFilterRequest
        List<MeetingRoom> rooms = meetingRoomRepository.findByCapacityAndEquipment(
            filterRequest.getRequiredCapacity(),
            filterRequest.getRequiresAudio(),
            filterRequest.getRequiresVideo()
        );
        
        // Convert to DTOs
        return rooms.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Creates a new meeting room reservation with comprehensive validation.
     * 
     * Validates:
     * - End time must be after start time
     * - Start time must be in the future
     * - Room must exist
     * 
     * @param request the reservation details including room ID, user ID, and time period
     * @return the created reservation with complete details including room name
     * @throws IllegalArgumentException if time validation fails
     * @throws NotFoundException if room does not exist
     * 
     * Validates Requirement 2.1: Create reservation with validation
     * Validates Requirement 2.2: End time must be after start time
     * Validates Requirement 2.3: Start time must be in the future
     * Validates Requirement 2.4: Verify room exists
     */
    @Override
    public ReservationResponse createReservation(ReservationRequest request) {
        // Validate time period: end time must be after start time
        if (request.getEndTime().isBefore(request.getStartTime()) || 
            request.getEndTime().equals(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        
        // Validate start time is in the future
        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time must be in the future");
        }
        
        // Verify room exists
        MeetingRoom room = meetingRoomRepository.findById(request.getRoomId())
            .orElseThrow(() -> new NotFoundException("Room not found with ID: " + request.getRoomId()));
        
        // Create reservation entity
        Reservation reservation = new Reservation();
        reservation.setMeetingRoom(room);
        reservation.setUserId(request.getUserId());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setCreatedAt(LocalDateTime.now());
        
        // Save reservation
        Reservation saved = reservationRepository.save(reservation);
        
        // Convert to response with room name
        return convertToResponse(saved);
    }
    
    /**
     * Converts a MeetingRoom entity to a MeetingRoomDTO.
     * 
     * @param room the meeting room entity
     * @return the meeting room DTO
     */
    private MeetingRoomDTO convertToDTO(MeetingRoom room) {
        return MeetingRoomDTO.fromEntity(room);
    }
    
    /**
     * Converts a Reservation entity to a ReservationResponse DTO.
     * 
     * @param reservation the reservation entity
     * @return the reservation response DTO with complete details
     */
    private ReservationResponse convertToResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getMeetingRoom().getId(),
            reservation.getMeetingRoom().getRoomNumber(),
            reservation.getUserId(),
            reservation.getStartTime(),
            reservation.getEndTime(),
            reservation.getCreatedAt()
        );
    }
}
