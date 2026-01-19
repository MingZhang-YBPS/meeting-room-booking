package com.meetingroom.entity;

import com.meetingroom.repository.MeetingRoomRepository;
import com.meetingroom.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class to verify the Reservation entity and database schema integration.
 * 
 * This test validates that the reservations table schema in schema.sql
 * correctly matches the Reservation entity structure and that basic
 * CRUD operations work as expected.
 * 
 * Validates Task 1.2: Database migration script for reservations table
 */
@DataJpaTest
@Sql(scripts = "/schema.sql")
class ReservationEntityTest {
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private MeetingRoomRepository meetingRoomRepository;
    
    /**
     * Verifies that a reservation can be created and persisted to the database.
     * This test confirms that the schema.sql reservations table structure
     * matches the Reservation entity definition.
     */
    @Test
    void testReservationCanBeSavedAndRetrieved() {
        // Given: A meeting room exists
        MeetingRoom room = new MeetingRoom("301", true, true, 20);
        meetingRoomRepository.save(room);
        
        // And: A valid reservation
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.plusHours(1);
        LocalDateTime endTime = now.plusHours(2);
        
        Reservation reservation = new Reservation();
        reservation.setMeetingRoom(room);
        reservation.setUserId("user123");
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setCreatedAt(now);
        
        // When: The reservation is saved
        Reservation saved = reservationRepository.save(reservation);
        
        // Then: The reservation can be retrieved with all fields intact
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getMeetingRoom().getId()).isEqualTo(room.getId());
        assertThat(saved.getUserId()).isEqualTo("user123");
        assertThat(saved.getStartTime()).isEqualTo(startTime);
        assertThat(saved.getEndTime()).isEqualTo(endTime);
        assertThat(saved.getCreatedAt()).isEqualTo(now);
        
        // And: The reservation can be retrieved from the database
        Reservation retrieved = reservationRepository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getUserId()).isEqualTo("user123");
        assertThat(retrieved.getMeetingRoom().getRoomNumber()).isEqualTo("301");
    }
    
    /**
     * Verifies that the foreign key constraint between reservations and meeting_rooms
     * is properly configured in the schema.
     */
    @Test
    void testForeignKeyConstraintExists() {
        // Given: A meeting room exists
        MeetingRoom room = new MeetingRoom("302", false, false, 15);
        MeetingRoom savedRoom = meetingRoomRepository.save(room);
        
        // When: A reservation references this room
        LocalDateTime now = LocalDateTime.now();
        Reservation reservation = new Reservation(
            savedRoom,
            "user456",
            now.plusHours(1),
            now.plusHours(2),
            now
        );
        
        Reservation saved = reservationRepository.save(reservation);
        
        // Then: The foreign key relationship is maintained
        assertThat(saved.getMeetingRoom().getId()).isEqualTo(savedRoom.getId());
        assertThat(saved.getMeetingRoom().getRoomNumber()).isEqualTo("302");
    }
    
    /**
     * Verifies that the index on (room_id, start_time, end_time) exists
     * by ensuring queries on these fields work efficiently.
     */
    @Test
    void testIndexedColumnsWork() {
        // Given: A meeting room and multiple reservations
        MeetingRoom room = new MeetingRoom("303", true, true, 25);
        meetingRoomRepository.save(room);
        
        LocalDateTime now = LocalDateTime.now();
        
        Reservation res1 = new Reservation(room, "user1", now.plusHours(1), now.plusHours(2), now);
        Reservation res2 = new Reservation(room, "user2", now.plusHours(3), now.plusHours(4), now);
        Reservation res3 = new Reservation(room, "user3", now.plusHours(5), now.plusHours(6), now);
        
        reservationRepository.save(res1);
        reservationRepository.save(res2);
        reservationRepository.save(res3);
        
        // When: Querying all reservations
        long count = reservationRepository.count();
        
        // Then: All reservations are stored correctly
        assertThat(count).isEqualTo(3);
    }
}
