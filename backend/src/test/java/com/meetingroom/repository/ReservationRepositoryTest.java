package com.meetingroom.repository;

import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.entity.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for ReservationRepository.
 * 
 * Tests the custom query methods and basic CRUD operations for reservations.
 * Uses @DataJpaTest for lightweight JPA testing with an in-memory database.
 * 
 * Validates Requirements: 5.1, 5.2, 10.5
 */
@DataJpaTest
class ReservationRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    private MeetingRoom testRoom;
    private MeetingRoom anotherRoom;
    
    @BeforeEach
    void setUp() {
        // Create test meeting rooms
        testRoom = new MeetingRoom("301", true, true, 10);
        entityManager.persist(testRoom);
        
        anotherRoom = new MeetingRoom("302", false, false, 5);
        entityManager.persist(anotherRoom);
        
        entityManager.flush();
    }
    
    /**
     * Test that a reservation can be created and retrieved.
     * Validates Requirement 5.2: Store and retrieve reservation data
     */
    @Test
    void saveReservation_ShouldPersistAndRetrieve() {
        // Given
        LocalDateTime startTime = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 3, 15, 11, 0);
        LocalDateTime createdAt = LocalDateTime.now();
        Reservation reservation = new Reservation(testRoom, "user123", startTime, endTime, createdAt);
        
        // When
        Reservation saved = reservationRepository.save(reservation);
        entityManager.flush();
        Reservation retrieved = reservationRepository.findById(saved.getId()).orElse(null);
        
        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getMeetingRoom().getRoomNumber()).isEqualTo("301");
        assertThat(retrieved.getUserId()).isEqualTo("user123");
        assertThat(retrieved.getStartTime()).isEqualTo(startTime);
        assertThat(retrieved.getEndTime()).isEqualTo(endTime);
        assertThat(retrieved.getCreatedAt()).isNotNull();
    }
    
    /**
     * Test finding reservations by user ID.
     * Validates Requirement 5.1: Query reservations by user
     */
    @Test
    void findByUserId_ShouldReturnUserReservations() {
        // Given
        LocalDateTime start1 = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 3, 15, 11, 0);
        LocalDateTime created1 = LocalDateTime.now();
        Reservation reservation1 = new Reservation(testRoom, "user123", start1, end1, created1);
        reservationRepository.save(reservation1);
        
        LocalDateTime start2 = LocalDateTime.of(2024, 3, 16, 14, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 3, 16, 15, 0);
        LocalDateTime created2 = LocalDateTime.now();
        Reservation reservation2 = new Reservation(anotherRoom, "user123", start2, end2, created2);
        reservationRepository.save(reservation2);
        
        LocalDateTime start3 = LocalDateTime.of(2024, 3, 17, 9, 0);
        LocalDateTime end3 = LocalDateTime.of(2024, 3, 17, 10, 0);
        LocalDateTime created3 = LocalDateTime.now();
        Reservation reservation3 = new Reservation(testRoom, "user456", start3, end3, created3);
        reservationRepository.save(reservation3);
        
        entityManager.flush();
        
        // When
        List<Reservation> user123Reservations = reservationRepository.findByUserId("user123");
        List<Reservation> user456Reservations = reservationRepository.findByUserId("user456");
        
        // Then
        assertThat(user123Reservations).hasSize(2);
        assertThat(user456Reservations).hasSize(1);
        assertThat(user456Reservations.get(0).getUserId()).isEqualTo("user456");
    }
    
    /**
     * Test finding overlapping reservations for time conflict detection.
     * Validates Requirement 5.1: Query reservations by room and time range
     * Validates Requirement 10.5: Room-specific conflict detection
     */
    @Test
    void findByRoomAndTimeRange_ShouldReturnOverlappingReservations() {
        // Given - Create an existing reservation from 10:00 to 11:00
        LocalDateTime existingStart = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime existingEnd = LocalDateTime.of(2024, 3, 15, 11, 0);
        LocalDateTime createdAt = LocalDateTime.now();
        Reservation existing = new Reservation(testRoom, "user123", existingStart, existingEnd, createdAt);
        reservationRepository.save(existing);
        entityManager.flush();
        
        // When - Check for conflicts with a reservation from 10:30 to 11:30 (overlaps)
        LocalDateTime requestedStart = LocalDateTime.of(2024, 3, 15, 10, 30);
        LocalDateTime requestedEnd = LocalDateTime.of(2024, 3, 15, 11, 30);
        List<Reservation> conflicts = reservationRepository
            .findByMeetingRoomAndStartTimeLessThanAndEndTimeGreaterThan(
                testRoom, requestedEnd, requestedStart
            );
        
        // Then - Should find the overlapping reservation
        assertThat(conflicts).hasSize(1);
        assertThat(conflicts.get(0).getId()).isEqualTo(existing.getId());
    }
    
    /**
     * Test that back-to-back reservations do not conflict.
     * Validates Requirement 10.5: Allow back-to-back reservations
     */
    @Test
    void findByRoomAndTimeRange_BackToBackReservations_ShouldNotConflict() {
        // Given - Create an existing reservation from 10:00 to 11:00
        LocalDateTime existingStart = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime existingEnd = LocalDateTime.of(2024, 3, 15, 11, 0);
        LocalDateTime createdAt = LocalDateTime.now();
        Reservation existing = new Reservation(testRoom, "user123", existingStart, existingEnd, createdAt);
        reservationRepository.save(existing);
        entityManager.flush();
        
        // When - Check for conflicts with a reservation from 11:00 to 12:00 (back-to-back)
        LocalDateTime requestedStart = LocalDateTime.of(2024, 3, 15, 11, 0);
        LocalDateTime requestedEnd = LocalDateTime.of(2024, 3, 15, 12, 0);
        List<Reservation> conflicts = reservationRepository
            .findByMeetingRoomAndStartTimeLessThanAndEndTimeGreaterThan(
                testRoom, requestedEnd, requestedStart
            );
        
        // Then - Should not find any conflicts
        assertThat(conflicts).isEmpty();
    }
    
    /**
     * Test that conflicts are room-specific.
     * Validates Requirement 10.5: Room-specific conflict detection
     */
    @Test
    void findByRoomAndTimeRange_DifferentRooms_ShouldNotConflict() {
        // Given - Create a reservation in testRoom from 10:00 to 11:00
        LocalDateTime start = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime end = LocalDateTime.of(2024, 3, 15, 11, 0);
        LocalDateTime createdAt = LocalDateTime.now();
        Reservation reservation = new Reservation(testRoom, "user123", start, end, createdAt);
        reservationRepository.save(reservation);
        entityManager.flush();
        
        // When - Check for conflicts in anotherRoom during the same time
        LocalDateTime requestedStart = LocalDateTime.of(2024, 3, 15, 10, 30);
        LocalDateTime requestedEnd = LocalDateTime.of(2024, 3, 15, 11, 30);
        List<Reservation> conflicts = reservationRepository
            .findByMeetingRoomAndStartTimeLessThanAndEndTimeGreaterThan(
                anotherRoom, requestedEnd, requestedStart
            );
        
        // Then - Should not find any conflicts (different room)
        assertThat(conflicts).isEmpty();
    }
    
    /**
     * Test that reservations before the requested time do not conflict.
     * Validates Requirement 5.1: Accurate time-based filtering
     */
    @Test
    void findByRoomAndTimeRange_ReservationBefore_ShouldNotConflict() {
        // Given - Create a reservation from 9:00 to 10:00
        LocalDateTime existingStart = LocalDateTime.of(2024, 3, 15, 9, 0);
        LocalDateTime existingEnd = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime createdAt = LocalDateTime.now();
        Reservation existing = new Reservation(testRoom, "user123", existingStart, existingEnd, createdAt);
        reservationRepository.save(existing);
        entityManager.flush();
        
        // When - Check for conflicts with a reservation from 10:00 to 11:00
        LocalDateTime requestedStart = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime requestedEnd = LocalDateTime.of(2024, 3, 15, 11, 0);
        List<Reservation> conflicts = reservationRepository
            .findByMeetingRoomAndStartTimeLessThanAndEndTimeGreaterThan(
                testRoom, requestedEnd, requestedStart
            );
        
        // Then - Should not find any conflicts
        assertThat(conflicts).isEmpty();
    }
    
    /**
     * Test that reservations after the requested time do not conflict.
     * Validates Requirement 5.1: Accurate time-based filtering
     */
    @Test
    void findByRoomAndTimeRange_ReservationAfter_ShouldNotConflict() {
        // Given - Create a reservation from 12:00 to 13:00
        LocalDateTime existingStart = LocalDateTime.of(2024, 3, 15, 12, 0);
        LocalDateTime existingEnd = LocalDateTime.of(2024, 3, 15, 13, 0);
        LocalDateTime createdAt = LocalDateTime.now();
        Reservation existing = new Reservation(testRoom, "user123", existingStart, existingEnd, createdAt);
        reservationRepository.save(existing);
        entityManager.flush();
        
        // When - Check for conflicts with a reservation from 10:00 to 11:00
        LocalDateTime requestedStart = LocalDateTime.of(2024, 3, 15, 10, 0);
        LocalDateTime requestedEnd = LocalDateTime.of(2024, 3, 15, 11, 0);
        List<Reservation> conflicts = reservationRepository
            .findByMeetingRoomAndStartTimeLessThanAndEndTimeGreaterThan(
                testRoom, requestedEnd, requestedStart
            );
        
        // Then - Should not find any conflicts
        assertThat(conflicts).isEmpty();
    }
}
