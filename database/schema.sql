-- =====================================================
-- SQL SERVER DATABASE SCHEMA
-- Calendar Management System
-- =====================================================

-- Create Database
-- CREATE DATABASE CalendarDB;
-- USE CalendarDB;

-- =====================================================
-- USERS TABLE
-- =====================================================
CREATE TABLE Users (
    user_id BIGINT PRIMARY KEY IDENTITY(1,1),
    username NVARCHAR(100) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    name NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) NOT NULL UNIQUE,
    phone_number NVARCHAR(20),
    notification_enabled BIT DEFAULT 1,
    notification_type NVARCHAR(50) DEFAULT 'IN_APP',
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE()
);

CREATE INDEX idx_users_username ON Users(username);
CREATE INDEX idx_users_email ON Users(email);

-- =====================================================
-- CALENDARS TABLE
-- =====================================================
CREATE TABLE Calendars (
    calendar_id BIGINT PRIMARY KEY IDENTITY(1,1),
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_calendars_user_id ON Calendars(user_id);

-- Add calendar_id to Users
ALTER TABLE Users ADD calendar_id BIGINT;
ALTER TABLE Users ADD CONSTRAINT FK_Users_Calendar FOREIGN KEY (calendar_id) REFERENCES Calendars(calendar_id);

-- =====================================================
-- APPOINTMENTS TABLE
-- =====================================================
CREATE TABLE Appointments (
    appointment_id BIGINT PRIMARY KEY IDENTITY(1,1),
    calendar_id BIGINT NOT NULL,
    name NVARCHAR(255) NOT NULL,
    location NVARCHAR(255),
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    description NVARCHAR(MAX),
    is_group_meeting BIT DEFAULT 0,
    group_meeting_id BIGINT,
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (calendar_id) REFERENCES Calendars(calendar_id) ON DELETE CASCADE
);

CREATE INDEX idx_appointments_calendar_id ON Appointments(calendar_id);
CREATE INDEX idx_appointments_start ON Appointments(start_time);
CREATE INDEX idx_appointments_end ON Appointments(end_time);

-- =====================================================
-- REMINDERS TABLE
-- =====================================================
CREATE TABLE Reminders (
    reminder_id BIGINT PRIMARY KEY IDENTITY(1,1),
    appointment_id BIGINT NOT NULL,
    reminder_date_time DATETIME NOT NULL,
    type NVARCHAR(50) NOT NULL, -- FIVE_MIN, FIFTEEN_MIN, THIRTY_MIN, ONE_HOUR, ONE_DAY
    is_notified BIT DEFAULT 0,
    created_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (appointment_id) REFERENCES Appointments(appointment_id) ON DELETE CASCADE
);

CREATE INDEX idx_reminders_appointment_id ON Reminders(appointment_id);
CREATE INDEX idx_reminders_is_notified ON Reminders(is_notified);

-- =====================================================
-- GROUP_MEETINGS TABLE
-- =====================================================
CREATE TABLE GroupMeetings (
    meeting_id BIGINT PRIMARY KEY IDENTITY(1,1),
    title NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX),
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    location NVARCHAR(255),
    meeting_link NVARCHAR(500),
    meeting_type NVARCHAR(50) NOT NULL, -- VIRTUAL, IN_PERSON, HYBRID
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE()
);

CREATE INDEX idx_group_meetings_start ON GroupMeetings(start_time);
CREATE INDEX idx_group_meetings_end ON GroupMeetings(end_time);

-- =====================================================
-- GROUP_MEETING_PARTICIPANTS TABLE
-- =====================================================
CREATE TABLE GroupMeetingParticipants (
    participant_id BIGINT PRIMARY KEY IDENTITY(1,1),
    meeting_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status NVARCHAR(20) DEFAULT 'INVITED', -- INVITED, ACCEPTED, DECLINED, TENTATIVE, NO_RESPONSE
    role NVARCHAR(20) DEFAULT 'PARTICIPANT', -- ORGANIZER, CO-ORGANIZER, PARTICIPANT
    created_at DATETIME DEFAULT GETDATE(),
    response_at DATETIME,
    FOREIGN KEY (meeting_id) REFERENCES GroupMeetings(meeting_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    UNIQUE (meeting_id, user_id)
);

CREATE INDEX idx_participants_meeting_id ON GroupMeetingParticipants(meeting_id);
CREATE INDEX idx_participants_user_id ON GroupMeetingParticipants(user_id);
CREATE INDEX idx_participants_status ON GroupMeetingParticipants(status);

-- =====================================================
-- NOTIFICATION_PREFERENCES TABLE
-- =====================================================
CREATE TABLE NotificationPreferences (
    preference_id BIGINT PRIMARY KEY IDENTITY(1,1),
    user_id BIGINT NOT NULL UNIQUE,
    appointment_reminder_enabled BIT DEFAULT 1,
    group_meeting_invite_enabled BIT DEFAULT 1,
    conflict_detection_enabled BIT DEFAULT 1,
    notification_sound_enabled BIT DEFAULT 1,
    email_notification_enabled BIT DEFAULT 0,
    push_notification_enabled BIT DEFAULT 1,
    in_app_notification_enabled BIT DEFAULT 1,
    quiet_hours_start NVARCHAR(10), -- HH:mm format
    quiet_hours_end NVARCHAR(10), -- HH:mm format
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_notification_prefs_user_id ON NotificationPreferences(user_id);

-- =====================================================
-- STORED PROCEDURES
-- =====================================================

-- Get all appointments for a calendar
CREATE PROCEDURE sp_GetAppointmentsByCalendar
    @CalendarId BIGINT
AS
BEGIN
    SELECT * FROM Appointments
    WHERE calendar_id = @CalendarId
    ORDER BY start_time ASC;
END;

-- Get appointments by date range
CREATE PROCEDURE sp_GetAppointmentsByDateRange
    @CalendarId BIGINT,
    @StartDate DATETIME,
    @EndDate DATETIME
AS
BEGIN
    SELECT * FROM Appointments
    WHERE calendar_id = @CalendarId
    AND start_time >= @StartDate
    AND end_time <= @EndDate
    ORDER BY start_time ASC;
END;

-- Check for appointment conflicts
CREATE PROCEDURE sp_CheckAppointmentConflict
    @CalendarId BIGINT,
    @StartDate DATETIME,
    @EndDate DATETIME
AS
BEGIN
    SELECT COUNT(*) as ConflictCount FROM Appointments
    WHERE calendar_id = @CalendarId
    AND (
        (start_time < @EndDate AND end_time > @StartDate)
    );
END;

-- Get upcoming group meetings
CREATE PROCEDURE sp_GetUpcomingGroupMeetings
    @Days INT = 30
AS
BEGIN
    SELECT * FROM GroupMeetings
    WHERE start_time >= GETDATE()
    AND start_time <= DATEADD(DAY, @Days, GETDATE())
    ORDER BY start_time ASC;
END;

-- Get group meeting participants
CREATE PROCEDURE sp_GetGroupMeetingParticipants
    @MeetingId BIGINT
AS
BEGIN
    SELECT 
        p.participant_id,
        p.meeting_id,
        p.user_id,
        u.username,
        u.name,
        u.email,
        p.status,
        p.role,
        p.created_at,
        p.response_at
    FROM GroupMeetingParticipants p
    JOIN Users u ON p.user_id = u.user_id
    WHERE p.meeting_id = @MeetingId
    ORDER BY p.created_at;
END;

-- =====================================================
-- VIEWS
-- =====================================================

-- User appointments view
CREATE VIEW v_UserAppointments AS
SELECT 
    u.user_id,
    u.username,
    a.appointment_id,
    a.name as appointment_name,
    a.location,
    a.start_time,
    a.end_time,
    a.description,
    a.created_at
FROM Users u
JOIN Calendars c ON u.user_id = c.user_id
JOIN Appointments a ON c.calendar_id = a.calendar_id;

-- Upcoming appointments view
CREATE VIEW v_UpcomingAppointments AS
SELECT 
    a.appointment_id,
    a.name,
    a.location,
    a.start_time,
    a.end_time,
    c.user_id,
    u.username
FROM Appointments a
JOIN Calendars c ON a.calendar_id = c.calendar_id
JOIN Users u ON c.user_id = u.user_id
WHERE a.start_time >= GETDATE()
ORDER BY a.start_time;

-- Group meeting attendees view
CREATE VIEW v_GroupMeetingAttendees AS
SELECT 
    gm.meeting_id,
    gm.title as meeting_title,
    gmp.participant_id,
    gmp.user_id,
    u.username,
    u.name,
    u.email,
    gmp.status,
    gmp.role
FROM GroupMeetings gm
JOIN GroupMeetingParticipants gmp ON gm.meeting_id = gmp.meeting_id
JOIN Users u ON gmp.user_id = u.user_id;

-- =====================================================
-- SAMPLE DATA (OPTIONAL)
-- =====================================================

-- Insert sample user
INSERT INTO Users (username, password, name, email, phone_number, notification_enabled, notification_type)
VALUES ('testuser', 'hashed_password', 'Test User', 'test@example.com', '0123456789', 1, 'IN_APP');

-- Insert sample calendar
INSERT INTO Calendars (user_id)
SELECT user_id FROM Users WHERE username = 'testuser';

-- Update user with calendar_id
UPDATE Users SET calendar_id = (SELECT calendar_id FROM Calendars WHERE user_id = (SELECT user_id FROM Users WHERE username = 'testuser'))
WHERE username = 'testuser';

-- Insert sample notification preferences
INSERT INTO NotificationPreferences (
    user_id, 
    appointment_reminder_enabled, 
    group_meeting_invite_enabled,
    quiet_hours_start,
    quiet_hours_end
)
SELECT user_id, 1, 1, '22:00', '08:00' FROM Users WHERE username = 'testuser';

-- =====================================================
-- END OF SCHEMA
-- =====================================================
