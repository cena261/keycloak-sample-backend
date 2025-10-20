# Keycloak Sample Backend

A Spring Boot application demonstrating integration with Keycloak for authentication and authorization, featuring user registration, profile management, and OAuth2 resource server configuration.

## Tech Stack

- **Java**: 21
- **Spring Boot**: 3.2.5
- **Spring Security**: OAuth2 Resource Server
- **Spring Cloud OpenFeign**: For Keycloak Admin API integration
- **PostgreSQL**: Database
- **Lombok**: Reduce boilerplate code
- **MapStruct**: Object mapping
- **Maven**: Build tool

## Features

- User registration with Keycloak integration
- JWT-based authentication via Keycloak
- Role-based access control (RBAC)
- Profile management
- Custom JWT authorities converter
- Global exception handling
- CORS configuration

## Architecture

The application follows a layered architecture:

```
├── controller/       # REST API endpoints
├── service/          # Business logic
├── repository/       # Data access layer & Feign clients
├── entity/           # JPA entities
├── dto/              # Data transfer objects
├── mapper/           # MapStruct mappers
├── configuration/    # Security and application config
└── exception/        # Exception handling
```

## Prerequisites

- Java 21
- Maven 3.6+
- PostgreSQL database
- Keycloak server running on port 8181

## Configuration

The application requires the following environment variables (or use defaults):

| Variable | Default | Description |
|----------|---------|-------------|
| `POSTGRES_PORT` | 5432 | PostgreSQL port |
| `POSTGRES_DB` | keycloak | Database name |
| `POSTGRES_USER` | keycloak | Database username |
| `POSTGRES_PASSWORD` | keycloak | Database password |

### Application Configuration

Key configurations in `application.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/keycloak
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8181/realms/cena

idp:
  url: http://localhost:8181
  client-id: cena_app
  client-secret: xlLy8mRRaGGDM4EmXMJmYxmM2uqEDbod (ofc keep your secret in .env file, this is a demo so ...)
```

## API Endpoints

### Public Endpoints

#### Register User
```http
POST /register
Content-Type: application/json

{
  "username": "string (min 4 chars)",
  "password": "string (min 6 chars)",
  "email": "string",
  "firstName": "string",
  "lastName": "string",
  "dob": "YYYY-MM-DD"
}
```

### Protected Endpoints (Require Authentication)

#### Get My Profile
```http
GET /my-profile
Authorization: Bearer <token>
```

#### Get All Profiles (Admin Only)
```http
GET /profiles
Authorization: Bearer <token>
```
Requires `ADMIN` role.

## Setup Instructions

### 1. Start Keycloak

Ensure Keycloak is running on `http://localhost:8181` with:
- Realm: `cena`
- Client: `cena_app`
- Client secret configured

### 2. Setup Database

Create a PostgreSQL database:
```sql
CREATE DATABASE keycloak;
```

The application will automatically create the required schema and tables on startup.

### 3. Build the Application

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR:
```bash
java -jar target/keycloak-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`.

## How It Works

### Registration Flow

1. User submits registration request to `/register`
2. Application exchanges client credentials with Keycloak for admin token
3. Creates user in Keycloak via Admin API
4. Extracts Keycloak user ID from response
5. Saves user profile in local database with Keycloak user ID reference
6. Returns profile response

### Authentication Flow

1. User authenticates with Keycloak and receives JWT token
2. Client sends JWT token in Authorization header
3. Spring Security validates token against Keycloak issuer
4. Custom authorities converter extracts roles from JWT
5. Protected endpoints verify authentication and authorization

## Security Configuration

- **Public Endpoints**: `/register`
- **Protected Endpoints**: All others require valid JWT
- **Role-based Access**: `@PreAuthorize` annotations on service methods
- **Custom JWT Converter**: Extracts roles from Keycloak token claims
- **CSRF**: Disabled (stateless REST API)

## Database Schema

### Profile Table
```sql
CREATE TABLE app.profile (
    profile_id UUID PRIMARY KEY,
    user_id VARCHAR(255),      -- Keycloak user ID
    username VARCHAR(255),
    email VARCHAR(255),
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    dob DATE
);
```

## Code Quality Tools

- **Spotless**: Code formatting
- **JaCoCo**: Code coverage reporting
- **MapStruct**: Compile-time object mapping

## Development

### Running Tests
```bash
mvn test
```

### Code Coverage
```bash
mvn clean test jacoco:report
```
Report available at: `target/site/jacoco/index.html`

### Code Formatting
```bash
mvn spotless:apply
```

## Exception Handling

The application includes:
- Global exception handler for consistent error responses
- Custom `AppException` for application-specific errors
- Error code enumeration
- Keycloak-specific error normalization

## Integration with Keycloak

The application uses OpenFeign client (`IdentityClient`) to interact with Keycloak:

- **Token Exchange**: Get admin access token using client credentials
- **User Creation**: Create users in Keycloak realm via Admin API

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Verify PostgreSQL is running
   - Check database credentials in application.yml

2. **Keycloak Connection Failed**
   - Ensure Keycloak server is running on port 8181
   - Verify realm name is `cena`
   - Check client ID and secret

3. **JWT Validation Failed**
   - Verify JWT issuer URI matches Keycloak realm
   - Check token expiration
   - Ensure correct realm configuration

## License

This is a demo project for learning Keycloak integration with Spring Boot.

## Additional Resources

- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [Spring Security OAuth2](https://spring.io/guides/tutorials/spring-boot-oauth2/)
- [Spring Cloud OpenFeign](https://spring.io/projects/spring-cloud-openfeign)
