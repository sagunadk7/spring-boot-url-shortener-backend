# Spring Boot URL Shortener Backend

A stateless REST API for creating, listing, redirecting, and deleting short URLs. It uses JWT authentication, PostgreSQL for persistence, and Redis for short-link caching.

## Features

- User registration and login
- JWT-based authentication
- Base62 short-code generation
- Short URL creation and deletion
- Paginated retrieval of a user's URLs
- HTTP redirect from a short code to the original URL
- Redis caching with a five-minute cache TTL
- Automatic URL expiration after seven days
- BCrypt password hashing
- Request validation and centralized exception handling

## Technology Stack

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Security
- Spring Data JPA
- Spring Data Redis
- PostgreSQL
- Redis
- JJWT
- Maven
- Lombok

## Prerequisites

- JDK 21 or newer
- PostgreSQL
- Redis
- Maven Wrapper is included, so a separate Maven installation is not required

## Configuration

The application reads configuration from environment variables and optionally imports a local `.env.properties` file.

Create a `.env.properties` file in the project root:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/url_shortener
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_DATABASE=0

JWT_SECRET_KEY=replace-with-a-long-random-secret-key
JWT_ACCESS_TOKEN_EXPIRATION=3600000
```

`JWT_ACCESS_TOKEN_EXPIRATION` is expressed in milliseconds. The JWT secret must be at least 32 bytes for HMAC SHA-256.

You can export the same values as shell environment variables instead of using `.env.properties`. The `.env.properties` file is ignored by Git.

## Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE url_shortener;
```

Spring Data JPA uses `ddl-auto=update`, so the application creates or updates the database tables on startup.

## Running Redis

Start Redis locally with:

```bash
redis-server
```

## Running the Application

Linux or macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```bash
mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080` by default.

## Running Tests

```bash
./mvnw test
```

## API Endpoints

### Register a User

```http
POST /api/v1/user/create
Content-Type: application/json
```

```json
{
  "username": "jane_doe",
  "firstName": "Jane",
  "middleName": "",
  "lastName": "Doe",
  "email": "jane@example.com",
  "password": "securePassword123"
}
```

### Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

The `usernameOrEmail` field accepts either a username or an email address.

```json
{
  "usernameOrEmail": "jane_doe",
  "password": "securePassword123"
}
```

The response contains a JWT access token:

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 3600000,
  "user": {}
}
```

Send the token as a bearer token for protected endpoints:

```http
Authorization: Bearer <jwt>
```

### Create a Short URL

```http
POST /api/v1/shorturl
Authorization: Bearer <jwt>
Content-Type: application/json
```

```json
{
  "longUrl": "https://example.com/articles/a-long-url"
}
```

The response includes the generated short code, short URL, original URL, creation time, and expiration time.

### List Your Short URLs

```http
GET /api/v1/shorturl?pageNo=1&pageSize=10
Authorization: Bearer <jwt>
```

- `pageNo` starts at `1`
- `pageSize` defaults to `5` when it is `0` or negative
- Results are ordered by creation date in descending order

### Redirect to the Original URL

```http
GET /{shortCode}
```

A successful redirect returns HTTP `302 Found`. Missing codes return `404 Not Found`, and expired codes return `410 Gone`.

### Delete a Short URL

```http
DELETE /api/v1/shorturl/{shortCode}
Authorization: Bearer <jwt>
```

A successful delete returns HTTP `204 No Content`. Only the URL owner can delete it.

## Project Structure

```text
src/
├── main/
│   ├── java/com/sagun/url_shortener/
│   │   ├── config/          # Security and JPA configuration
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Request and response models
│   │   ├── entity/          # JPA entities
│   │   ├── filter/          # JWT request filter
│   │   ├── Repository/      # Spring Data repositories
│   │   ├── service/         # Application and cache services
│   │   └── utils/           # JWT and short-code utilities
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/sagun/url_shortener/
```

## Building

Create an executable JAR:

```bash
./mvnw clean package
```

Run the packaged application:

```bash
java -jar target/url-shortener-0.0.1-SNAPSHOT.jar
```
