package com.meetingroom.config;

import com.meetingroom.entity.MeetingRoom;
import com.meetingroom.repository.MeetingRoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Component that initializes the database with predefined meeting room data at application startup.
 * 
 * This component implements CommandLineRunner to execute initialization logic after the
 * Spring application context is fully loaded. It populates the database with five meeting
 * rooms (201-205) with their respective attributes if the database is empty.
 * 
 * Validates Requirements: 2.2, 3.1, 3.2, 3.3, 3.4, 3.5, 3.6
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final MeetingRoomRepository repository;
    
    /**
     * Executes the data initialization logic at application startup.
     * 
     * Checks if the database already contains meeting room data to prevent
     * duplicate records on subsequent application restarts. If the database
     * is empty, creates and persists five predefined meeting rooms.
     * 
     * Meeting Room Specifications:
     * - Room 201: No audio/video equipment, capacity 5
     * - Room 202: No audio/video equipment, capacity 10
     * - Room 203: Has audio/video equipment, capacity 50
     * - Room 204: Has audio/video equipment, capacity 10
     * - Room 205: Has audio/video equipment, capacity 10
     * 
     * Validates Requirement 2.2: System initializes database with predefined data at startup
     * Validates Requirement 3.1: Creates meeting room records for rooms 201-205
     * Validates Requirement 3.2: Configures room 201 with no AV and capacity 5
     * Validates Requirement 3.3: Configures room 202 with no AV and capacity 10
     * Validates Requirement 3.4: Configures room 203 with AV and capacity 50
     * Validates Requirement 3.5: Configures room 204 with AV and capacity 10
     * Validates Requirement 3.6: Configures room 205 with AV and capacity 10
     * 
     * @param args command line arguments (not used)
     */
    @Override
    public void run(String... args) {
        log.info("Starting data initialization...");
        
        // Check if data already exists to prevent duplicates
        if (repository.count() == 0) {
            log.info("Database is empty. Initializing meeting room data...");
            
            // Create meeting room 201: no audio, no video, capacity 5
            MeetingRoom room201 = new MeetingRoom("201", false, false, 5);
            repository.save(room201);
            log.debug("Created meeting room 201: no audio/video, capacity 5");
            
            // Create meeting room 202: no audio, no video, capacity 10
            MeetingRoom room202 = new MeetingRoom("202", false, false, 10);
            repository.save(room202);
            log.debug("Created meeting room 202: no audio/video, capacity 10");
            
            // Create meeting room 203: has audio and video, capacity 50
            MeetingRoom room203 = new MeetingRoom("203", true, true, 50);
            repository.save(room203);
            log.debug("Created meeting room 203: has audio/video, capacity 50");
            
            // Create meeting room 204: has audio and video, capacity 10
            MeetingRoom room204 = new MeetingRoom("204", true, true, 10);
            repository.save(room204);
            log.debug("Created meeting room 204: has audio/video, capacity 10");
            
            // Create meeting room 205: has audio and video, capacity 10
            MeetingRoom room205 = new MeetingRoom("205", true, true, 10);
            repository.save(room205);
            log.debug("Created meeting room 205: has audio/video, capacity 10");
            
            log.info("Successfully initialized {} meeting rooms", repository.count());
        } else {
            log.info("Database already contains {} meeting room(s). Skipping initialization.", 
                    repository.count());
        }
    }
}
