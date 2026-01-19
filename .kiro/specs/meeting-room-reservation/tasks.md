# Implementation Plan: Meeting Room Filtering and Reservation

## Overview

This implementation plan breaks down the meeting room filtering and reservation feature into discrete coding tasks. The approach follows a bottom-up strategy: starting with data models and repositories, then building service layer logic, followed by API endpoints, and finally frontend components. Testing tasks are integrated throughout to validate functionality incrementally.

**Important Note**: This phase requires **combined filtering only** - users must provide both capacity and equipment requirements together. Single-condition filtering is not supported.

## Tasks

- [ ] 1. Set up database schema and entities
  - [x] 1.1 Create Reservation entity with JPA annotations
    - Define entity class with id, meetingRoom (ManyToOne), userId, startTime, endTime, createdAt fields
    - Add Lombok annotations (@Data, @Entity, @Table)
    - Configure table name as "reservations" and add index on (room_id, start_time, end_time)
    - _Requirements: 2.1, 2.6_
  
  - [x] 1.2 Create database migration script for reservations table
    - Write SQL script to create reservations table with foreign key to meeting_rooms
    - Add to src/main/resources/db/migration if using Flyway, or configure in application.yml for H2
    - _Requirements: 2.6_
  
  - [ ]* 1.3 Write property test for Reservation entity persistence
    - **Property 8: Reservation Persistence Round-Trip**
    - **Validates: Requirements 2.6**
    - Generate random valid reservations, save to database, retrieve by ID, verify all fields match

- [ ] 2. Implement repository layer
  - [x] 2.1 Create ReservationRepository interface
    - Extend JpaRepository<Reservation, Long>
    - No custom methods needed for current phase
    - _Requirements: 2.1, 2.6_
  
  - [x] 2.2 Add custom query method to MeetingRoomRepository
    - Implement findByCapacityAndEquipment method with @Query annotation
    - JPQL query: "SELECT m FROM MeetingRoom m WHERE m.capacity >= :requiredCapacity AND (:requiresAudio = false OR m.hasAudio = true) AND (:requiresVideo = false OR m.hasVideo = true)"
    - _Requirements: 1.1_
  
  - [ ]* 2.3 Write property test for combined filtering query
    - **Property 1: Combined Filtering Correctness**
    - **Validates: Requirements 1.1**
    - Generate random filter criteria (with all fields provided) and room datasets, verify all returned rooms meet capacity AND equipment requirements
  
  - [ ]* 2.4 Write property test for single condition rejection
    - **Property 2: Single Condition Rejection**
    - **Validates: Requirements 1.2**
    - Generate filter requests with missing fields (null capacity, audio, or video), verify service rejects them with error

- [ ] 3. Create DTOs for request and response
  - [x] 3.1 Create RoomFilterRequest DTO
    - Add fields: requiredCapacity (Integer), requiresAudio (Boolean), requiresVideo (Boolean)
    - Add Jakarta validation annotations: @NotNull for all fields, @Min(1) for capacity
    - Add comment: "All fields are required - single-condition filtering is not supported"
    - Add Lombok @Data annotation
    - _Requirements: 1.1, 1.2, 1.3, 5.1_
  
  - [x] 3.2 Create ReservationRequest DTO
    - Add fields: roomId (Long), userId (String), startTime (LocalDateTime), endTime (LocalDateTime)
    - Add validation annotations: @NotNull, @NotBlank for userId, @Future for startTime
    - Add Lombok @Data annotation
    - _Requirements: 2.1, 2.2, 2.3, 5.1_
  
  - [x] 3.3 Create ReservationResponse DTO
    - Add fields: reservationId, roomId, roomName, userId, startTime, endTime, createdAt
    - Add Lombok @Data annotation
    - _Requirements: 2.1, 4.2_
  
  - [ ]* 3.4 Write property test for DTO validation
    - **Property 11: Required Field Validation**
    - **Validates: Requirements 5.1**
    - Generate requests with missing required fields, verify validation rejects them
  
  - [ ]* 3.5 Write property test for single condition rejection
    - **Property 2: Single Condition Rejection**
    - **Validates: Requirements 1.2**
    - Generate filter requests with one or more null fields, verify validation rejects them

- [ ] 4. Implement service layer
  - [x] 4.1 Create ReservationService interface
    - Define method signatures: filterRooms(RoomFilterRequest), createReservation(ReservationRequest)
    - _Requirements: 1.1, 2.1_
  
  - [x] 4.2 Implement ReservationServiceImpl - filtering logic
    - Inject MeetingRoomRepository
    - Implement filterRooms method with capacity validation (throw IllegalArgumentException if <= 0)
    - Add validation to ensure all filter fields are provided (enforced by @NotNull annotations)
    - Call repository.findByCapacityAndEquipment and convert results to MeetingRoomDTO
    - Add @Service and @Transactional annotations
    - _Requirements: 1.1, 1.2, 1.3_
  
  - [ ]* 4.3 Write property test for invalid capacity rejection
    - **Property 3: Invalid Capacity Rejection**
    - **Validates: Requirements 1.3**
    - Generate random non-positive capacity values, verify service rejects them with error
  
  - [x] 4.4 Implement ReservationServiceImpl - reservation creation logic
    - Validate end time > start time (throw IllegalArgumentException if not)
    - Validate start time is in future (throw IllegalArgumentException if past)
    - Verify room exists (throw ResourceNotFoundException if not found)
    - Create and save Reservation entity
    - Convert to ReservationResponse with room name
    - _Requirements: 2.1, 2.2, 2.3, 2.4_
  
  - [ ]* 4.5 Write property tests for reservation validation
    - **Property 4: Reservation Creation Success**
    - **Validates: Requirements 2.1**
    - Generate random valid reservations, verify creation succeeds and returns complete response
  
  - [ ]* 4.6 Write property test for invalid time range rejection
    - **Property 5: Invalid Time Range Rejection**
    - **Validates: Requirements 2.2**
    - Generate random time pairs where end <= start, verify service rejects them
  
  - [ ]* 4.7 Write property test for past date rejection
    - **Property 6: Past Date Rejection**
    - **Validates: Requirements 2.3**
    - Generate random past timestamps, verify service rejects them
  
  - [ ]* 4.8 Write property test for non-existent room rejection
    - **Property 7: Non-existent Room Rejection**
    - **Validates: Requirements 2.4**
    - Generate random non-existent room IDs, verify service rejects them

- [ ] 5. Checkpoint - Ensure service layer tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 6. Implement controller layer
  - [x] 6.1 Create ReservationController
    - Add @RestController and @RequestMapping("/api/reservations") annotations
    - Inject ReservationService
    - _Requirements: 1.1, 2.1_
  
  - [x] 6.2 Implement POST /api/reservations/filter endpoint
    - Accept @Valid @RequestBody RoomFilterRequest
    - Call service.filterRooms and return ResponseEntity.ok with results
    - _Requirements: 1.1, 3.1_
  
  - [x] 6.3 Implement POST /api/reservations endpoint
    - Accept @Valid @RequestBody ReservationRequest
    - Call service.createReservation and return ResponseEntity.status(CREATED) with response
    - _Requirements: 2.1, 4.1_
  
  - [ ]* 6.4 Write unit tests for controller endpoints
    - Test filter endpoint with valid and invalid requests
    - Test reservation endpoint with valid and invalid requests
    - Mock service layer
    - _Requirements: 1.1, 2.1, 5.1_

- [ ] 7. Implement global exception handling
  - [x] 7.1 Create or enhance GlobalExceptionHandler
    - Add @RestControllerAdvice annotation
    - Handle MethodArgumentNotValidException (validation errors) - return 400 with field errors
    - Handle IllegalArgumentException (business rule violations) - return 400
    - Handle ResourceNotFoundException - return 404
    - _Requirements: 5.1, 5.3_
  
  - [ ]* 7.2 Write property test for error message field identification
    - **Property 12: Error Message Field Identification**
    - **Validates: Requirements 5.3**
    - Generate random validation failures, verify error response identifies the problematic field

- [ ] 8. Checkpoint - Ensure backend integration tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 9. Implement frontend API module
  - [x] 9.1 Create TypeScript interfaces in reservations.ts
    - Define RoomFilterRequest, ReservationRequest, ReservationResponse, MeetingRoomDTO interfaces
    - _Requirements: 1.1, 2.1_
  
  - [x] 9.2 Implement filterRooms API function
    - Use axios.post to call /api/reservations/filter
    - Return typed Promise<MeetingRoomDTO[]>
    - _Requirements: 1.1_
  
  - [x] 9.3 Implement createReservation API function
    - Use axios.post to call /api/reservations
    - Return typed Promise<ReservationResponse>
    - _Requirements: 2.1_
  
  - [ ]* 9.4 Write property test for API request structure
    - **Property 9: Filtered Results Structure**
    - **Validates: Requirements 3.1**
    - Generate random room data, verify response includes all required fields (id, name, capacity, hasAudio, hasVideo)

- [ ] 10. Implement MeetingRoomFilter component
  - [x] 10.1 Create MeetingRoomFilter.vue component
    - Set up form with capacity input (number, min=1, required) and equipment checkboxes (audio, video, both required)
    - Use v-model for two-way binding
    - Implement handleFilter method to call filterRooms API
    - Ensure all three fields are always provided (no optional filtering)
    - Emit 'filtered' event with results
    - Display error messages if API call fails
    - Style with Tailwind CSS
    - _Requirements: 1.1, 1.2, 3.1_
  
  - [ ]* 10.2 Write unit tests for MeetingRoomFilter component
    - Test form submission with valid data
    - Test error display when API fails
    - Test emission of filtered event
    - _Requirements: 1.1_

- [ ] 11. Implement ReservationForm component
  - [x] 11.1 Create ReservationForm.vue component
    - Accept props: roomId, roomName, userId
    - Set up form with datetime-local inputs for startTime and endTime
    - Implement handleSubmit method to call createReservation API
    - Convert datetime-local values to ISO 8601 format
    - Emit 'success' event with reservation response
    - Emit 'cancel' event for cancel button
    - Display error messages if API call fails
    - Style with Tailwind CSS
    - _Requirements: 2.1, 4.1_
  
  - [ ]* 11.2 Write property test for reservation form validation
    - **Property 10: Confirmation Data Completeness**
    - **Validates: Requirements 4.2**
    - Generate random successful reservations, verify confirmation includes room name, time period, and reservation ID
  
  - [ ]* 11.3 Write unit tests for ReservationForm component
    - Test form submission with valid data
    - Test error display for invalid time ranges
    - Test cancel button functionality
    - _Requirements: 2.1, 2.2_

- [ ] 12. Implement FilteredRoomList component
  - [x] 12.1 Create FilteredRoomList.vue component
    - Accept props: rooms (array of MeetingRoomDTO)
    - Display each room with name, capacity, equipment indicators
    - Add "Reserve" button for each room
    - Emit 'reserve' event with selected room when button clicked
    - Display "No rooms available" message when rooms array is empty
    - Style with Tailwind CSS consistent with existing MeetingRoomList
    - _Requirements: 3.1, 3.2_
  
  - [ ]* 12.2 Write unit tests for FilteredRoomList component
    - Test rendering of room list
    - Test empty state message
    - Test reserve button click
    - _Requirements: 3.1_

- [ ] 13. Integrate components into main application
  - [x] 13.1 Create or update reservation page/view
    - Compose MeetingRoomFilter, FilteredRoomList, and ReservationForm components
    - Manage state for filtered rooms and selected room
    - Handle component events (filtered, reserve, success, cancel)
    - Display confirmation message after successful reservation
    - _Requirements: 1.1, 2.1, 4.1_
  
  - [x] 13.2 Add navigation route for reservation feature
    - Update Vue Router configuration to include reservation route
    - Add navigation link in main menu/header
    - _Requirements: 1.1, 2.1_

- [ ] 14. Final checkpoint - End-to-end validation
  - Ensure all tests pass, ask the user if questions arise.
  - Verify filtering works with various capacity and equipment combinations
  - Verify reservation creation with valid and invalid inputs
  - Verify error messages display correctly

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Property tests validate universal correctness properties with minimum 100 iterations
- Unit tests validate specific examples and edge cases
- Backend uses jqwik for property-based testing, frontend uses fast-check
- All property tests must include comment tags referencing design document properties
