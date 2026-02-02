# Secure Task Management System (Spring Boot + JWT)

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Web
- Spring Security (JWT)
- Spring Data JPA
- MySQL
- Maven
- Lombok
- Springdoc OpenAPI

## Project Structure
```
com.taskmanager
 ├── controller
 ├── service
 ├── repository
 ├── entity
 ├── dto
 ├── security
 ├── exception
 └── config
```

## How to Run
1. Ensure Java 17 and Maven are installed.
2. Create the database (optional if `ddl-auto=update` is used):
   - Run `schema.sql` in MySQL.
3. Update DB credentials and JWT secret in `src/main/resources/application.properties`.
4. Start the application:

```bash
mvn spring-boot:run
```

App runs on `http://localhost:8080`.

## Swagger OpenAPI
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## API Endpoints
### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`

### Tasks (JWT required)
- `POST /api/tasks`
- `GET /api/tasks?page=0&size=10&sort=createdAt,desc`
- `GET /api/tasks/{id}`
- `PUT /api/tasks/{id}`
- `DELETE /api/tasks/{id}`

## Sample Requests & Responses
### Register
**Request**
```json
{
  "username": "jane",
  "email": "jane@example.com",
  "password": "Password@123"
}
```

**Response**
```json
{
  "message": "User registered successfully"
}
```

### Login
**Request**
```json
{
  "username": "jane",
  "password": "Password@123"
}
```

**Response**
```json
{
  "token": "<JWT_TOKEN>",
  "tokenType": "Bearer"
}
```

### Create Task
**Request**
```json
{
  "title": "Finish report",
  "description": "Complete the quarterly report",
  "status": "IN_PROGRESS"
}
```

**Response**
```json
{
  "id": 1,
  "title": "Finish report",
  "description": "Complete the quarterly report",
  "status": "IN_PROGRESS",
  "createdAt": "2026-02-02T10:15:30Z",
  "updatedAt": "2026-02-02T10:15:30Z"
}
```

### Get All Tasks (Paginated)
**Response**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Finish report",
      "description": "Complete the quarterly report",
      "status": "IN_PROGRESS",
      "createdAt": "2026-02-02T10:15:30Z",
      "updatedAt": "2026-02-02T10:15:30Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 1,
  "totalPages": 1
}
```

### Update Task
**Request**
```json
{
  "title": "Finish report",
  "description": "Complete the quarterly report",
  "status": "COMPLETED"
}
```

**Response**
```json
{
  "id": 1,
  "title": "Finish report",
  "description": "Complete the quarterly report",
  "status": "COMPLETED",
  "createdAt": "2026-02-02T10:15:30Z",
  "updatedAt": "2026-02-02T12:00:00Z"
}
```

### Delete Task
**Response**
```json
{
  "message": "Task deleted successfully"
}
```

## cURL Examples
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"jane","email":"jane@example.com","password":"Password@123"}'

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"jane","password":"Password@123"}'

curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Finish report","description":"Complete the quarterly report","status":"IN_PROGRESS"}'

curl -X GET "http://localhost:8080/api/tasks?page=0&size=5&sort=createdAt,desc" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```
