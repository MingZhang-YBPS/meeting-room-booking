# Technology Stack

## Backend

- **Language**: Java 17
- **Framework**: Spring Boot 3.x
- **Data Access**: Spring Data JPA
- **Database**: Amazon RDS for MySQL for production environment, H2 for development environment
- **Code Simplification**: Lombok
- **Validation**: Jakarta Validation API
- **Build Tool**: Maven (expected)

## Frontend

- **Framework**: Vue 3 with Composition API
- **Build Tool**: Vite
- **HTTP Client**: Axios
- **Styling**: Tailwind CSS (primary), Element Plus (optional)
- **State Management**: Pinia for complex state, reactive/ref for simple cases

## Testing

### Backend Testing
- **Unit Testing**: JUnit 5
- **Property-Based Testing**: jqwik
- **Test Configuration**: Minimum 100 iterations per property test

### Frontend Testing
- **Test Framework**: Vitest
- **Property-Based Testing**: fast-check
- **Test Configuration**: Minimum 100 iterations per property test

## Common Commands

### Backend (Maven)
```bash
# Build the project
mvn clean install

# Run tests
mvn test

# Run the application
mvn spring-boot:run

# Package for deployment
mvn package
```

### Frontend (npm/Vite)
```bash
# Install dependencies
npm install

# Run development server
npm run dev

# Build for production
npm run build

# Run tests
npm run test

# Run tests in watch mode
npm run test:watch
```

## Architecture

Three-tier architecture with clear separation of concerns:
- **Presentation Layer**: Vue 3 components with Tailwind CSS
- **API Layer**: RESTful endpoints via Spring Boot controllers
- **Business Logic Layer**: Spring services with transaction management
- **Data Access Layer**: Spring Data JPA repositories
- **Database Layer**: MySQL on Amazon RDS for production, H2 for development

## Development Principles

- RESTful API design with proper HTTP methods and status codes
- Property-based testing for comprehensive correctness validation
- Dual testing approach: unit tests for specific cases, property tests for universal properties
- Centralized error handling with consistent JSON error responses
- Input validation at all entry points
