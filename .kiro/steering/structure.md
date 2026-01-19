# Project Structure

## Root Organization

```
.kiro/
├── specs/              # Feature specifications and design documents
│   └── meeting-room-display/
│       ├── requirements.md
│       ├── design.md
│       └── tasks.md
└── steering/           # AI assistant guidance and conventions
    ├── product.md
    ├── structure.md
    └── tech.md
```

## Backend Structure (Expected)

```
backend/src/main/java/
├── controller/         # REST API endpoints
│   └── MeetingRoomController.java
├── service/           # Business logic layer
│   ├── MeetingRoomService.java (interface)
│   └── MeetingRoomServiceImpl.java
├── repository/        # Data access layer
│   └── MeetingRoomRepository.java
├── entity/            # JPA entities
│   └── MeetingRoom.java
├── dto/               # Data transfer objects
│   └── MeetingRoomDTO.java
├── exception/         # Custom exceptions
│   └── GlobalExceptionHandler.java
└── config/            # Configuration classes
    └── DataInitializer.java

backend/src/main/resources/
├── application.yml    # Application configuration
└── application.properties

backend/src/test/java/
├── controller/        # Controller tests
├── service/          # Service tests
└── property/         # Property-based tests (jqwik)
```

## Frontend Structure (Expected)

```
frontend/src/
├── api/              # API integration modules
│   └── rooms.ts      # Meeting room API calls
├── components/       # Vue components
│   └── MeetingRoomList.vue
├── composables/      # Reusable composition functions
├── stores/           # Pinia state management
├── assets/           # Static assets
├── router/           # Vue Router configuration
└── App.vue           # Root component

frontend/tests/
├── unit/             # Unit tests
└── property/         # Property-based tests (fast-check)
```

## Key Conventions

### Backend Layer Separation
- **Controllers**: Handle HTTP, validate input, return responses
- **Services**: Implement business logic, manage transactions
- **Repositories**: Data access only, extend Spring Data JPA interfaces
- **Never bypass layers** (e.g., Controller → Repository directly)

### Frontend Module Organization
- **API modules** (`frontend/src/api/`): All HTTP calls encapsulated here
- **Components** (`frontend/src/components/`): Single File Components (SFC), max 200 lines
- **Composables** (`frontend/src/composables/`): Reusable logic extracted from components
- **Stores** (`frontend/src/stores/`): Shared state using Pinia

### Naming Patterns
- **Database tables**: `snake_case` (e.g., `meeting_rooms`)
- **Java classes**: `UpperCamelCase` (e.g., `MeetingRoom`)
- **Java methods/variables**: `lowerCamelCase` (e.g., `findMeetingRoom`)
- **Vue components**: `PascalCase` (e.g., `MeetingRoomList.vue`)
- **TypeScript files**: `camelCase` (e.g., `rooms.ts`)

### Testing Organization
- Backend tests mirror source structure under `backend/src/test/java/`, Property-based tests in separate `property/` subdirectories
- Frontend tests in dedicated `frontend/tests/` directory, Property-based tests in separate `property/` subdirectories
- Each property test must reference its design document property number
