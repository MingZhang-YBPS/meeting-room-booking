package com.meetingroom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the Meeting Room Reservation System.
 * 
 * This class serves as the entry point for the Spring Boot application,
 * enabling auto-configuration, component scanning, and application startup.
 */
@SpringBootApplication
public class MeetingRoomApplication {
    
    /**
     * Main method that starts the Spring Boot application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(MeetingRoomApplication.class, args);
    }
}
