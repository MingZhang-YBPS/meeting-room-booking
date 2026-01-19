# Design Document: Meeting Room Display

## Overview

The Meeting Room Display feature implements a full-stack solution for viewing meeting room information. The system follows a three-tier architecture with clear separation between the presentation layer (Vue 3 frontend), API layer (Spring Boot REST controllers), business logic layer (Spring services), and data access layer (Spring Data JPA repositories).

The feature provides a read-only view of meeting room data, with initial data loaded at system startup. The backend exposes a RESTful API endpoint that returns meeting room information in JSON format, which the frontend consumes and displays in a user-friendly table format.

## Architecture

### System Components

```
┌─────────────────────────────────────────────────────────────┐
│                     Frontend (Vue 3)                        │
│  ┌──────────────────┐         ┌─────────────────────────┐  │
│  │ MeetingRoomList  │────────▶│   API Client (Axios)    │  │
│  │   Component      │         │   /api/rooms.ts         │  │
│  └──────────────────┘         └─────────────────────────┘  │
└────────────────────────────────────┬────────────────────────┘
                                     │ HTTP GET /api/rooms
                                     ▼
┌─────────────────────────────────────────────────────────────┐
│                  Backend (Spring Boot)                      │
│  ┌──────────────────────────────────────────────────────┐  │
│  │          MeetingRoomController                       │  │
│  │  GET /api/rooms → List<MeetingRoomDTO>              │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                     │
│  ┌────────────────────▼─────────────────────────────────┐  │
│  │          MeetingRoomService                          │  │
│  │  getAllRooms() → List<MeetingRoom>                  │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                     │
│  ┌────────────────────▼─────────────────────────────────┐  │
│  │       MeetingRoomRepository (JPA)                    │  │
│  │  findAll() → List<MeetingRoom>                      │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                     │
│  ┌────────────────────▼─────────────────────────────────┐  │
│  │              H2 Database                             │  │
│  │  Table: meeting_rooms                                │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Data Flow

1. **System Initialization**: DataInitializer component runs at startup, populating the database with predefined meeting room records
2. **User Request**: User navigates to the meeting room display page
3. **Frontend Request**: Vue component calls API client to fetch room data
4. **API Processing**: Controller receives request, delegates to service layer
5. **Business Logic**: Service retrieves data from repository
6. **Data Access**: Repository queries database using Spring Data JPA
7. **Response Transformation**: Entity objects converted to DTOs
8. **Frontend Rendering**: Vue component receives JSON data and renders table

## Components and Interfaces

### Backend Components

#### 1. MeetingRoom Entity

JPA entity representing the database table structure.

```java
@Entity
@Table(name = "meeting_rooms")
public class MeetingRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 10)
    private String roomNumber;
    
    @Column(nullable = false)
    private Boolean hasAudioVideo;
    
    @Column(nullable = false)
    @Min(1)
    @Max(1000)
    private Integer capacity;
    
    // Constructors, getters, setters
}
```

#### 2. MeetingRoomDTO

Data transfer object for API responses, decoupling internal entity structure from external API contract.

```java
public class MeetingRoomDTO {
    private String roomNumber;
    private Boolean hasAudioVideo;
    private Integer capacity;
    
    // Constructors, getters, setters
    // Static factory method: fromEntity(MeetingRoom entity)
}
```

#### 3. MeetingRoomRepository

Spring Data JPA repository interface for database operations.

```java
@Repository
public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {
    Optional<MeetingRoom> findByRoomNumber(String roomNumber);
    boolean existsByRoomNumber(String roomNumber);
}
```

#### 4. MeetingRoomService

Service interface defining business operations.

```java
public interface MeetingRoomService {
    List<MeetingRoom> getAllRooms();
    Optional<MeetingRoom> getRoomByNumber(String roomNumber);
}
```

#### 5. MeetingRoomServiceImpl

Service implementation containing business logic.

```java
@Service
@Transactional(readOnly = true)
public class MeetingRoomServiceImpl implements MeetingRoomService {
    private final MeetingRoomRepository repository;
    
    @Override
    public List<MeetingRoom> getAllRooms() {
        return repository.findAll();
    }
    
    @Override
    public Optional<MeetingRoom> getRoomByNumber(String roomNumber) {
        return repository.findByRoomNumber(roomNumber);
    }
}
```

#### 6. MeetingRoomController

REST controller exposing API endpoints.

```java
@RestController
@RequestMapping("/api/rooms")
public class MeetingRoomController {
    private final MeetingRoomService service;
    
    @GetMapping
    public ResponseEntity<List<MeetingRoomDTO>> getAllRooms() {
        List<MeetingRoom> rooms = service.getAllRooms();
        List<MeetingRoomDTO> dtos = rooms.stream()
            .map(MeetingRoomDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}
```

#### 7. DataInitializer

Component that initializes database with predefined meeting room data at startup.

```java
@Component
public class DataInitializer implements CommandLineRunner {
    private final MeetingRoomRepository repository;
    
    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            // Create and save initial meeting room records
            // Room 201: no AV, capacity 5
            // Room 202: no AV, capacity 10
            // Room 203: has AV, capacity 50
            // Room 204: has AV, capacity 10
            // Room 205: has AV, capacity 10
        }
    }
}
```

#### 8. GlobalExceptionHandler

Centralized exception handling for consistent error responses.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        // Log error details
        // Return user-friendly error message
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("An error occurred. Please try again later."));
    }
}
```

### Frontend Components

#### 1. API Client Module (src/api/rooms.ts)

Encapsulates all HTTP communication with the backend.

```typescript
import axios from 'axios';

export interface MeetingRoom {
  roomNumber: string;
  hasAudioVideo: boolean;
  capacity: number;
}

const API_BASE_URL = '/api/rooms';

export const roomsApi = {
  async getAllRooms(): Promise<MeetingRoom[]> {
    const response = await axios.get<MeetingRoom[]>(API_BASE_URL);
    return response.data;
  }
};
```

#### 2. MeetingRoomList Component (src/components/MeetingRoomList.vue)

Vue component responsible for fetching and displaying meeting room data.

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { roomsApi, type MeetingRoom } from '@/api/rooms';

const rooms = ref<MeetingRoom[]>([]);
const loading = ref(false);
const error = ref<string | null>(null);

const fetchRooms = async () => {
  loading.value = true;
  error.value = null;
  try {
    rooms.value = await roomsApi.getAllRooms();
  } catch (err) {
    error.value = 'Failed to load meeting rooms. Please try again later.';
    console.error('Error fetching rooms:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchRooms();
});
</script>

<template>
  <!-- Loading state -->
  <!-- Error state -->
  <!-- Table displaying room data -->
</template>
```

## Data Models

### Database Schema

**Table: meeting_rooms**

| Column         | Type         | Constraints                    | Description                          |
|----------------|--------------|--------------------------------|--------------------------------------|
| id             | BIGINT       | PRIMARY KEY, AUTO_INCREMENT    | Unique identifier                    |
| room_number    | VARCHAR(10)  | NOT NULL, UNIQUE               | Room identifier (e.g., "201")        |
| has_audio_video| BOOLEAN      | NOT NULL                       | Audio/video equipment availability   |
| capacity       | INTEGER      | NOT NULL, CHECK (1-1000)       | Maximum occupancy                    |

### API Response Format

**GET /api/rooms**

Response: HTTP 200 OK
```json
[
  {
    "roomNumber": "201",
    "hasAudioVideo": false,
    "capacity": 5
  },
  {
    "roomNumber": "202",
    "hasAudioVideo": false,
    "capacity": 10
  },
  {
    "roomNumber": "203",
    "hasAudioVideo": true,
    "capacity": 50
  },
  {
    "roomNumber": "204",
    "hasAudioVideo": true,
    "capacity": 10
  },
  {
    "roomNumber": "205",
    "hasAudioVideo": true,
    "capacity": 10
  }
]
```

**Error Response Format**

Response: HTTP 500 Internal Server Error
```json
{
  "message": "An error occurred. Please try again later.",
  "timestamp": "2024-01-15T10:30:00Z"
}
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Complete Data Retrieval

*For any* database state containing meeting rooms, calling the retrieval service should return all stored meeting rooms without omission.

**Validates: Requirements 1.1**

### Property 2: API Response Completeness

*For any* meeting room returned by the API, the JSON response should include all required fields: roomNumber, hasAudioVideo, and capacity.

**Validates: Requirements 1.2, 1.3, 1.4, 4.4**

### Property 3: Data Persistence Round-Trip

*For any* valid meeting room object with room number, audio/video status, and capacity, saving it to the database and then retrieving it should return an equivalent object with all attributes preserved.

**Validates: Requirements 2.3, 2.4**

### Property 4: Room Number Uniqueness

*For any* two meeting room records with the same room number, attempting to save both to the database should result in the second save operation failing with a constraint violation.

**Validates: Requirements 2.5**

### Property 5: API Success Response Format

*For any* successful API call to GET /api/rooms, the response should have HTTP status 200 and return valid JSON data.

**Validates: Requirements 4.2, 4.3**

### Property 6: Invalid Room Number Rejection

*For any* meeting room with a null or empty room number, attempting to save it should result in a validation error.

**Validates: Requirements 5.1**

### Property 7: Capacity Boundary Validation

*For any* meeting room with capacity outside the range [1, 1000], attempting to save it should result in a validation error.

**Validates: Requirements 5.2, 5.3**

### Property 8: Boolean AV Status Enforcement

*For any* meeting room object, the hasAudioVideo field should be explicitly set to either true or false (not null).

**Validates: Requirements 5.5**

### Property 9: Error Message Presence

*For any* validation error or system error, the error response should contain a non-empty message field.

**Validates: Requirements 5.4, 6.5**

### Property 10: Frontend Capacity Display Format

*For any* meeting room displayed in the frontend, the capacity should be rendered with unit text (e.g., "people" or "persons").

**Validates: Requirements 6.3**

### Property 11: Error Logging Behavior

*For any* exception that occurs during data retrieval, the system should create a log entry containing error details.

**Validates: Requirements 7.2**

### Property 12: Internal Error Detail Concealment

*For any* error response sent to the frontend, the message should not contain stack traces, SQL queries, or internal implementation details.

**Validates: Requirements 7.3**

### Property 13: Application Stability Under Errors

*For any* error that occurs during API operations, the application should remain responsive and not terminate abnormally.

**Validates: Requirements 7.5**

## Error Handling

### Backend Error Handling Strategy

**Validation Errors**:
- Use Jakarta Validation annotations (@NotNull, @Min, @Max) on entity fields
- Spring Boot automatically returns HTTP 400 Bad Request for validation failures
- GlobalExceptionHandler catches MethodArgumentNotValidException and formats response

**Database Errors**:
- DataIntegrityViolationException for unique constraint violations (duplicate room numbers)
- Return HTTP 409 Conflict with descriptive message
- Log full exception details for debugging

**Service Layer Errors**:
- Catch and wrap unexpected exceptions
- Return HTTP 500 Internal Server Error
- Log error with request context
- Return generic user-friendly message

**Error Response Structure**:
```java
public class ErrorResponse {
    private String message;
    private LocalDateTime timestamp;
    private String path;
    
    // Constructor, getters
}
```

### Frontend Error Handling Strategy

**API Call Failures**:
- Wrap all API calls in try-catch blocks
- Set error state variable with user-friendly message
- Display error message in UI with retry option
- Log detailed error to console for debugging

**Loading States**:
- Set loading flag before API call
- Clear loading flag in finally block
- Show loading spinner during data fetch
- Disable user interactions during loading

**Error Display**:
- Use Tailwind CSS for error message styling
- Show error banner at top of component
- Include actionable guidance (e.g., "Please try again")
- Provide retry button for transient errors

## Testing Strategy

### Dual Testing Approach

This feature requires both unit tests and property-based tests for comprehensive coverage:

- **Unit tests**: Verify specific examples, edge cases, and error conditions
- **Property tests**: Verify universal properties across all inputs

Both testing approaches are complementary and necessary. Unit tests catch concrete bugs with specific scenarios, while property tests verify general correctness across a wide range of inputs.

### Backend Testing

**Testing Framework**: JUnit 5 for unit tests, jqwik for property-based tests

**Unit Test Coverage**:
- DataInitializer: Verify initial data creation (Requirements 3.1-3.6)
- Controller: Test endpoint mapping and response structure
- Service: Test business logic with mock repository
- Repository: Test database queries with H2 in-memory database
- Error scenarios: API unavailable, invalid data, constraint violations

**Property-Based Test Coverage**:
- Each correctness property (Properties 1-13) implemented as a jqwik test
- Minimum 100 iterations per property test
- Custom generators for MeetingRoom objects with valid/invalid data
- Tag format: `@Tag("Feature: meeting-room-display, Property N: [property text]")`

**Example Property Test Structure**:
```java
@Property
@Tag("Feature: meeting-room-display, Property 2: API Response Completeness")
void apiResponseContainsAllRequiredFields(@ForAll("validMeetingRooms") MeetingRoom room) {
    MeetingRoomDTO dto = MeetingRoomDTO.fromEntity(room);
    assertThat(dto.getRoomNumber()).isNotNull();
    assertThat(dto.getHasAudioVideo()).isNotNull();
    assertThat(dto.getCapacity()).isNotNull();
}

@Provide
Arbitrary<MeetingRoom> validMeetingRooms() {
    return Combinators.combine(
        Arbitraries.strings().alpha().ofLength(3),
        Arbitraries.of(true, false),
        Arbitraries.integers().between(1, 1000)
    ).as((roomNum, hasAV, cap) -> new MeetingRoom(roomNum, hasAV, cap));
}
```

### Frontend Testing

**Testing Framework**: Vitest for unit tests, fast-check for property-based tests

**Unit Test Coverage**:
- API client: Test HTTP calls with mocked axios
- Component: Test rendering, loading states, error states
- User interactions: Test data display and error recovery
- Edge cases: Empty room list, network failures

**Property-Based Test Coverage**:
- Property 10: Capacity display format
- Property 12: Error message sanitization
- Minimum 100 iterations per property test
- Tag format: `// Feature: meeting-room-display, Property N: [property text]`

**Example Property Test Structure**:
```typescript
import fc from 'fast-check';
import { describe, it, expect } from 'vitest';

describe('Feature: meeting-room-display, Property 10: Capacity Display Format', () => {
  it('should display capacity with unit text', () => {
    fc.assert(
      fc.property(
        fc.integer({ min: 1, max: 1000 }),
        (capacity) => {
          const displayText = formatCapacity(capacity);
          expect(displayText).toMatch(/\d+\s+(people|persons)/i);
        }
      ),
      { numRuns: 100 }
    );
  });
});
```

### Integration Testing

**Backend Integration Tests**:
- Test full request-response cycle with @SpringBootTest
- Use TestRestTemplate to call actual endpoints
- Verify database state after operations
- Test error handling end-to-end

**Frontend Integration Tests**:
- Test component with real API client (mocked backend)
- Verify data flow from API call to UI rendering
- Test error recovery workflows

### Test Execution

**Backend**:
```bash
# Run all tests
mvn test

# Run only unit tests
mvn test -Dgroups="unit"

# Run only property tests
mvn test -Dgroups="property"
```

**Frontend**:
```bash
# Run all tests
npm run test

# Run tests in watch mode
npm run test:watch

# Run with coverage
npm run test:coverage
```

### Test Data Management

**Backend**:
- Use H2 in-memory database for tests
- Reset database state between tests with @DirtiesContext
- Use @Sql annotations to load test data
- Create test data builders for complex objects

**Frontend**:
- Mock API responses with predefined data
- Use factories to generate test meeting room objects
- Reset component state between tests
