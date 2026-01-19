package com.meetingroom.config;

import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.repository.MeetingRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DataInitializer component.
 * 
 * Tests verify that the DataInitializer correctly populates the database
 * with predefined meeting room data and prevents duplicate initialization.
 * 
 * Validates Requirements: 2.2, 3.1, 3.2, 3.3, 3.4, 3.5, 3.6
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DataInitializer Tests")
class DataInitializerTest {
    
    @Mock
    private MeetingRoomRepository repository;
    
    @InjectMocks
    private DataInitializer dataInitializer;
    
    @BeforeEach
    void setUp() {
        // Reset mock before each test
        reset(repository);
    }
    
    @Test
    @DisplayName("Should create 5 meeting rooms when database is empty")
    void shouldCreateFiveRoomsWhenDatabaseIsEmpty() throws Exception {
        // Given: Database is empty initially, then has 5 rooms after saving
        when(repository.count()).thenReturn(0L, 5L);
        when(repository.save(any(MeetingRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: 5 meeting rooms should be saved
        verify(repository, times(2)).count(); // Once to check if empty, once to log final count
        verify(repository, times(5)).save(any(MeetingRoom.class));
    }
    
    @Test
    @DisplayName("Should not create rooms when database already contains data")
    void shouldNotCreateRoomsWhenDatabaseHasData() throws Exception {
        // Given: Database already has data
        when(repository.count()).thenReturn(5L);
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: No rooms should be saved
        verify(repository, times(2)).count(); // Once to check if empty, once to log existing count
        verify(repository, never()).save(any(MeetingRoom.class));
    }
    
    @Test
    @DisplayName("Should create room 201 with correct attributes")
    void shouldCreateRoom201WithCorrectAttributes() throws Exception {
        // Given: Database is empty
        when(repository.count()).thenReturn(0L);
        when(repository.save(any(MeetingRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: Room 201 should be created with no audio/video and capacity 5
        verify(repository).save(argThat(room -> 
            "201".equals(room.getRoomNumber()) && 
            !room.getHasAudio() && 
            !room.getHasVideo() && 
            room.getCapacity() == 5
        ));
    }
    
    @Test
    @DisplayName("Should create room 202 with correct attributes")
    void shouldCreateRoom202WithCorrectAttributes() throws Exception {
        // Given: Database is empty
        when(repository.count()).thenReturn(0L);
        when(repository.save(any(MeetingRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: Room 202 should be created with no audio/video and capacity 10
        verify(repository).save(argThat(room -> 
            "202".equals(room.getRoomNumber()) && 
            !room.getHasAudio() && 
            !room.getHasVideo() && 
            room.getCapacity() == 10
        ));
    }
    
    @Test
    @DisplayName("Should create room 203 with correct attributes")
    void shouldCreateRoom203WithCorrectAttributes() throws Exception {
        // Given: Database is empty
        when(repository.count()).thenReturn(0L);
        when(repository.save(any(MeetingRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: Room 203 should be created with audio and video and capacity 50
        verify(repository).save(argThat(room -> 
            "203".equals(room.getRoomNumber()) && 
            room.getHasAudio() && 
            room.getHasVideo() && 
            room.getCapacity() == 50
        ));
    }
    
    @Test
    @DisplayName("Should create room 204 with correct attributes")
    void shouldCreateRoom204WithCorrectAttributes() throws Exception {
        // Given: Database is empty
        when(repository.count()).thenReturn(0L);
        when(repository.save(any(MeetingRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: Room 204 should be created with audio and video and capacity 10
        verify(repository).save(argThat(room -> 
            "204".equals(room.getRoomNumber()) && 
            room.getHasAudio() && 
            room.getHasVideo() && 
            room.getCapacity() == 10
        ));
    }
    
    @Test
    @DisplayName("Should create room 205 with correct attributes")
    void shouldCreateRoom205WithCorrectAttributes() throws Exception {
        // Given: Database is empty
        when(repository.count()).thenReturn(0L);
        when(repository.save(any(MeetingRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When: DataInitializer runs
        dataInitializer.run();
        
        // Then: Room 205 should be created with audio and video and capacity 10
        verify(repository).save(argThat(room -> 
            "205".equals(room.getRoomNumber()) && 
            room.getHasAudio() && 
            room.getHasVideo() && 
            room.getCapacity() == 10
        ));
    }
}
