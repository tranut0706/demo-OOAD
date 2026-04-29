-- SQL Server Database Schema for Appointment Management System
-- Create database
CREATE DATABASE AppointmentDB;
GO

USE AppointmentDB;
GO

-- Create Users table
CREATE TABLE users (
    user_id NVARCHAR(50) PRIMARY KEY NOT NULL,
    name NVARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE()
);

-- Create Calendars table
CREATE TABLE calendars (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    user_id NVARCHAR(50) NOT NULL UNIQUE,
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Create Appointments table
CREATE TABLE appointments (
    appointment_id NVARCHAR(100) PRIMARY KEY NOT NULL,
    calendar_id BIGINT NOT NULL,
    name NVARCHAR(255) NOT NULL,
    location NVARCHAR(255),
    start_time NVARCHAR(30) NOT NULL, -- ISO 8601 datetime format
    end_time NVARCHAR(30) NOT NULL,   -- ISO 8601 datetime format
    group_meeting_id BIGINT,
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (calendar_id) REFERENCES calendars(id) ON DELETE CASCADE
);

-- Create Reminders table
CREATE TABLE reminders (
    reminder_id NVARCHAR(100) PRIMARY KEY NOT NULL,
    appointment_id NVARCHAR(100) NOT NULL,
    remind_at NVARCHAR(30) NOT NULL, -- ISO 8601 datetime format
    type NVARCHAR(50), -- EMAIL, SMS, NOTIFICATION
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE CASCADE
);

-- Create Group Meetings table
CREATE TABLE group_meetings (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE()
);

-- Create Group Meeting Participants junction table
CREATE TABLE group_meeting_participants (
    group_meeting_id BIGINT NOT NULL,
    user_id NVARCHAR(50) NOT NULL,
    PRIMARY KEY (group_meeting_id, user_id),
    FOREIGN KEY (group_meeting_id) REFERENCES group_meetings(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Add foreign key for appointments to group_meetings
ALTER TABLE appointments 
ADD FOREIGN KEY (group_meeting_id) REFERENCES group_meetings(id) ON DELETE SET NULL;

-- Create indexes for better performance
CREATE INDEX idx_calendar_user_id ON calendars(user_id);
CREATE INDEX idx_appointment_calendar_id ON appointments(calendar_id);
CREATE INDEX idx_appointment_start_end ON appointments(start_time, end_time);
CREATE INDEX idx_reminder_appointment_id ON reminders(appointment_id);
CREATE INDEX idx_group_meeting_participants_user_id ON group_meeting_participants(user_id);

GO

-- Sample Data (Optional)
-- Insert sample user
INSERT INTO users (user_id, name) VALUES ('USER001', 'Nguyen Van A');

-- Get the calendar id for the user
DECLARE @calendarId BIGINT;
INSERT INTO calendars (user_id) VALUES ('USER001');
SET @calendarId = SCOPE_IDENTITY();

-- Insert sample appointment
INSERT INTO appointments (appointment_id, calendar_id, name, location, start_time, end_time)
VALUES ('APP001', @calendarId, 'Team Meeting', 'Conference Room A', '2026-05-01T10:00:00', '2026-05-01T11:00:00');

-- Insert sample reminder
INSERT INTO reminders (reminder_id, appointment_id, remind_at, type)
VALUES ('REM001', 'APP001', '2026-05-01T09:30:00', 'EMAIL');

GO
