package com.ooad.appointmentmanagement.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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

    /**
     * checkValid() - Kiểm tra tính hợp lệ của nhắc nhở
     * Theo Class Diagram: checkValid(app: Appointment): boolean
     * Reminder phải nhắc trước khi cuộc hẹn kết thúc
     */
    public boolean checkValid(Appointment app) {
        try {
            if (app == null) {
                return false;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
            LocalDateTime remindAtTime = LocalDateTime.parse(this.remindAt, formatter);
            LocalDateTime appointmentEnd = LocalDateTime.parse(app.getEnd(), formatter);

            // Remind time must be before appointment end time
            return remindAtTime.isBefore(appointmentEnd);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Overload không tham số - dùng appointment đã gắn sẵn
     */
    public boolean checkValid() {
        return checkValid(this.appointment);
    }
}
