package com.meetingroom.dto;

import com.meetingroom.entity.MeetingRoom;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for MeetingRoomDTO.
 * 
 * Tests the DTO creation and the static factory method for converting
 * from MeetingRoom entities to DTOs.
 */
class MeetingRoomDTOTest {
    
    @Test
    void fromEntity_shouldCreateDTOWithAllFields() {
        // Given
        MeetingRoom entity = new MeetingRoom(1L, "201", false, false, 5);
        
        // When
        MeetingRoomDTO dto = MeetingRoomDTO.fromEntity(entity);
        
        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getRoomNumber()).isEqualTo("201");
        assertThat(dto.getName()).isEqualTo("201");
        assertThat(dto.getHasAudio()).isFalse();
        assertThat(dto.getHasVideo()).isFalse();
        assertThat(dto.getCapacity()).isEqualTo(5);
    }
    
    @Test
    void fromEntity_shouldHandleRoomWithAudioVideo() {
        // Given
        MeetingRoom entity = new MeetingRoom(2L, "203", true, true, 50);
        
        // When
        MeetingRoomDTO dto = MeetingRoomDTO.fromEntity(entity);
        
        // Then
        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getRoomNumber()).isEqualTo("203");
        assertThat(dto.getName()).isEqualTo("203");
        assertThat(dto.getHasAudio()).isTrue();
        assertThat(dto.getHasVideo()).isTrue();
        assertThat(dto.getCapacity()).isEqualTo(50);
    }
    
    @Test
    void fromEntity_shouldThrowExceptionWhenEntityIsNull() {
        // When/Then
        assertThatThrownBy(() -> MeetingRoomDTO.fromEntity(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Entity cannot be null");
    }
    
    @Test
    void constructor_shouldCreateDTOWithAllFields() {
        // When
        MeetingRoomDTO dto = new MeetingRoomDTO(1L, "204", "204", true, true, 10);
        
        // Then
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getRoomNumber()).isEqualTo("204");
        assertThat(dto.getName()).isEqualTo("204");
        assertThat(dto.getHasAudio()).isTrue();
        assertThat(dto.getHasVideo()).isTrue();
        assertThat(dto.getCapacity()).isEqualTo(10);
    }
    
    @Test
    void noArgsConstructor_shouldCreateEmptyDTO() {
        // When
        MeetingRoomDTO dto = new MeetingRoomDTO();
        
        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isNull();
        assertThat(dto.getRoomNumber()).isNull();
        assertThat(dto.getName()).isNull();
        assertThat(dto.getHasAudio()).isNull();
        assertThat(dto.getHasVideo()).isNull();
        assertThat(dto.getCapacity()).isNull();
    }
}
