# Architecture & Design Documentation

## System Architecture

### Three-Tier Architecture

```
┌─────────────────────────────────────────────┐
│         PRESENTATION LAYER                   │
│  React.js Frontend (Port 3000)              │
│  - User Interface                           │
│  - Forms & Components                       │
│  - Client-side Validation                   │
└────────────────┬────────────────────────────┘
                 │
                 ↓ HTTP/REST APIs
                 │ (JSON)
┌─────────────────────────────────────────────┐
│      BUSINESS LOGIC LAYER                    │
│  Spring Boot Backend (Port 8080)            │
│  - Controllers (HTTP endpoints)             │
│  - Services (Business logic)                │
│  - Validation & Error Handling              │
└────────────────┬────────────────────────────┘
                 │
                 ↓ JPA Queries
                 │
┌─────────────────────────────────────────────┐
│        DATA ACCESS LAYER                     │
│  SQL Server Database                        │
│  - Tables (Users, Calendars, etc.)         │
│  - Relationships & Constraints              │
│  - Indexes for Performance                  │
└─────────────────────────────────────────────┘
```

## Class Diagram Implementation

### Entity Relationships

```
┌──────────────────────────────────────────────────────────────────┐
│                          USER                                     │
│  ───────────────────────────────────────────────────────────────  │
│  - userId: String (PK)                                            │
│  - name: String                                                   │
│  ───────────────────────────────────────────────────────────────  │
│  Methods:                                                          │
│  - getCalendar(): Calendar                                        │
│  - getGroupMeetings(): List<GroupMeeting>                        │
└──────────────────────┬───────────────────────────────────────────┘
                       │ 1:1
                       │ owns
                       ↓
┌──────────────────────────────────────────────────────────────────┐
│                         CALENDAR                                  │
│  ───────────────────────────────────────────────────────────────  │
│  - id: Long (PK)                                                  │
│  - appointments: List<Appointment>                                │
│  ───────────────────────────────────────────────────────────────  │
│  Methods:                                                          │
│  - themAppointment(Appointment): void                             │
│  - xoaAppointment(Appointment): void                              │
│  - TimAppointment(start, end): Appointment                        │
└──────────────────────┬───────────────────────────────────────────┘
                       │ 1:*
                       │ contains
                       ↓
┌──────────────────────────────────────────────────────────────────┐
│                      APPOINTMENT                                  │
│  ───────────────────────────────────────────────────────────────  │
│  - appointmentId: String (PK)                                     │
│  - name: String                                                   │
│  - location: String                                               │
│  - start: String (ISO 8601)                                       │
│  - end: String (ISO 8601)                                         │
│  - reminders: List<Reminder>                                      │
│  - groupMeeting: GroupMeeting                                     │
│  ───────────────────────────────────────────────────────────────  │
│  Methods:                                                          │
│  - checkValid(): boolean                   [end > start]          │
│  - CheckTrung(Appointment): boolean        [no overlap]          │
│  - ThemReminder(Reminder): void                                   │
└──────────┬────────────────────────────────────────┬──────────────┘
           │ 1:*                                    │ 0..*
           │ has                                    │ part of
           ↓                                        ↓
┌─────────────────────────────────┐    ┌──────────────────────────┐
│       REMINDER                  │    │   GROUP MEETING         │
│─────────────────────────────────│    │──────────────────────────│
│ - reminderId: String (PK)       │    │ - id: Long (PK)         │
│ - remindAt: String (ISO 8601)   │    │ - participants: List    │
│ - type: String                  │    │   <User>                │
│─────────────────────────────────│    │──────────────────────────│
│ Methods:                        │    │ Methods:                │
│ - checkValid(): boolean         │    │ - ThemParticipant():... │
│   [remindAt < appt end]         │    │ - CheckNameandDuration()│
└─────────────────────────────────┘    └──────────────────────────┘
```

## Sequence Diagram Implementation

### Create Appointment Flow (Main Business Logic)

```
User          Frontend         Backend          Database
 │               │                │                 │
 ├──Click Add────→|                │                 │
 │               │                │                 │
 ├──Form Data───→|                │                 │
 │               │                │                 │
 │        [Client Validation]      │                 │
 │               │                │                 │
 ├──Submit──────→|                │                 │
 │               │                │                 │
 │               │─POST /appointments─→|             │
 │               │  (appointmentData)  │             │
 │               │                │                 │
 │               │          [1. Validate]           │
 │               │          checkValid()            │
 │               │               │                  │
 │               │          [2. Check Conflicts]    │
 │               │          CheckTrung() for all    │
 │               │          existing appointments   │
 │               │               │                  │
 │               │          [3. Get Calendar]       │
 │               │               │                  │
 │               │          ┌────→| Query Calendar  │
 │               │          │     │                 │
 │               │          │←────| Return Calendar │
 │               │          │     │                 │
 │               │          [4. Save Appointment]   │
 │               │               │                  │
 │               │               ├────→| INSERT     │
 │               │               │      | APPOINTMENT
 │               │               │      │            │
 │               │               │←─────| Success    │
 │               │               │                  │
 │               │←─Return 201 Created─|             │
 │               │  (appointmentData)   │            │
 │               │                      │            │
 │←──Display────→|                      │            │
 │  Success      │                      │            │
```

## Service Layer Implementation

### AppointmentService Methods

```
AppointmentService
├── getAppointmentsByUserId(userId)
│   └── Returns all appointments for a user
│
├── createAppointment(userId, appointment) ← MAIN LOGIC
│   ├── 1. appointment.checkValid()
│   │   └── Validates: end > start
│   ├── 2. Check conflicts
│   │   └── for each existing: appointment.CheckTrung(existing)
│   ├── 3. Generate ID if needed
│   ├── 4. Save to database
│   └── 5. Return created appointment
│
├── getAppointmentById(appointmentId)
│   └── Returns specific appointment
│
├── updateAppointment(appointmentId, updated)
│   ├── Validate new data
│   ├── Check conflicts again
│   └── Save changes
│
├── deleteAppointment(appointmentId)
│   ├── Remove from calendar
│   └── Delete from database
│
├── addReminder(appointmentId, reminder)
│   ├── reminder.checkValid()
│   │   └── Validates: remindAt < appointment end
│   └── Save reminder
│
├── getRemindersByAppointmentId(appointmentId)
│   └── Returns all reminders for appointment
│
└── deleteReminder(reminderId)
    └── Remove reminder from database
```

## Frontend Component Hierarchy

```
App
└── MainPage
    ├── ActionsSection
    │   ├── Button: Add Appointment
    │   └── Button: Refresh
    │
    ├── AddAppointmentForm (conditional)
    │   ├── Input: Name
    │   ├── Input: Location
    │   ├── Input: Start Time
    │   ├── Input: End Time
    │   ├── Error Message (conditional)
    │   ├── Button: Create
    │   └── Button: Cancel
    │
    └── AppointmentsSection
        └── AppointmentList
            └── For each appointment:
                ├── AppointmentCard
                │   ├── Title & Delete Button
                │   ├── Location
                │   ├── Start Time
                │   ├── End Time
                │   ├── Duration
                │   └── Reminders List
```

## API Call Flow

### Creating Appointment

```javascript
// Frontend: MainPage.jsx
handleAddAppointment(appointmentData)
  ↓
// API Service: api.js
appointmentAPI.createAppointment(userId, appointmentData)
  ↓
// HTTP Request
POST /api/appointments?userId=USER001
Body: {
  "name": "Team Meeting",
  "location": "Room A",
  "start": "2026-05-01T10:00:00",
  "end": "2026-05-01T11:00:00"
}
  ↓
// Backend: AppointmentController.java
POST /api/appointments
  ↓
// AppointmentService.java
createAppointment(userId, appointment)
  ├── checkValid() [validation]
  ├── Get calendar
  ├── Check conflicts with CheckTrung()
  ├── Save to database
  └── Return created appointment
  ↓
// HTTP Response
201 Created
Body: {
  "appointmentId": "APP_abc123",
  "name": "Team Meeting",
  "location": "Room A",
  "start": "2026-05-01T10:00:00",
  "end": "2026-05-01T11:00:00"
}
  ↓
// Frontend: Update state
setAppointments([...appointments, newAppointment])
  ↓
// UI: Re-render list with new appointment
```

## Validation Rules

### Appointment Validation (checkValid)

```
START DATE/TIME
      ↓
    valid?
      ├─→ YES → END DATE/TIME
      │          ↓
      │        valid?
      │          ├─→ YES → END > START?
      │          │          ├─→ YES → ✓ VALID
      │          │          └─→ NO → ✗ INVALID
      │          └─→ NO → ✗ INVALID
      └─→ NO → ✗ INVALID
```

### Conflict Detection (CheckTrung)

```
For appointment A and B:
   A.start < B.end AND A.end > B.start
   └─→ TRUE: Overlap detected ✗
   └─→ FALSE: No conflict ✓
```

### Reminder Validation (checkValid)

```
REMIND TIME
      ↓
  < APPOINTMENT END?
      ├─→ YES → ✓ VALID
      └─→ NO → ✗ INVALID
```

## Database Optimization

### Indexes

- On frequently queried fields: `user_id`, `calendar_id`, `appointment_id`
- On date range queries: `start_time`, `end_time`
- Foreign key columns automatically indexed

### Query Optimization

- Lazy loading of related entities
- Select only needed fields
- Use database-level constraints

## Error Handling Strategy

```
Client Request
      ↓
Frontend Validation (client-side)
      ├─→ Error → Show message
      └─→ OK
      ↓
Backend Controller (HTTP handler)
      ├─→ Invalid → 400 Bad Request
      └─→ OK
      ↓
Service Layer (business logic)
      ├─→ Validation error → throw Exception
      │   └─→ Controller catches → 400 Bad Request
      └─→ OK
      ↓
Repository Layer (data access)
      ├─→ Database error → throw Exception
      │   └─→ Service catches → rethrow
      │   └─→ Controller catches → 500 Internal Server Error
      └─→ OK
      ↓
Response to Frontend
      ├─→ Error (400/500) → Display error message
      └─→ Success (200/201) → Update UI
```

## Security Considerations

1. **Input Validation**
   - All inputs validated on backend
   - SQL injection prevention via parameterized queries (JPA)
   - XSS prevention in React (auto-escapes)

2. **Error Messages**
   - Generic messages to users
   - Detailed logs for developers

3. **CORS Configuration**
   - Restricted to localhost:3000
   - Change for production

4. **Date Format**
   - ISO 8601 standard (machine readable)
   - User-friendly display via date-fns

## Performance Characteristics

### Operation Complexities

- Create Appointment: O(n) where n = existing appointments (conflict check)
- Get Appointments: O(1) with index
- Add Reminder: O(1) with index
- Delete Appointment: O(1) with proper indexing

### Database Query Plan

```
Search for conflicts:
WHERE calendar_id = ?
  AND (start_time < ? AND end_time > ?)
  ↓ Uses index on (calendar_id, start_time, end_time)
  ↓ Time: ~O(log n) for indexed search + O(m) for m results
```

---

This architecture follows SOLID principles and OOAD best practices for maintainability and scalability.
