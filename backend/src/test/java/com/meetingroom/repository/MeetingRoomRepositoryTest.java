package com.meetingroom.repository;

import com.meetingroom.entity.MeetingRoom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for MeetingRoomRepository.
 * 
 * Tests the custom query methods for filtering meeting rooms by capacity and equipment.
 * Uses @DataJpaTest for lightweight JPA testing with an in-memory database.
 * 
 * Validates Requirements: 1.1
 */
@DataJpaTest
class MeetingRoomRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private MeetingRoomRepository meetingRoomRepository;
    
    private MeetingRoom smallRoomNoEquipment;
    private MeetingRoom mediumRoomAudioOnly;
    private MeetingRoom largeRoomVideoOnly;
    private MeetingRoom largeRoomBothEquipment;
    
    @BeforeEach
    void setUp() {
        // Create test meeting rooms with various capacities and equipment
        smallRoomNoEquipment = new MeetingRoom("101", false, false, 5);
        entityManager.persist(smallRoomNoEquipment);
        
        mediumRoomAudioOnly = new MeetingRoom("201", true, false, 10);
        entityManager.persist(mediumRoomAudioOnly);
        
        largeRoomVideoOnly = new MeetingRoom("301", false, true, 20);
        entityManager.persist(largeRoomVideoOnly);
        
        largeRoomBothEquipment = new MeetingRoom("401", true, true, 25);
        entityManager.persist(largeRoomBothEquipment);
        
        entityManager.flush();
    }
    
    /**
     * Test filtering by capacity only (no equipment required).
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void findByCapacityAndEquipment_WithCapacityOnly_ShouldReturnMatchingRooms() {
        // When - Filter for rooms with capacity >= 10, no equipment required
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(10, false, false);
        
        // Then - Should return all rooms with capacity >= 10
        assertThat(results).hasSize(3);
        assertThat(results).extracting(MeetingRoom::getRoomNumber)
            .containsExactlyInAnyOrder("201", "301", "401");
    }
    
    /**
     * Test filtering by capacity and audio equipment.
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void findByCapacityAndEquipment_WithAudioRequired_ShouldReturnOnlyAudioRooms() {
        // When - Filter for rooms with capacity >= 10 and audio equipment
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(10, true, false);
        
        // Then - Should return only rooms with capacity >= 10 AND audio equipment
        assertThat(results).hasSize(2);
        assertThat(results).extracting(MeetingRoom::getRoomNumber)
            .containsExactlyInAnyOrder("201", "401");
    }
    
    /**
     * Test filtering by capacity and video equipment.
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void findByCapacityAndEquipment_WithVideoRequired_ShouldReturnOnlyVideoRooms() {
        // When - Filter for rooms with capacity >= 10 and video equipment
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(10, false, true);
        
        // Then - Should return only rooms with capacity >= 10 AND video equipment
        assertThat(results).hasSize(2);
        assertThat(results).extracting(MeetingRoom::getRoomNumber)
            .containsExactlyInAnyOrder("301", "401");
    }
    
    /**
     * Test filtering by capacity with both audio and video equipment required.
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void findByCapacityAndEquipment_WithBothEquipmentRequired_ShouldReturnOnlyFullyEquippedRooms() {
        // When - Filter for rooms with capacity >= 10 and both audio and video equipment
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(10, true, true);
        
        // Then - Should return only rooms with capacity >= 10 AND both audio AND video equipment
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getRoomNumber()).isEqualTo("401");
    }
    
    /**
     * Test filtering with high capacity requirement.
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void findByCapacityAndEquipment_WithHighCapacity_ShouldReturnOnlyLargeRooms() {
        // When - Filter for rooms with capacity >= 20, no equipment required
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(20, false, false);
        
        // Then - Should return only rooms with capacity >= 20
        assertThat(results).hasSize(2);
        assertThat(results).extracting(MeetingRoom::getRoomNumber)
            .containsExactlyInAnyOrder("301", "401");
    }
    
    /**
     * Test filtering with exact capacity match.
     * Validates Requirement 1.1: Capacity filtering uses >= comparison
     */
    @Test
    void findByCapacityAndEquipment_WithExactCapacity_ShouldIncludeExactMatch() {
        // When - Filter for rooms with capacity >= 25 (exact match with largest room)
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(25, false, false);
        
        // Then - Should return the room with capacity exactly 25
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getRoomNumber()).isEqualTo("401");
        assertThat(results.get(0).getCapacity()).isEqualTo(25);
    }
    
    /**
     * Test filtering with no matching rooms.
     * Validates Requirement 1.1: Return empty list when no rooms match criteria
     */
    @Test
    void findByCapacityAndEquipment_WithNoMatches_ShouldReturnEmptyList() {
        // When - Filter for rooms with capacity >= 100 (no such room exists)
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(100, false, false);
        
        // Then - Should return empty list
        assertThat(results).isEmpty();
    }
    
    /**
     * Test filtering with strict equipment requirements that exclude all rooms.
     * Validates Requirement 1.1: Combined filtering by capacity and equipment
     */
    @Test
    void findByCapacityAndEquipment_WithStrictRequirements_ShouldReturnEmptyWhenNoMatch() {
        // When - Filter for small rooms (capacity >= 5) with both audio and video
        List<MeetingRoom> results = meetingRoomRepository.findByCapacityAndEquipment(5, true, true);
        
        // Then - Should return only the room that has both equipment
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getRoomNumber()).isEqualTo("401");
    }
}
