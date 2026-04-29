# Implementation Summary & Testing Guide

## Implementation Overview

This document provides an overview of how the OOAD class and sequence diagrams have been implemented in the actual code.

## Class Diagram Implementation Details

### 1. User Class → User.java

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    private String userId;           // User identifier
    private String name;             // User's name
    @OneToOne(mappedBy = "user")
    private Calendar calendar;       // User's calendar (1:1 relationship)
    @ManyToMany
    private List<GroupMeeting> groupMeetings; // Group meetings
}
```

**Key Points:**

- One-to-One relationship with Calendar
- Cascade operations to maintain data integrity

### 2. Calendar Class → Calendar.java

```java
@Entity
@Table(name = "calendars")
public class Calendar {
    @OneToOne
    private User user;
    @OneToMany(mappedBy = "calendar")
    private List<Appointment> appointments;

    public void themAppointment(Appointment appointment) { }
    public void xoaAppointment(Appointment appointment) { }
    public Appointment TimAppointment(String start, String end) { }
}
```

**Key Points:**

- `themAppointment()`: Add appointment to calendar
- `xoaAppointment()`: Remove appointment from calendar
- `TimAppointment()`: Find appointment by time range

### 3. Appointment Class → Appointment.java

```java
@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    private String appointmentId;
    private String name;
    private String location;
    private String start;            // ISO 8601 format
    private String end;              // ISO 8601 format
    @OneToMany(mappedBy = "appointment")
    private List<Reminder> reminders;

    public boolean checkValid() { }  // End > Start
    public boolean CheckTrung(Appointment other) { } // Check overlap
    public void ThemReminder(Reminder reminder) { }
}
```

**Key Points:**

- `checkValid()`: Validates end time is after start time
- `CheckTrung()`: Detects time conflicts with other appointments
- `ThemReminder()`: Adds reminder to appointment

### 4. Reminder Class → Reminder.java

```java
@Entity
@Table(name = "reminders")
public class Reminder {
    @Id
    private String reminderId;
    private String remindAt;        // ISO 8601 format
    private String type;             // EMAIL, SMS, NOTIFICATION
    @ManyToOne
    private Appointment appointment;

    public boolean checkValid() { }  // RemindAt < AppointmentEnd
}
```

**Key Points:**

- `checkValid()`: Ensures reminder time is before appointment end
- Many reminders can belong to one appointment

### 5. GroupMeeting Class → GroupMeeting.java

```java
@Entity
@Table(name = "group_meetings")
public class GroupMeeting {
    @ManyToMany
    private List<User> participants;
    @OneToMany(mappedBy = "groupMeeting")
    private List<Appointment> appointments;

    public void ThemParticipant(User user) { }
    public boolean CheckNameandDuration(String name, String duration) { }
}
```

**Key Points:**

- Manages multiple participants
- Can have multiple appointments
- Validates group meeting details

## Sequence Diagram Implementation: Create Appointment Flow

### Step-by-Step Implementation

#### 1. Frontend: User Submits Form

**File:** `src/pages/MainPage.jsx`

```javascript
const handleAddAppointment = async (appointmentData) => {
  try {
    const response = await appointmentAPI.createAppointment(userId, appointmentData);
    // Update UI with new appointment
  }
}
```

#### 2. API Call

**File:** `src/services/api.js`

```javascript
export const appointmentAPI = {
  createAppointment: (userId, appointmentData) =>
    apiClient.post(`/appointments?userId=${userId}`, appointmentData),
};
```

#### 3. Backend Controller: HTTP Handler

**File:** `AppointmentController.java`

```java
@PostMapping
public ResponseEntity<?> createAppointment(
    @RequestParam String userId,
    @RequestBody Appointment appointment) {
  try {
    Appointment newAppointment = appointmentService.createAppointment(userId, appointment);
    return ResponseEntity.status(HttpStatus.CREATED).body(newAppointment);
  } catch (IllegalArgumentException e) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body("Validation Error: " + e.getMessage());
  }
}
```

#### 4. Service Layer: Business Logic (MAIN IMPLEMENTATION)

**File:** `AppointmentService.java`

```java
@Transactional
public Appointment createAppointment(String userId, Appointment appointment) throws Exception {
    // STEP 1: Validate appointment
    if (!appointment.checkValid()) {
        throw new IllegalArgumentException("Invalid: End > Start");
    }

    // STEP 2: Get user's calendar
    Calendar calendar = calendarRepository.findByUserId(userId);
    if (calendar == null) throw new IllegalArgumentException("Calendar not found");

    // STEP 3: Check for conflicts
    List<Appointment> existingAppointments = calendar.getAppointments();
    if (existingAppointments != null) {
        for (Appointment existing : existingAppointments) {
            if (appointment.CheckTrung(existing)) {
                throw new IllegalArgumentException("Time conflict with: " + existing.getName());
            }
        }
    }

    // STEP 4: Create appointment
    if (appointment.getAppointmentId() == null) {
        appointment.setAppointmentId("APP_" + UUID.randomUUID().toString());
    }
    appointment.setCalendar(calendar);
    appointment = appointmentRepository.save(appointment);

    // STEP 5: Update calendar
    calendar.themAppointment(appointment);
    calendarRepository.save(calendar);

    return appointment;
}
```

#### 5. Data Access: Database Operations

**File:** `AppointmentRepository.java`

```java
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, String> {
    List<Appointment> findByCalendarUserId(String userId);
}
```

**Generated SQL (internally by JPA Hibernate):**

```sql
INSERT INTO appointments (appointment_id, calendar_id, name, location, start_time, end_time)
VALUES (?, ?, ?, ?, ?, ?)
```

#### 6. Response Back to Frontend

```json
HTTP/1.1 201 Created
{
  "appointmentId": "APP_123abc",
  "name": "Team Meeting",
  "location": "Room A",
  "start": "2026-05-01T10:00:00",
  "end": "2026-05-01T11:00:00",
  "reminders": [],
  "groupMeetingId": null
}
```

#### 7. Frontend: Update UI

```javascript
// MainPage.jsx
const response = await appointmentAPI.createAppointment(
  userId,
  appointmentData,
);
setAppointments([...appointments, response.data]); // Add to list
setShowAddForm(false); // Close form
alert("Appointment added successfully!"); // Show feedback
```

## Testing Scenarios

### Test Case 1: Create Valid Appointment

**Setup:**

- Backend running on port 8080
- Frontend running on port 3000
- User: USER001 exists

**Steps:**

1. Open `http://localhost:3000`
2. Click "➕ Add Calendar Appointment"
3. Fill form:
   - Name: "Project Review"
   - Location: "Meeting Room B"
   - Start: 2026-05-02 09:00
   - End: 2026-05-02 10:30

**Expected Result:**

- ✅ Form submitted successfully
- ✅ Appointment appears in list
- ✅ Shows correct details and duration ("1h 30m")
- ✅ No error messages

**Verify in Database:**

```sql
SELECT * FROM appointments WHERE name = 'Project Review';
```

### Test Case 2: Validation - End Time Before Start Time

**Steps:**

1. Click "➕ Add Calendar Appointment"
2. Fill form:
   - Name: "Invalid Meeting"
   - Start: 2026-05-02 14:00
   - End: 2026-05-02 13:00 ← INVALID: End before Start

**Expected Result:**

- ✅ Frontend error: "End time must be after start time"
- ✅ Appointment NOT created
- ✅ API not called

### Test Case 3: Validation - Time Conflict

**Precondition:**

- Appointment "Meeting A" exists from 10:00-11:00 on 2026-05-02

**Steps:**

1. Try to create "Meeting B" from 10:30-11:30 on 2026-05-02

**Expected Result:**

- ✅ Form submits
- ✅ Backend error: "Appointment time conflicts with existing appointment: Meeting A"
- ✅ Error displayed to user
- ✅ Appointment NOT created

### Test Case 4: Add Reminder via API

**Command:**

```bash
curl -X POST http://localhost:8080/api/appointments/APP_123/reminders \
  -H "Content-Type: application/json" \
  -d '{
    "remindAt": "2026-05-02T08:30:00",
    "type": "EMAIL"
  }'
```

**Expected Result:**

- ✅ HTTP 201 Created
- ✅ Reminder saved to database
- ✅ Frontend shows reminder on appointment card

### Test Case 5: Delete Appointment

**Steps:**

1. View appointment on main page
2. Click 🗑️ button
3. Confirm deletion

**Expected Result:**

- ✅ Confirmation dialog appears
- ✅ Appointment removed from list
- ✅ Database record deleted
- ✅ Associated reminders also deleted (cascade)

### Test Case 6: Update Appointment

**Steps:**

1. Get appointment: `GET /api/appointments/APP_123`
2. Modify details
3. Update: `PUT /api/appointments/APP_123`

**Expected Result:**

- ✅ Changes saved to database
- ✅ Frontend updates display
- ✅ Works if no conflicts with new time

### Test Case 7: Retrieve All Appointments

**Command:**

```bash
curl http://localhost:8080/api/appointments/user/USER001
```

**Expected Result:**

- ✅ HTTP 200 OK
- ✅ Returns JSON array of all user's appointments
- ✅ Includes reminders for each appointment

## Validation Rules Testing

### Rule 1: checkValid() in Appointment

```java
// Start: 2026-05-01T10:00:00
// End:   2026-05-01T09:00:00
// Expected: FALSE (invalid)

// Start: 2026-05-01T10:00:00
// End:   2026-05-01T11:00:00
// Expected: TRUE (valid)
```

### Rule 2: CheckTrung() in Appointment

```
Appointment A: 10:00-11:00
Appointment B: 10:30-11:30
Result: TRUE (overlaps from 10:30-11:00)

Appointment A: 10:00-11:00
Appointment C: 11:00-12:00
Result: FALSE (no overlap, C starts when A ends)

Appointment A: 10:00-11:00
Appointment D: 08:00-09:00
Result: FALSE (no overlap, D ends before A starts)
```

### Rule 3: checkValid() in Reminder

```java
// Appointment end: 2026-05-01T11:00:00
// Reminder at:     2026-05-01T10:30:00
// Expected: TRUE (reminder before appointment end)

// Appointment end: 2026-05-01T11:00:00
// Reminder at:     2026-05-01T11:30:00
// Expected: FALSE (reminder after appointment end)
```

## Integration Testing

### End-to-End Test: Complete Workflow

**1. Create User (if needed)**

```bash
POST /api/users
{
  "userId": "USER002",
  "name": "John Doe"
}
```

**2. Create Appointment**

```bash
POST /api/appointments?userId=USER002
{
  "name": "Client Call",
  "location": "Virtual",
  "start": "2026-05-03T15:00:00",
  "end": "2026-05-03T16:00:00"
}
```

**3. Add Reminder**

```bash
POST /api/appointments/{appointmentId}/reminders
{
  "remindAt": "2026-05-03T14:30:00",
  "type": "EMAIL"
}
```

**4. Verify Data in Database**

```sql
-- Check user
SELECT * FROM users WHERE user_id = 'USER002';

-- Check calendar
SELECT * FROM calendars WHERE user_id = 'USER002';

-- Check appointment
SELECT * FROM appointments WHERE appointment_id = ?;

-- Check reminder
SELECT * FROM reminders WHERE appointment_id = ?;
```

**5. Retrieve via API**

```bash
GET /api/appointments/user/USER002
```

**Expected Result:**

- ✅ Returns appointment with all details
- ✅ Includes associated reminders
- ✅ Times in ISO 8601 format
- ✅ All data matches what was entered

## Performance Testing

### Load Test: Create Multiple Appointments

```bash
# Create 100 appointments for same user
for i in {1..100}; do
  curl -X POST 'http://localhost:8080/api/appointments?userId=USER001' \
    -H "Content-Type: application/json" \
    -d '{
      "name": "Meeting '$i'",
      "location": "Room",
      "start": "2026-06-'$(printf "%02d" $((i % 30 + 1)))'T'$(printf "%02d" $((i % 24)))':00:00",
      "end": "2026-06-'$(printf "%02d" $((i % 30 + 1)))'T'$(printf "%02d" $((i % 24 + 1)))':00:00"
    }'
done
```

**Metrics to Monitor:**

- Response time
- Database query execution time
- Memory usage
- Number of conflicts detected

## Debugging Tips

### Enable SQL Logging

Edit `application.properties`:

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.org.hibernate.SQL=DEBUG
```

### Check Browser Network Tab (Frontend)

1. Open DevTools (F12)
2. Go to Network tab
3. Make a request
4. View request/response details

### View Database State

```sql
-- View all appointments
SELECT * FROM appointments ORDER BY start_time;

-- View calendar state
SELECT c.id, c.user_id, COUNT(a.appointment_id) as appointment_count
FROM calendars c
LEFT JOIN appointments a ON c.id = a.calendar_id
GROUP BY c.id, c.user_id;
```

## Success Criteria Checklist

- [ ] All compilation warnings resolved
- [ ] All unit tests pass
- [ ] All integration tests pass
- [ ] Create appointment validation works
- [ ] Conflict detection prevents overlaps
- [ ] Reminders save correctly
- [ ] Frontend displays data properly
- [ ] Database relationships maintained
- [ ] Error handling graceful
- [ ] Performance acceptable (<1s per operation)

---

This completes the implementation of the OOAD class and sequence diagrams!
