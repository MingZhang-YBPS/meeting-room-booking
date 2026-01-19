# Design Document: Meeting Room Filtering and Reservation

## Overview

This feature extends the existing Meeting Room Display system by adding filtering and reservation capabilities. Users can filter meeting rooms based on **combined** capacity and equipment requirements (both conditions must be provided together - single-condition filtering is not supported in this phase), then create reservations for specific time periods. The design follows a three-tier architecture with clear separation between presentation (Vue 3), API (Spring Boot REST), and data access (Spring Data JPA) layers.

The system builds upon the existing `MeetingRoom` entity and adds a new `Reservation` entity to track bookings. The current phase intentionally excludes single-condition filtering, conflict detection, and cancellation functionality to focus on core combined filtering and reservation workflows.

## Architecture

### System Components

```mermaid
graph TB
    subgraph "Frontend - Vue 3"
        A[MeetingRoomFilter Component]
        B[ReservationForm Component]
        C[FilteredRoomList Component]
        D[API Module - reservations.ts]
    end
    
    subgraph "Backend - Spring Boot"
        E[ReservationController]
        F[ReservationService]
        G[MeetingRoomRepository]
        H[ReservationRepository]
    end
    
    subgraph "Database - MySQL"
        I[(meeting_rooms table)]
        J[(reservations table)]
    end
    
    A --> D
    B --> D
    C --> D
    D --> E
    E --> F
    F --> G
    F --> H
    G --> I
    H --> J
```

### Technology Stack Integration

- **Backend**: Java 17, Spring Boot 3.x, Spring Data JPA, Lombok, Jakarta Validation
- **Frontend**: Vue 3 Composition API, Axios, Tailwind CSS
- **Database**: MySQL (production), H2 (development)
- **Testing**: JUnit 5 + jqwik (backend), Vitest + fast-check (frontend)

## Components and Interfaces

### Backend Components

#### 1. Reservation Entity

```java
@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private MeetingRoom meetingRoom;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    
    @Column(nullable = false)
    private LocalDateTime endTime;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
}
```

#### 2. ReservationRepository

```java
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Basic CRUD operations provided by JpaRepository
}
```

#### 3. MeetingRoomRepository Enhancement

```java
public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {
    // Existing methods...
    
    // Custom query for combined filtering
    @Query("SELECT m FROM MeetingRoom m WHERE " +
           "m.capacity >= :requiredCapacity AND " +
           "(:requiresAudio = false OR m.hasAudio = true) AND " +
           "(:requiresVideo = false OR m.hasVideo = true)")
    List<MeetingRoom> findByCapacityAndEquipment(
        @Param("requiredCapacity") Integer requiredCapacity,
        @Param("requiresAudio") Boolean requiresAudio,
        @Param("requiresVideo") Boolean requiresVideo
    );
}
```

#### 4. DTOs

```java
// Filter request DTO
// Note: All fields are required - single-condition filtering is not supported
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomFilterRequest {
    @NotNull(message = "Required capacity must be specified")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer requiredCapacity;
    
    @NotNull(message = "Audio requirement must be specified")
    private Boolean requiresAudio;
    
    @NotNull(message = "Video requirement must be specified")
    private Boolean requiresVideo;
}

// Reservation request DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotNull(message = "User ID is required")
    @NotBlank(message = "User ID cannot be blank")
    private String userId;
    
    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;
    
    @NotNull(message = "End time is required")
    private LocalDateTime endTime;
}

// Reservation response DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long reservationId;
    private Long roomId;
    private String roomName;
    private String userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
}
```

#### 5. ReservationService Interface

```java
public interface ReservationService {
    List<MeetingRoomDTO> filterRooms(RoomFilterRequest filterRequest);
    ReservationResponse createReservation(ReservationRequest reservationRequest);
}
```

#### 6. ReservationServiceImpl

```java
@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {
    
    private final MeetingRoomRepository meetingRoomRepository;
    private final ReservationRepository reservationRepository;
    
    @Override
    public List<MeetingRoomDTO> filterRooms(RoomFilterRequest filterRequest) {
        // Validate all required fields are present (enforced by @NotNull annotations)
        // Validate capacity is positive
        if (filterRequest.getRequiredCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        
        // Query filtered rooms with combined criteria
        // Note: Single-condition filtering is not supported - all conditions must be provided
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
    
    @Override
    public ReservationResponse createReservation(ReservationRequest request) {
        // Validate time period
        if (request.getEndTime().isBefore(request.getStartTime()) || 
            request.getEndTime().equals(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        
        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time must be in the future");
        }
        
        // Verify room exists
        MeetingRoom room = meetingRoomRepository.findById(request.getRoomId())
            .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        
        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setMeetingRoom(room);
        reservation.setUserId(request.getUserId());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setCreatedAt(LocalDateTime.now());
        
        Reservation saved = reservationRepository.save(reservation);
        
        // Convert to response
        return convertToResponse(saved);
    }
    
    private MeetingRoomDTO convertToDTO(MeetingRoom room) {
        // Conversion logic
    }
    
    private ReservationResponse convertToResponse(Reservation reservation) {
        // Conversion logic
    }
}
```

#### 7. ReservationController

```java
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    
    private final ReservationService reservationService;
    
    @PostMapping("/filter")
    public ResponseEntity<List<MeetingRoomDTO>> filterRooms(
            @Valid @RequestBody RoomFilterRequest filterRequest) {
        List<MeetingRoomDTO> rooms = reservationService.filterRooms(filterRequest);
        return ResponseEntity.ok(rooms);
    }
    
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest reservationRequest) {
        ReservationResponse response = reservationService.createReservation(reservationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
```

### Frontend Components

#### 1. API Module (reservations.ts)

```typescript
import axios from 'axios';

export interface RoomFilterRequest {
  requiredCapacity: number;
  requiresAudio: boolean;
  requiresVideo: boolean;
}

export interface ReservationRequest {
  roomId: number;
  userId: string;
  startTime: string; // ISO 8601 format
  endTime: string;   // ISO 8601 format
}

export interface ReservationResponse {
  reservationId: number;
  roomId: number;
  roomName: string;
  userId: string;
  startTime: string;
  endTime: string;
  createdAt: string;
}

export interface MeetingRoomDTO {
  id: number;
  name: string;
  capacity: number;
  hasAudio: boolean;
  hasVideo: boolean;
}

export const filterRooms = async (
  filterRequest: RoomFilterRequest
): Promise<MeetingRoomDTO[]> => {
  const response = await axios.post('/api/reservations/filter', filterRequest);
  return response.data;
};

export const createReservation = async (
  reservationRequest: ReservationRequest
): Promise<ReservationResponse> => {
  const response = await axios.post('/api/reservations', reservationRequest);
  return response.data;
};
```

#### 2. MeetingRoomFilter Component

```vue
<template>
  <div class="filter-panel">
    <h2>Filter Meeting Rooms</h2>
    
    <form @submit.prevent="handleFilter">
      <div class="form-group">
        <label for="capacity">Number of Attendees:</label>
        <input 
          id="capacity"
          v-model.number="filterForm.requiredCapacity"
          type="number"
          min="1"
          required
        />
      </div>
      
      <div class="form-group">
        <label>
          <input 
            v-model="filterForm.requiresAudio"
            type="checkbox"
          />
          Requires Audio Equipment
        </label>
      </div>
      
      <div class="form-group">
        <label>
          <input 
            v-model="filterForm.requiresVideo"
            type="checkbox"
          />
          Requires Video Equipment
        </label>
      </div>
      
      <button type="submit">Search Rooms</button>
    </form>
    
    <div v-if="error" class="error-message">{{ error }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { filterRooms, type RoomFilterRequest } from '@/api/reservations';

const emit = defineEmits<{
  filtered: [rooms: any[]];
}>();

const filterForm = ref<RoomFilterRequest>({
  requiredCapacity: 1,
  requiresAudio: false,
  requiresVideo: false
});

const error = ref<string>('');

const handleFilter = async () => {
  try {
    error.value = '';
    const rooms = await filterRooms(filterForm.value);
    emit('filtered', rooms);
  } catch (err: any) {
    error.value = err.response?.data?.message || 'Failed to filter rooms';
  }
};
</script>
```

#### 3. ReservationForm Component

```vue
<template>
  <div class="reservation-form">
    <h3>Reserve {{ roomName }}</h3>
    
    <form @submit.prevent="handleSubmit">
      <div class="form-group">
        <label for="startTime">Start Time:</label>
        <input 
          id="startTime"
          v-model="reservationForm.startTime"
          type="datetime-local"
          required
        />
      </div>
      
      <div class="form-group">
        <label for="endTime">End Time:</label>
        <input 
          id="endTime"
          v-model="reservationForm.endTime"
          type="datetime-local"
          required
        />
      </div>
      
      <button type="submit">Confirm Reservation</button>
      <button type="button" @click="$emit('cancel')">Cancel</button>
    </form>
    
    <div v-if="error" class="error-message">{{ error }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { createReservation, type ReservationRequest } from '@/api/reservations';

const props = defineProps<{
  roomId: number;
  roomName: string;
  userId: string;
}>();

const emit = defineEmits<{
  success: [response: any];
  cancel: [];
}>();

const reservationForm = ref({
  startTime: '',
  endTime: ''
});

const error = ref<string>('');

const handleSubmit = async () => {
  try {
    error.value = '';
    
    const request: ReservationRequest = {
      roomId: props.roomId,
      userId: props.userId,
      startTime: new Date(reservationForm.value.startTime).toISOString(),
      endTime: new Date(reservationForm.value.endTime).toISOString()
    };
    
    const response = await createReservation(request);
    emit('success', response);
  } catch (err: any) {
    error.value = err.response?.data?.message || 'Failed to create reservation';
  }
};
</script>
```

## Data Models

### Database Schema

#### reservations Table

```sql
CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (room_id) REFERENCES meeting_rooms(id),
    INDEX idx_room_time (room_id, start_time, end_time)
);
```

### Entity Relationships

```mermaid
erDiagram
    MEETING_ROOMS ||--o{ RESERVATIONS : "has"
    
    MEETING_ROOMS {
        bigint id PK
        varchar name
        int capacity
        boolean has_audio
        boolean has_video
    }
    
    RESERVATIONS {
        bigint id PK
        bigint room_id FK
        varchar user_id
        datetime start_time
        datetime end_time
        datetime created_at
    }
```

### Data Flow

1. **Filtering Flow**: User submits filter criteria → Frontend validates input → API receives RoomFilterRequest → Service queries repository with combined criteria → Repository executes JPQL query → Results converted to DTOs → Frontend displays filtered rooms

2. **Reservation Flow**: User selects room and time → Frontend validates time format → API receives ReservationRequest → Service validates business rules (time ordering, future date, room exists) → Repository saves reservation → Response with confirmation details → Frontend displays success message


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Combined Filtering Correctness

*For any* filter request with capacity C and equipment requirements (audio A, video V) where all three values are provided, all returned meeting rooms must have capacity >= C, and if A is true then the room must have audio equipment, and if V is true then the room must have video equipment.

**Validates: Requirements 1.1**

### Property 2: Single Condition Rejection

*For any* filter request where capacity, audio requirement, or video requirement is missing (null), the system must reject the request and return an error message indicating all conditions are required.

**Validates: Requirements 1.2**

### Property 3: Invalid Capacity Rejection

*For any* filter request with capacity <= 0, the system must reject the request and return an error message.

**Validates: Requirements 1.3**

### Property 4: Reservation Creation Success

*For any* valid reservation request (existing room ID, future start time, end time after start time, valid user ID), the system must create a reservation and return a response containing all required fields (reservation ID, room ID, room name, user ID, start time, end time, created timestamp).

**Validates: Requirements 2.1**

### Property 5: Invalid Time Range Rejection

*For any* reservation request where end time is before or equal to start time, the system must reject the request and return an error message.

**Validates: Requirements 2.2**

### Property 6: Past Date Rejection

*For any* reservation request where start time is in the past, the system must reject the request and return an error message.

**Validates: Requirements 2.3**

### Property 7: Non-existent Room Rejection

*For any* reservation request with a room ID that does not exist in the database, the system must reject the request and return an error message.

**Validates: Requirements 2.4**

### Property 8: Reservation Persistence Round-Trip

*For any* successfully created reservation, querying the database for that reservation ID must return a reservation with identical room ID, user ID, start time, and end time values.

**Validates: Requirements 2.6**

### Property 9: Filtered Results Structure

*For any* meeting room returned in filter results, the response must include room ID, room name, capacity, audio equipment availability, and video equipment availability.

**Validates: Requirements 3.1**

### Property 10: Confirmation Data Completeness

*For any* successful reservation, the confirmation response must include room name, start time, end time, and reservation ID.

**Validates: Requirements 4.2**

### Property 11: Required Field Validation

*For any* request (filter or reservation) with one or more required fields missing, the system must reject the request and return an error message.

**Validates: Requirements 5.1**

### Property 12: Error Message Field Identification

*For any* validation failure, the error response must identify which specific field caused the validation error.

**Validates: Requirements 5.3**

## Error Handling

### Error Categories

1. **Validation Errors (400 Bad Request)**
   - Missing required fields
   - Invalid data types
   - Capacity <= 0
   - End time <= start time
   - Start time in the past

2. **Resource Not Found (404 Not Found)**
   - Non-existent room ID

3. **Server Errors (500 Internal Server Error)**
   - Database connection failures
   - Unexpected exceptions

### Error Response Format

All errors follow a consistent JSON structure:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "End time must be after start time",
  "path": "/api/reservations",
  "fieldErrors": [
    {
      "field": "endTime",
      "message": "End time must be after start time"
    }
  ]
}
```

### Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        // Extract field errors from validation
        List<FieldError> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> new FieldError(
                error.getField(), 
                error.getDefaultMessage()
            ))
            .collect(Collectors.toList());
        
        ErrorResponse response = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            "Invalid request parameters",
            ex.getBindingResult().getObjectName(),
            fieldErrors
        );
        
        return ResponseEntity.badRequest().body(response);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex) {
        ErrorResponse response = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            ex.getMessage(),
            null,
            Collections.emptyList()
        );
        
        return ResponseEntity.badRequest().body(response);
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex) {
        ErrorResponse response = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            ex.getMessage(),
            null,
            Collections.emptyList()
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
}
```

## Testing Strategy

### Dual Testing Approach

This feature requires both unit tests and property-based tests to ensure comprehensive correctness validation:

- **Unit tests**: Verify specific examples, edge cases, and integration between components
- **Property tests**: Verify universal properties across all possible inputs

Both testing approaches are complementary and necessary. Unit tests catch concrete bugs in specific scenarios, while property tests verify general correctness across a wide input space.

### Backend Testing

#### Property-Based Testing with jqwik

All correctness properties will be implemented as property-based tests using jqwik with minimum 100 iterations per test.

**Test Configuration:**

```java
@Property(tries = 100)
void propertyTest(@ForAll /* generators */) {
    // Test implementation
}
```

**Property Test Examples:**

```java
// Property 1: Combined Filtering Correctness
@Property(tries = 100)
// Feature: meeting-room-reservation, Property 1: Combined filtering correctness
void filteringReturnsOnlyMatchingRooms(
    @ForAll @IntRange(min = 1, max = 100) int capacity,
    @ForAll boolean requiresAudio,
    @ForAll boolean requiresVideo) {
    
    // Given: A set of meeting rooms with various capacities and equipment
    // When: Filtering with specific criteria (all fields provided)
    // Then: All returned rooms meet capacity AND equipment requirements
}

// Property 2: Single Condition Rejection
@Property(tries = 100)
// Feature: meeting-room-reservation, Property 2: Single condition rejection
void filteringRejectsMissingFields() {
    // Given: Filter requests with one or more null fields
    // When: Attempting to filter
    // Then: System rejects with validation error
}

// Property 8: Reservation Persistence Round-Trip
@Property(tries = 100)
// Feature: meeting-room-reservation, Property 8: Reservation persistence round-trip
void savedReservationCanBeRetrieved(
    @ForAll @LongRange(min = 1) Long roomId,
    @ForAll String userId,
    @ForAll LocalDateTime startTime,
    @ForAll LocalDateTime endTime) {
    
    // Given: Valid reservation data
    // When: Creating and then retrieving a reservation
    // Then: Retrieved data matches original data
}
```

#### Unit Testing with JUnit 5

Unit tests focus on:
- Specific examples demonstrating correct behavior
- Edge cases (empty results, boundary values)
- Integration between controller, service, and repository layers
- Error handling scenarios

**Unit Test Examples:**

```java
@Test
void filterRooms_withNoMatches_returnsEmptyList() {
    // Test edge case: no rooms match criteria
}

@Test
void createReservation_withValidData_returnsConfirmation() {
    // Test specific example of successful reservation
}

@Test
void createReservation_withPastStartTime_throwsException() {
    // Test specific error condition
}
```

### Frontend Testing

#### Property-Based Testing with fast-check

Frontend property tests verify UI behavior and API integration using fast-check with minimum 100 iterations.

**Property Test Examples:**

```typescript
// Property 1: Filter form always sends valid requests with all fields
fc.assert(
  fc.property(
    fc.integer({ min: 1, max: 100 }),
    fc.boolean(),
    fc.boolean(),
    (capacity, audio, video) => {
      // Feature: meeting-room-reservation, Property 1: Combined filtering correctness
      // Given: Random filter inputs (all fields provided)
      // When: Submitting filter form
      // Then: Request structure is valid and includes all required fields
    }
  ),
  { numRuns: 100 }
);

// Property 9: Filtered results always display required fields
fc.assert(
  fc.property(
    fc.array(fc.record({
      id: fc.integer(),
      name: fc.string(),
      capacity: fc.integer(),
      hasAudio: fc.boolean(),
      hasVideo: fc.boolean()
    })),
    (rooms) => {
      // Feature: meeting-room-reservation, Property 9: Filtered results structure
      // Given: Random room data
      // When: Rendering filtered results
      // Then: All required fields are displayed
    }
  ),
  { numRuns: 100 }
);
```

#### Unit Testing with Vitest

Frontend unit tests focus on:
- Component rendering with specific props
- User interaction handling (form submission, button clicks)
- Error message display
- API call integration

**Unit Test Examples:**

```typescript
describe('MeetingRoomFilter', () => {
  it('displays error when capacity is zero', async () => {
    // Test specific validation error
  });
  
  it('emits filtered event with results', async () => {
    // Test specific successful filter
  });
});

describe('ReservationForm', () => {
  it('validates time range before submission', async () => {
    // Test specific validation scenario
  });
});
```

### Test Organization

**Backend:**
- `backend/src/test/java/controller/` - Controller integration tests
- `backend/src/test/java/service/` - Service unit tests
- `backend/src/test/java/property/` - Property-based tests (jqwik)

**Frontend:**
- `frontend/tests/unit/` - Component unit tests
- `frontend/tests/property/` - Property-based tests (fast-check)

### Test Coverage Goals

- All 12 correctness properties implemented as property-based tests
- All error handling paths covered by unit tests
- All API endpoints tested for success and failure cases
- All Vue components tested for rendering and interaction
