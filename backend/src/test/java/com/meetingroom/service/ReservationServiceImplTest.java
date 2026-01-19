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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ReservationServiceImpl.
 * 
 * Tests the filtering and reservation creation logic with various scenarios
 * including valid inputs, edge cases, and error conditions.
 * 
 * Validates Requirements: 1.1, 1.3, 2.1, 2.2, 2.3, 2.4
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {
    
    @Mock
    private MeetingRoomRepository meetingRoomRepository;
    
    @Mock
    private ReservationRepository reservationRepository;
    
    @InjectMocks
    private ReservationServiceImpl reservationService;
    
    private MeetingRoom testRoom1;
    private MeetingRoom testRoom2;
    
    @BeforeEach
    void setUp() {
        testRoom1 = new MeetingRoom(1L, "101", true, true, 10);
        testRoom2 = new MeetingRoom(2L, "102", true, false, 20);
    }
    
    // ========== Filter Rooms Tests ==========
    
    /**
     * Test filtering with valid criteria returns matching rooms.
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void filterRooms_withValidCriteria_returnsMatchingRooms() {
        // Given
        RoomFilterRequest request = new RoomFilterRequest(10, true, false);
        List<MeetingRoom> mockRooms = Arrays.asList(testRoom1, testRoom2);
        when(meetingRoomRepository.findByCapacityAndEquipment(10, true, false))
            .thenReturn(mockRooms);
        
        // When
        List<MeetingRoomDTO> result = reservationService.filterRooms(request);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("101", result.get(0).getRoomNumber());
        assertEquals("102", result.get(1).getRoomNumber());
        verify(meetingRoomRepository).findByCapacityAndEquipment(10, true, false);
    }
    
    /**
     * Test filtering with no matches returns empty list.
     * Validates Requirement 1.1: Handle empty results
     */
    @Test
    void filterRooms_withNoMatches_returnsEmptyList() {
        // Given
        RoomFilterRequest request = new RoomFilterRequest(100, true, true);
        when(meetingRoomRepository.findByCapacityAndEquipment(100, true, true))
            .thenReturn(Collections.emptyList());
        
        // When
        List<MeetingRoomDTO> result = reservationService.filterRooms(request);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(meetingRoomRepository).findByCapacityAndEquipment(100, true, true);
    }
    
    /**
     * Test filtering with zero capacity throws exception.
     * Validates Requirement 1.3: Reject zero or negative capacity
     */
    @Test
    void filterRooms_withZeroCapacity_throwsException() {
        // Given
        RoomFilterRequest request = new RoomFilterRequest(0, true, false);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> reservationService.filterRooms(request)
        );
        
        assertEquals("Capacity must be positive", exception.getMessage());
        verify(meetingRoomRepository, never()).findByCapacityAndEquipment(anyInt(), anyBoolean(), anyBoolean());
    }
    
    /**
     * Test filtering with negative capacity throws exception.
     * Validates Requirement 1.3: Reject zero or negative capacity
     */
    @Test
    void filterRooms_withNegativeCapacity_throwsException() {
        // Given
        RoomFilterRequest request = new RoomFilterRequest(-5, false, true);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> reservationService.filterRooms(request)
        );
        
        assertEquals("Capacity must be positive", exception.getMessage());
        verify(meetingRoomRepository, never()).findByCapacityAndEquipment(anyInt(), anyBoolean(), anyBoolean());
    }
    
    /**
     * Test filtering with minimum valid capacity (1) works correctly.
     * Validates Requirement 1.1: Accept minimum valid capacity
     */
    @Test
    void filterRooms_withMinimumCapacity_returnsResults() {
        // Given
        RoomFilterRequest request = new RoomFilterRequest(1, false, false);
        List<MeetingRoom> mockRooms = Arrays.asList(testRoom1);
        when(meetingRoomRepository.findByCapacityAndEquipment(1, false, false))
            .thenReturn(mockRooms);
        
        // When
        List<MeetingRoomDTO> result = reservationService.filterRooms(request);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(meetingRoomRepository).findByCapacityAndEquipment(1, false, false);
    }
    
    // ========== Create Reservation Tests ==========
    
    /**
     * Test creating reservation with valid data succeeds.
     * Validates Requirement 2.1: Create reservation with valid data
     */
    @Test
    void createReservation_withValidData_returnsReservationResponse() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(2);
        ReservationRequest request = new ReservationRequest(1L, "user123", startTime, endTime);
        
        when(meetingRoomRepository.findById(1L)).thenReturn(Optional.of(testRoom1));
        
        Reservation savedReservation = new Reservation(
            100L, testRoom1, "user123", startTime, endTime, LocalDateTime.now()
        );
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);
        
        // When
        ReservationResponse response = reservationService.createReservation(request);
        
        // Then
        assertNotNull(response);
        assertEquals(100L, response.getReservationId());
        assertEquals(1L, response.getRoomId());
        assertEquals("101", response.getRoomName());
        assertEquals("user123", response.getUserId());
        assertEquals(startTime, response.getStartTime());
        assertEquals(endTime, response.getEndTime());
        assertNotNull(response.getCreatedAt());
        
        verify(meetingRoomRepository).findById(1L);
        verify(reservationRepository).save(any(Reservation.class));
    }
    
    /**
     * Test creating reservation with end time before start time throws exception.
     * Validates Requirement 2.2: End time must be after start time
     */
    @Test
    void createReservation_withEndTimeBeforeStartTime_throwsException() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(2);
        LocalDateTime endTime = LocalDateTime.now().plusHours(1);
        ReservationRequest request = new ReservationRequest(1L, "user123", startTime, endTime);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> reservationService.createReservation(request)
        );
        
        assertEquals("End time must be after start time", exception.getMessage());
        verify(meetingRoomRepository, never()).findById(anyLong());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
    
    /**
     * Test creating reservation with end time equal to start time throws exception.
     * Validates Requirement 2.2: End time must be after start time
     */
    @Test
    void createReservation_withEndTimeEqualToStartTime_throwsException() {
        // Given
        LocalDateTime time = LocalDateTime.now().plusHours(1);
        ReservationRequest request = new ReservationRequest(1L, "user123", time, time);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> reservationService.createReservation(request)
        );
        
        assertEquals("End time must be after start time", exception.getMessage());
        verify(meetingRoomRepository, never()).findById(anyLong());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
    
    /**
     * Test creating reservation with past start time throws exception.
     * Validates Requirement 2.3: Start time must be in the future
     */
    @Test
    void createReservation_withPastStartTime_throwsException() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(1);
        ReservationRequest request = new ReservationRequest(1L, "user123", startTime, endTime);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> reservationService.createReservation(request)
        );
        
        assertEquals("Start time must be in the future", exception.getMessage());
        verify(meetingRoomRepository, never()).findById(anyLong());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
    
    /**
     * Test creating reservation with non-existent room throws exception.
     * Validates Requirement 2.4: Verify room exists
     */
    @Test
    void createReservation_withNonExistentRoom_throwsNotFoundException() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(2);
        ReservationRequest request = new ReservationRequest(999L, "user123", startTime, endTime);
        
        when(meetingRoomRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> reservationService.createReservation(request)
        );
        
        assertTrue(exception.getMessage().contains("Room not found"));
        assertTrue(exception.getMessage().contains("999"));
        verify(meetingRoomRepository).findById(999L);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
    
    /**
     * Test creating reservation with minimum valid time difference (1 second).
     * Validates Requirement 2.1: Accept minimum valid time range
     */
    @Test
    void createReservation_withMinimumTimeDifference_succeeds() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = startTime.plusSeconds(1);
        ReservationRequest request = new ReservationRequest(1L, "user123", startTime, endTime);
        
        when(meetingRoomRepository.findById(1L)).thenReturn(Optional.of(testRoom1));
        
        Reservation savedReservation = new Reservation(
            100L, testRoom1, "user123", startTime, endTime, LocalDateTime.now()
        );
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);
        
        // When
        ReservationResponse response = reservationService.createReservation(request);
        
        // Then
        assertNotNull(response);
        assertEquals(100L, response.getReservationId());
        verify(reservationRepository).save(any(Reservation.class));
    }
}
