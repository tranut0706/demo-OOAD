package com.ooad.appointmentmanagement.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "reminders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reminder {
    @Id
    @Column(name = "reminder_id")
    private String reminderId;

    @Column(name = "remind_at", nullable = false)
    private String remindAt; // DateTime in string format (ISO 8601)

    @Column(name = "type")
    private String type; // e.g., "EMAIL", "SMS", "NOTIFICATION"

    @ManyToOne
    @JoinColumn(name = "appointment_id", nullable = false)
    @JsonIgnore
    private Appointment appointment;

    // Method to validate reminder - check if remindAt is before appointment end time
    public boolean checkValid() {
        try {
            if (this.appointment == null) {
                return false;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
            LocalDateTime remindAtTime = LocalDateTime.parse(this.remindAt, formatter);
            LocalDateTime appointmentEnd = LocalDateTime.parse(this.appointment.getEnd(), formatter);

            // Remind time must be before appointment end time
            return remindAtTime.isBefore(appointmentEnd);
        } catch (Exception e) {
            return false;
        }
    }
}
