# FixFlow – Smart Maintenance and Complaint Management Platform

FixFlow is a microservices-based maintenance and complaint management platform. The repository currently contains two independently runnable Spring Boot services:

- **Identity Service** – registration, authentication, JWT issuance, and user management
- **Complaint Service** – complaint creation, querying, updates, status transitions, filtering, and soft deletion

## Implementation Status

| Area | Status | Repository evidence |
|---|---|---|
| Identity and JWT authentication | Implemented | [`identity-service`](./identity-service) |
| User CRUD and pagination | Implemented | [`UserController.java`](./identity-service/src/main/java/com/fixflow/identity/controller/UserController.java) |
| Complaint CRUD and filtering | Implemented | [`ComplaintController.java`](./complaint-service/src/main/java/com/fixflow/complaint/controller/ComplaintController.java) |
| Role-based complaint access | Implemented | [`ComplaintServiceImpl.java`](./complaint-service/src/main/java/com/fixflow/complaint/service/impl/ComplaintServiceImpl.java) |
| API Gateway | Planned in architecture docs | [`architecture.md`](./docs/architecture.md) |
| Technician, work-order, notification, and reporting services | Planned in architecture docs | [`requirements.md`](./docs/requirements.md) |
| React frontend | Not present in this repository | — |
| Kafka integration | Planned in architecture docs | [`architecture.md`](./docs/architecture.md) |

The architecture and API documents describe the broader product roadmap. Use the implemented code and tables below as the source of truth for the current repository.

## Technology Stack

- Java 21
- Spring Boot 4.1.2
- Spring Data JPA / Hibernate
- Spring Security
- JJWT 0.12.6
- MySQL 8+
- Maven Wrapper
- H2 for test databases
- JUnit and Spring Boot Test
- Lombok

References:

- [Identity Maven configuration](./identity-service/pom.xml)
- [Complaint Maven configuration](./complaint-service/pom.xml)
- [Technology stack in architecture documentation](./docs/architecture.md)

## Repository Structure

```text
fixflow-maintenance-platform/
├── identity-service/
│   ├── src/main/java/com/fixflow/identity/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── enums/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── src/test/java/com/fixflow/identity/
├── complaint-service/
│   └── src/main/java/com/fixflow/complaint/
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── entity/
│       ├── enums/
│       ├── exception/
│       ├── repository/
│       ├── security/
│       └── service/
└── docs/
    ├── requirements.md
    ├── architecture.md
    ├── database-design.md
    └── api-documentation.md
```

## System Overview

```text
Client
  │ Authorization: Bearer <JWT>
  ▼
Identity Service (:8081) ──► fixflow_identity_db
  │ login/register
  │ JWT_SECRET + JWT_EXPIRATION
  ▼
Complaint Service (:8082) ──► fixflow_complaints
```

Both services validate the same JWT secret and use stateless Spring Security configurations. The complaint service authenticates the JWT, extracts the user ID and roles, and enforces ownership and role rules in the service layer.

- [Identity security configuration](./identity-service/src/main/java/com/fixflow/identity/config/SecurityConfig.java)
- [Identity JWT filter](./identity-service/src/main/java/com/fixflow/identity/security/JwtAuthenticationFilter.java)
- [Identity JWT service](./identity-service/src/main/java/com/fixflow/identity/security/JwtService.java)
- [Complaint security configuration](./complaint-service/src/main/java/com/fixflow/complaint/config/SecurityConfig.java)
- [Complaint JWT filter](./complaint-service/src/main/java/com/fixflow/complaint/security/JwtAuthenticationFilter.java)
- [Complaint JWT service](./complaint-service/src/main/java/com/fixflow/complaint/security/JwtService.java)
- [Architecture document](./docs/architecture.md)

## Implemented Features

### Identity Service

- Registers users with a normalized email address and a BCrypt-hashed password
- Automatically assigns the `CUSTOMER` role to new registrations
- Authenticates users and returns a signed JWT and user details
- Supports paginated user retrieval
- Supports user lookup, update, and deletion
- Enforces stateless JWT authentication

Core references:

- [AuthController](./identity-service/src/main/java/com/fixflow/identity/controller/AuthController.java)
- [UserController](./identity-service/src/main/java/com/fixflow/identity/controller/UserController.java)
- [AuthServiceImpl](./identity-service/src/main/java/com/fixflow/identity/service/impl/AuthServiceImpl.java)
- [UserServiceImpl](./identity-service/src/main/java/com/fixflow/identity/service/impl/UserServiceImpl.java)
- [User entity](./identity-service/src/main/java/com/fixflow/identity/entity/User.java)
- [Role entity](./identity-service/src/main/java/com/fixflow/identity/entity/Role.java)
- [RoleName enum](./identity-service/src/main/java/com/fixflow/identity/enums/RoleName.java)
- [Password configuration](./identity-service/src/main/java/com/fixflow/identity/config/PasswordConfig.java)

Supported roles:

- `ADMIN`
- `MANAGER`
- `CUSTOMER`
- `TECHNICIAN`

### Complaint Service

- Creates complaint references such as `FF-123456`
- Stores title, description, category, priority, location, reporter, and timestamps
- Lists complaints with status, category, and priority filters
- Lists the current user's complaints
- Supports lookup by complaint ID or reference number
- Updates complaint details and status
- Soft-deletes eligible complaints
- Enforces role-based and ownership rules
- Validates status transitions
- Paginates results with a maximum page size of 100

Core references:

- [ComplaintController](./complaint-service/src/main/java/com/fixflow/complaint/controller/ComplaintController.java)
- [ComplaintServiceImpl](./complaint-service/src/main/java/com/fixflow/complaint/service/impl/ComplaintServiceImpl.java)
- [Complaint entity](./complaint-service/src/main/java/com/fixflow/complaint/entity/Complaint.java)
- [ComplaintRepository](./complaint-service/src/main/java/com/fixflow/complaint/repository/ComplaintRepository.java)
- [AuthenticatedUser](./complaint-service/src/main/java/com/fixflow/complaint/security/AuthenticatedUser.java)
- [AuthenticatedUserProvider](./complaint-service/src/main/java/com/fixflow/complaint/security/AuthenticatedUserProvider.java)
- [Complaint status enum](./complaint-service/src/main/java/com/fixflow/complaint/enums/ComplaintStatus.java)
- [Complaint category enum](./complaint-service/src/main/java/com/fixflow/complaint/enums/ComplaintCategory.java)
- [Complaint priority enum](./complaint-service/src/main/java/com/fixflow/complaint/enums/ComplaintPriority.java)

Complaint statuses:

- `OPEN`
- `IN_PROGRESS`
- `RESOLVED`
- `CLOSED`
- `REJECTED`

Complaint categories:

- `ELECTRICAL`
- `PLUMBING`
- `HVAC`
- `STRUCTURAL`
- `IT`
- `OTHER`

Complaint priorities:

- `LOW`
- `MEDIUM`
- `HIGH`
- `CRITICAL`

## API Endpoints

### Identity Service – port 8081

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Register a user and assign the `CUSTOMER` role |
| `POST` | `/api/v1/auth/login` | Authenticate and return a JWT |
| `GET` | `/api/v1/users/{id}` | Get a user |
| `GET` | `/api/v1/users?page=0&size=10` | List users with pagination |
| `PUT` | `/api/v1/users/{id}` | Update a user |
| `DELETE` | `/api/v1/users/{id}` | Delete a user |

Code reference: [AuthController](./identity-service/src/main/java/com/fixflow/identity/controller/AuthController.java) and [UserController](./identity-service/src/main/java/com/fixflow/identity/controller/UserController.java).

### Complaint Service – port 8082

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/complaints` | Create a complaint |
| `GET` | `/api/v1/complaints/my` | List the authenticated user's complaints |
| `GET` | `/api/v1/complaints/reference/{referenceNumber}` | Find a complaint by reference |
| `GET` | `/api/v1/complaints/{id}` | Find a complaint by ID |
| `GET` | `/api/v1/complaints` | Filter and paginate complaints |
| `PATCH` | `/api/v1/complaints/{id}` | Update complaint details |
| `PATCH` | `/api/v1/complaints/{id}/status` | Update complaint status |
| `DELETE` | `/api/v1/complaints/{id}` | Soft-delete a complaint |

Code reference: [ComplaintController](./complaint-service/src/main/java/com/fixflow/complaint/controller/ComplaintController.java).

Every protected request should include:

```http
Authorization: Bearer <jwt-token>
```

Complaint list filters include `page`, `size`, `status`, `category`, and `priority`. The API documentation also includes planned endpoints that are not implemented by this repository.

- [Implemented API documentation](./docs/api-documentation.md)
- [Request and response DTO package](./complaint-service/src/main/java/com/fixflow/complaint/dto)
- [Request and response DTO package](./identity-service/src/main/java/com/fixflow/identity/dto)

## Local Setup

### Prerequisites

- JDK 21
- Maven 3.9+ or the included Maven Wrapper
- MySQL 8+
- A shell with environment variable support

### Database Setup

Create separate databases for the services:

```sql
CREATE DATABASE fixflow_identity_db;
CREATE DATABASE fixflow_complaints;
```

The JPA `ddl-auto=update` setting creates or updates tables during local startup.

### Environment Variables

Set the variables once in each terminal, or use a shared environment file/secret store:

```bash
export DB_USERNAME="fixflow"
export DB_PASSWORD="your_database_password"
export JWT_SECRET="replace-with-a-long-random-secret-used-by-both-services"
export JWT_EXPIRATION="86400000"
```

`JWT_EXPIRATION` defaults to `86400000` milliseconds (24 hours). The JWT secret must be the same in both services.

References:

- [Identity service configuration](./identity-service/src/main/resources/application.properties)
- [Complaint service configuration](./complaint-service/src/main/resources/application.properties)

## Running the Services

Start the identity service:

```bash
cd identity-service
./mvnw spring-boot:run
```

Start the complaint service in a second terminal:

```bash
cd complaint-service
./mvnw spring-boot:run
```

Service ports:

- Identity: `http://localhost:8081`
- Complaint: `http://localhost:8082`

### Example: Register and Login

```bash
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "firstName": "Alex",
    "lastName": "Customer",
    "email": "alex@example.com",
    "password": "SecurePassword123",
    "phoneNumber": "+1-555-0100"
  }'

curl -X POST http://localhost:8081/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "alex@example.com",
    "password": "SecurePassword123"
  }'
```

Use the returned JWT with complaint requests:

```bash
curl -X POST http://localhost:8082/api/v1/complaints \
  -H 'Authorization: Bearer <jwt-token>' \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Leaking kitchen pipe",
    "description": "There is a continuous leak below the kitchen sink.",
    "category": "PLUMBING",
    "priority": "HIGH",
    "location": "Building A, Floor 2"
  }'
```

## Testing

Run the identity service test suite:

```bash
cd identity-service
./mvnw test
```

Run the complaint service tests:

```bash
cd complaint-service
./mvnw test
```

The identity service contains unit and integration tests for authentication, user registration and pagination, JWT handling, security entry points, and user details.

- [Identity test sources](./identity-service/src/test/java/com/fixflow/identity)
- [Identity test configuration](./identity-service/src/test/resources/application.properties)

The complaint service currently does not contain a `src/test` directory in this revision.

## Documentation

- [Requirements specification](./docs/requirements.md)
- [System architecture](./docs/architecture.md)
- [Database design](./docs/database-design.md)
- [API documentation](./docs/api-documentation.md)

## Complete Code Reference

### Identity Service

| Component | Source |
|---|---|
| Application | [`IdentityServiceApplication.java`](./identity-service/src/main/java/com/fixflow/identity/IdentityServiceApplication.java) |
| Auth API | [`AuthController.java`](./identity-service/src/main/java/com/fixflow/identity/controller/AuthController.java) |
| User API | [`UserController.java`](./identity-service/src/main/java/com/fixflow/identity/controller/UserController.java) |
| Auth implementation | [`AuthServiceImpl.java`](./identity-service/src/main/java/com/fixflow/identity/service/impl/AuthServiceImpl.java) |
| User implementation | [`UserServiceImpl.java`](./identity-service/src/main/java/com/fixflow/identity/service/impl/UserServiceImpl.java) |
| User entity | [`User.java`](./identity-service/src/main/java/com/fixflow/identity/entity/User.java) |
| Role entity | [`Role.java`](./identity-service/src/main/java/com/fixflow/identity/entity/Role.java) |
| Role values | [`RoleName.java`](./identity-service/src/main/java/com/fixflow/identity/enums/RoleName.java) |
| User repository | [`UserRepository.java`](./identity-service/src/main/java/com/fixflow/identity/repository/UserRepository.java) |
| Role repository | [`RoleRepository.java`](./identity-service/src/main/java/com/fixflow/identity/repository/RoleRepository.java) |
| Security configuration | [`SecurityConfig.java`](./identity-service/src/main/java/com/fixflow/identity/config/SecurityConfig.java) |
| JWT filter | [`JwtAuthenticationFilter.java`](./identity-service/src/main/java/com/fixflow/identity/security/JwtAuthenticationFilter.java) |
| JWT service | [`JwtService.java`](./identity-service/src/main/java/com/fixflow/identity/security/JwtService.java) |
| Service configuration | [`application.properties`](./identity-service/src/main/resources/application.properties) |
| Maven configuration | [`pom.xml`](./identity-service/pom.xml) |

### Complaint Service

| Component | Source |
|---|---|
| Application | [`ComplaintServiceApplication.java`](./complaint-service/src/main/java/com/fixflow/complaint/ComplaintServiceApplication.java) |
| Complaint API | [`ComplaintController.java`](./complaint-service/src/main/java/com/fixflow/complaint/controller/ComplaintController.java) |
| Complaint implementation | [`ComplaintServiceImpl.java`](./complaint-service/src/main/java/com/fixflow/complaint/service/impl/ComplaintServiceImpl.java) |
| Complaint entity | [`Complaint.java`](./complaint-service/src/main/java/com/fixflow/complaint/entity/Complaint.java) |
| Complaint repository | [`ComplaintRepository.java`](./complaint-service/src/main/java/com/fixflow/complaint/repository/ComplaintRepository.java) |
| Security configuration | [`SecurityConfig.java`](./complaint-service/src/main/java/com/fixflow/complaint/config/SecurityConfig.java) |
| JWT filter | [`JwtAuthenticationFilter.java`](./complaint-service/src/main/java/com/fixflow/complaint/security/JwtAuthenticationFilter.java) |
| JWT service | [`JwtService.java`](./complaint-service/src/main/java/com/fixflow/complaint/security/JwtService.java) |
| Authenticated user | [`AuthenticatedUser.java`](./complaint-service/src/main/java/com/fixflow/complaint/security/AuthenticatedUser.java) |
| Authenticated user provider | [`AuthenticatedUserProvider.java`](./complaint-service/src/main/java/com/fixflow/complaint/security/AuthenticatedUserProvider.java) |
| Status values | [`ComplaintStatus.java`](./complaint-service/src/main/java/com/fixflow/complaint/enums/ComplaintStatus.java) |
| Category values | [`ComplaintCategory.java`](./complaint-service/src/main/java/com/fixflow/complaint/enums/ComplaintCategory.java) |
| Priority values | [`ComplaintPriority.java`](./complaint-service/src/main/java/com/fixflow/complaint/enums/ComplaintPriority.java) |
| Service configuration | [`application.properties`](./complaint-service/src/main/resources/application.properties) |
| Maven configuration | [`pom.xml`](./complaint-service/pom.xml) |

## License

No license file is currently included in the repository.
