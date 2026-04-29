# 📅 Appointment Management System - OOAD Project

## Project Overview

This is a complete **Appointment Management System** developed following OOAD (Object-Oriented Analysis and Design) principles. The system implements the class diagram and sequence diagram specifications with:

- **Backend**: Java Spring Boot REST API
- **Frontend**: React.js with modern UI
- **Database**: SQL Server
- **Architecture**: Three-tier architecture (Presentation, Business Logic, Data Access)

## Project Structure

```
OOAD/
├── backend/                          # Spring Boot Backend
│   └── appointment-management-backend/
│       ├── src/main/java/com/ooad/appointmentmanagement/
│       │   ├── entity/              # JPA Entities (Models)
│       │   │   ├── User.java
│       │   │   ├── Calendar.java
│       │   │   ├── Appointment.java
│       │   │   ├── Reminder.java
│       │   │   └── GroupMeeting.javap
│       │   ├── repository/          # JPA Repositories (Data Access)
│       │   ├── service/             # Business Logic Services
│       │   ├── controller/          # REST API Controllers
│       │   ├── dto/                 # Data Transfer Objects
│       │   └── AppointmentManagementApplication.java
│       ├── src/main/resources/      # Configuration Files
│       │   └── application.properties
│       └── pom.xml                  # Maven Dependencies
│
├── frontend/                         # React Frontend
│   └── appointment-management-frontend/
│       ├── public/                  # Static Files
│       ├── src/
│       │   ├── components/          # React Components
│       │   │   ├── AddAppointmentForm.jsx
│       │   │   └── AppointmentList.jsx
│       │   ├── pages/               # Page Components
│       │   │   └── MainPage.jsx
│       │   ├── services/            # API Services
│       │   │   └── api.js
│       │   ├── App.jsx              # Main App Component
│       │   └── index.js             # Entry Point
│       ├── package.json             # npm Dependencies
│       └── .gitignore
│
└── database/                         # Database Scripts
    └── scripts/
        └── schema.sql               # SQL Server Schema
```

## Features

### Core Features Implemented

1. **User Management**
   - Create user with personal calendar
   - View user information
   - Update user details

2. **Calendar & Appointments**
   - Display all appointments for a user
   - Create new appointments with validation
   - Update appointment details
   - Delete appointments
   - Automatic conflict detection (time overlap checking)

3. **Reminders**
   - Add reminders to appointments
   - Multiple reminders per appointment
   - Validation that reminder time is before appointment end time

4. **Group Meetings**
   - Add participants to group meetings
   - Manage group meeting appointments

5. **Data Validation** (Following Sequence Diagram)
   - Appointment validity check (end time after start time)
   - Conflict detection between appointments
   - Reminder validation
   - Name and duration validation for group meetings

## Technology Stack

### Backend

- **Java 11+**
- **Spring Boot 2.7.14**
- **Spring Data JPA**
- **SQL Server JDBC Driver (11.2.2)**
- **Lombok** (reduce boilerplate code)
- **Maven** (dependency management)

### Frontend

- **React 18.2.0**
- **Axios 1.4.0** (HTTP client)
- **react-router-dom 6.11.0** (routing)
- **date-fns 2.30.0** (date formatting)
- **CSS3** (styling)

### Database

- **Microsoft SQL Server** (2019 or later)

## Prerequisites

Before running this project, ensure you have:

1. **Java Development Kit (JDK) 11+**
   - Download from [java.com](https://www.java.com)
   - Verify: `java -version`

2. **Maven 3.6+**
   - Download from [maven.apache.org](https://maven.apache.org)
   - Verify: `mvn -version`

3. **Node.js 16+ and npm 8+**
   - Download from [nodejs.org](https://nodejs.org)
   - Verify: `node -v` and `npm -v`

4. **SQL Server 2019 or later**
   - Download from [microsoft.com](https://www.microsoft.com/sql-server)
   - SQL Server Express (free) is sufficient

5. **Git** (optional)
   - For version control

## Installation & Setup

### Step 1: Install Database (SQL Server)

1. Download and install SQL Server 2019 Express or later
2. Install SQL Server Management Studio (SSMS)
3. Create database using the schema script:

   ```sql
   -- Open SQL Server Management Studio
   -- Create new database: AppointmentDB
   -- Run the script: database/scripts/schema.sql
   ```

4. Update connection string in backend config (see Step 3)

### Step 2: Setup Backend (Spring Boot)

1. Navigate to backend directory:

   ```bash
   cd backend/appointment-management-backend
   ```

2. Update database configuration in `src/main/resources/application.properties`:

   ```properties
   spring.datasource.url=jdbc:sqlserver://YOUR_SERVER:1433;databaseName=AppointmentDB;encrypt=true;trustServerCertificate=true
   spring.datasource.username=sa
   spring.datasource.password=YOUR_PASSWORD
   ```

3. Install dependencies and build:

   ```bash
   mvn clean install
   ```

4. Run the Spring Boot application:

   ```bash
   mvn spring-boot:run
   ```

   Or package and run JAR:

   ```bash
   mvn package
   java -jar target/appointment-management-backend-1.0.0.jar
   ```

5. Backend will be running at: `http://localhost:8080`

### Step 3: Setup Frontend (React)

1. Navigate to frontend directory:

   ```bash
   cd frontend/appointment-management-frontend
   ```

2. Install dependencies:

   ```bash
   npm install
   ```

3. Start development server:

   ```bash
   npm start
   ```

4. Application will open at: `http://localhost:3000`

## API Endpoints

### User Endpoints

- `GET /api/users/{userId}` - Get user by ID
- `POST /api/users` - Create new user
- `PUT /api/users/{userId}` - Update user
- `DELETE /api/users/{userId}` - Delete user

### Appointment Endpoints

- `GET /api/appointments/user/{userId}` - Get all appointments for user
- `POST /api/appointments?userId={userId}` - Create new appointment
- `GET /api/appointments/{appointmentId}` - Get appointment by ID
- `PUT /api/appointments/{appointmentId}` - Update appointment
- `DELETE /api/appointments/{appointmentId}` - Delete appointment

### Reminder Endpoints

- `POST /api/appointments/{appointmentId}/reminders` - Add reminder
- `GET /api/appointments/{appointmentId}/reminders` - Get appointment reminders
- `DELETE /api/appointments/reminders/{reminderId}` - Delete reminder

## How to Use

### 1. Create a User (First Time)

The system comes with a default user `USER001`. To create a new user via API:

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER001",
    "name": "Nguyen Van A"
  }'
```

### 2. Add an Appointment

1. Open `http://localhost:3000` in browser
2. Click "➕ Add Calendar Appointment" button
3. Fill in appointment details:
   - **Name**: Meeting title (required)
   - **Location**: Meeting location (optional)
   - **Start Time**: When appointment starts
   - **End Time**: When appointment ends (must be after start time)
4. Click "✓ Create Appointment"

### 3. View Appointments

- Main page displays all appointments in a card grid
- Each card shows:
  - Appointment name and location
  - Start and end times
  - Duration
  - Any associated reminders
  - Delete button

### 4. Delete an Appointment

- Click the 🗑️ button on an appointment card
- Confirm deletion when prompted

### 5. Add a Reminder

- Currently via API:

```bash
curl -X POST http://localhost:8080/api/appointments/{appointmentId}/reminders \
  -H "Content-Type: application/json" \
  -d '{
    "remindAt": "2026-05-01T09:30:00",
    "type": "EMAIL"
  }'
```

## Business Logic Implementation (from Sequence Diagram)

### Appointment Creation Flow

When creating an appointment, the system:

1. **Validates Input** ✓
   - Checks if appointment name is provided
   - Verifies start and end times are provided
   - Validates end time is after start time

2. **Checks for Conflicts** ✓
   - Retrieves all existing appointments for the user
   - Checks for time overlaps
   - Throws error if conflict found

3. **Creates Appointment** ✓
   - Generates unique appointment ID
   - Associates with user's calendar
   - Saves to database

4. **Returns Result** ✓
   - Returns created appointment with all details

### Appointment Validation Methods

```java
// Check if end time is after start time
appointment.checkValid()

// Check if this appointment conflicts with another
appointment.CheckTrung(otherAppointment)

// Add reminder to appointment
appointment.ThemReminder(reminder)
```

## Configuration

### Backend Configuration

Edit `backend/appointment-management-backend/src/main/resources/application.properties`:

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=AppointmentDB
spring.datasource.username=sa
spring.datasource.password=YourPassword@123

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.com.ooad.appointmentmanagement=DEBUG
```

### Frontend Configuration

The React frontend is pre-configured to connect to backend at `http://localhost:8080`.

To change backend URL, edit `src/services/api.js`:

```javascript
const API_BASE_URL = "http://localhost:8080/api";
```

## Troubleshooting

### Issue: "Failed to connect to database"

**Solution**:

- Verify SQL Server is running
- Check connection string in application.properties
- Ensure database user has correct permissions

### Issue: "Cross-Origin Request Blocked"

**Solution**:

- Backend CORS is configured for `http://localhost:3000`
- Ensure frontend is running on port 3000
- Check backend CORS configuration in `AppointmentManagementApplication.java`

### Issue: "Cannot create appointment due to time conflict"

**Solution**:

- Verify new appointment times don't overlap with existing ones
- Check existing appointments on main page
- Adjust appointment start/end times

### Issue: Maven build fails

**Solution**:

- Clear Maven cache: `mvn clean`
- Verify Java version: `java -version`
- Check internet connection for downloading dependencies

### Issue: npm install fails

**Solution**:

- Clear npm cache: `npm cache clean --force`
- Delete `node_modules` and `package-lock.json`
- Try installing again: `npm install`

## Database Schema

### Users Table

- `user_id` (PK): Unique user identifier
- `name`: User's name

### Calendars Table

- `id` (PK): Calendar ID
- `user_id` (FK): Associated user

### Appointments Table

- `appointment_id` (PK): Unique appointment identifier
- `calendar_id` (FK): Associated calendar
- `name`: Appointment name
- `location`: Meeting location
- `start_time`: Start datetime (ISO 8601)
- `end_time`: End datetime (ISO 8601)
- `group_meeting_id` (FK): Associated group meeting (optional)

### Reminders Table

- `reminder_id` (PK): Unique reminder identifier
- `appointment_id` (FK): Associated appointment
- `remind_at`: Reminder datetime (ISO 8601)
- `type`: Reminder type (EMAIL, SMS, NOTIFICATION)

### Group Meetings Table

- `id` (PK): Group meeting ID
- Related to appointments and users through junction table

## Development Notes

### Code Style

- Java: Follows GNU Conventions
- JavaScript: Uses ES6+ syntax with functional components
- CSS: BEM methodology for naming classes

### Exception Handling

- Backend validates all inputs
- Frontend provides user-friendly error messages
- All errors are logged for debugging

### Performance Considerations

- Indexed database queries for faster searches
- Lazy loading of related entities
- Frontend debouncing for form inputs

## Build & Deployment

### Build Backend

```bash
cd backend/appointment-management-backend
mvn clean package
# JAR will be at: target/appointment-management-backend-1.0.0.jar
```

### Build Frontend

```bash
cd frontend/appointment-management-frontend
npm run build
# Build files will be at: build/
```

### Deploy to Production

- Deploy Spring Boot JAR to your server
- Deploy React build to static hosting (e.g., AWS S3, Azure Static Web Apps)
- Update database connection strings for production
- Configure CORS for production domain

## Future Enhancements

- [ ] User authentication and authorization
- [ ] Email notifications for reminders
- [ ] Recurring appointments
- [ ] Appointment categories/tags
- [ ] Calendar views (daily, weekly, monthly)
- [ ] Export appointments to iCal format
- [ ] Mobile app (React Native)
- [ ] Real-time notifications (WebSocket)
- [ ] Appointment search and filtering
- [ ] Timezone support

## License

This project is developed as an OOAD learning assignment.

## Support

For issues or questions, please refer to the troubleshooting section or review the code comments.

---

**Happy coding! 🚀**
