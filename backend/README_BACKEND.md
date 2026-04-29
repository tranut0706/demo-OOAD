# Backend Setup Guide

## Quick Start

### 1. Prerequisites

- Java 11+ installed
- Maven 3.6+ installed
- SQL Server running with AppointmentDB database

### 2. Database Setup

1. Open SQL Server Management Studio
2. Execute the SQL script: `database/scripts/schema.sql`
3. Verify the database `AppointmentDB` is created

### 3. Configure Database Connection

Edit file: `src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:sqlserver://YOUR_SERVER:1433;databaseName=AppointmentDB;encrypt=true;trustServerCertificate=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 4. Build and Run

```bash
# Navigate to backend folder
cd backend/appointment-management-backend

# Clean build
mvn clean install

# Run application
mvn spring-boot:run
```

The backend will start at: `http://localhost:8080`

### 5. Verify Backend is Running

Open browser and visit: `http://localhost:8080/api/users/USER001`

You should see the default user information.

## API Documentation

### Base URL

```
http://localhost:8080/api
```

### Endpoints Overview

#### Users

- `GET /users/{userId}` - Retrieve user
- `POST /users` - Create user
- `PUT /users/{userId}` - Update user
- `DELETE /users/{userId}` - Delete user

#### Appointments

- `GET /appointments/user/{userId}` - Get user's appointments
- `POST /appointments?userId={userId}` - Create appointment
- `GET /appointments/{appointmentId}` - Get appointment
- `PUT /appointments/{appointmentId}` - Update appointment
- `DELETE /appointments/{appointmentId}` - Delete appointment

#### Reminders

- `POST /appointments/{appointmentId}/reminders` - Add reminder
- `GET /appointments/{appointmentId}/reminders` - Get reminders
- `DELETE /appointments/reminders/{reminderId}` - Delete reminder

## Example Requests

### Create User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER002",
    "name": "John Doe"
  }'
```

### Create Appointment

```bash
curl -X POST 'http://localhost:8080/api/appointments?userId=USER001' \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Team Meeting",
    "location": "Conference Room A",
    "start": "2026-05-01T10:00:00",
    "end": "2026-05-01T11:00:00"
  }'
```

### Add Reminder

```bash
curl -X POST http://localhost:8080/api/appointments/APP001/reminders \
  -H "Content-Type: application/json" \
  -d '{
    "remindAt": "2026-05-01T09:30:00",
    "type": "EMAIL"
  }'
```

## Project Structure

```
src/
├── main/
│   ├── java/com/ooad/appointmentmanagement/
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── Calendar.java
│   │   │   ├── Appointment.java
│   │   │   ├── Reminder.java
│   │   │   └── GroupMeeting.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── CalendarRepository.java
│   │   │   ├── AppointmentRepository.java
│   │   │   ├── ReminderRepository.java
│   │   │   └── GroupMeetingRepository.java
│   │   ├── service/
│   │   │   ├── UserService.java
│   │   │   └── AppointmentService.java
│   │   ├── controller/
│   │   │   ├── UserController.java
│   │   │   └── AppointmentController.java
│   │   ├── dto/
│   │   │   ├── UserDTO.java
│   │   │   ├── AppointmentDTO.java
│   │   │   └── ReminderDTO.java
│   │   └── AppointmentManagementApplication.java
│   └── resources/
│       └── application.properties
└── test/ (optional)
```

## Troubleshooting

### Database Connection Error

**Error**: `Cannot open connection to database server`

- Ensure SQL Server is running
- Verify connection string and credentials
- Check firewall settings

### Port Already in Use

**Error**: `Address already in use: bind`

- Change port in `application.properties`: `server.port=8081`
- Or kill the process using port 8080

### Maven Build Issues

- Clear cache: `mvn clean`
- Update repository: `mvn update`
- Check Java version: `java -version`

## Logging

View backend logs for debugging. Log level can be changed in `application.properties`:

```properties
logging.level.com.ooad.appointmentmanagement=DEBUG
logging.level.org.springframework.web=DEBUG
```

## Performance Tips

1. Use indices on frequently queried columns
2. Implement pagination for large datasets
3. Cache frequently accessed data
4. Use connection pooling (configured by default)

## Production Deployment

1. Build JAR: `mvn package`
2. Deploy JAR to server
3. Update database connection for production
4. Set environment variables for sensitive data
5. Enable HTTPS/SSL
6. Configure firewall rules
7. Monitor logs and performance

---

Need help? Check the main README.md file.
