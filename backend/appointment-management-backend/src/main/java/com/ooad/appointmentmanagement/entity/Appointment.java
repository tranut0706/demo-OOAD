package com.ooad.appointmentmanagement.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {
    @Id
    @Column(name = "appointment_id")
    private String appointmentId;

    @Nationalized
    @Column(name = "name", nullable = false)
    private String name;

    @Nationalized
    @Column(name = "location")
    private String location;

    @Column(name = "start_time", nullable = false)
    private String start; // DateTime in string format (ISO 8601)

    @Column(name = "end_time", nullable = false)
    private String end; // DateTime in string format (ISO 8601)

    // Thêm @JsonIgnore để ngắt vòng lặp với Calendar
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "calendar_id", nullable = false)
    private Calendar calendar;

    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reminder> reminders;

    // Thêm @JsonIgnore để ngắt vòng lặp với GroupMeeting
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "group_meeting_id")
    private GroupMeeting groupMeeting;

    // Trả về groupMeetingId cho frontend biết đây có phải group meeting không
    public Long getGroupMeetingId() {
        return groupMeeting != null ? groupMeeting.getId() : null;
    }

    /**
     * checkValid() - Kiểm tra tính hợp lệ của cuộc hẹn
     * Theo Class Diagram: checkValid(): boolean
     */
    public boolean checkValid() {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
            LocalDateTime startTime = LocalDateTime.parse(this.start, formatter);
            LocalDateTime endTime = LocalDateTime.parse(this.end, formatter);

            // End time must be after start time
            return endTime.isAfter(startTime);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * getDuration() - Trả về thời lượng cuộc hẹn
     * Theo Class Diagram: getDuration(): Duration
     */
    public Duration getDuration() {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
            LocalDateTime startTime = LocalDateTime.parse(this.start, formatter);
            LocalDateTime endTime = LocalDateTime.parse(this.end, formatter);
            return Duration.between(startTime, endTime);
        } catch (Exception e) {
            return Duration.ZERO;
        }
    }

    /**
     * CheckTrung() - Kiểm tra xung đột thời gian giữa 2 cuộc hẹn
     * Theo Class Diagram: CheckTrung(other: Appointment): boolean
     */
    public boolean CheckTrung(Appointment other) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
            LocalDateTime startTime = LocalDateTime.parse(this.start, formatter);
            LocalDateTime endTime = LocalDateTime.parse(this.end, formatter);
            LocalDateTime otherStart = LocalDateTime.parse(other.getStart(), formatter);
            LocalDateTime otherEnd = LocalDateTime.parse(other.getEnd(), formatter);

            // Check if time ranges overlap
            return startTime.isBefore(otherEnd) && endTime.isAfter(otherStart);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * ThemReminder() - Thêm nhắc nhở cho cuộc hẹn
     * Theo Class Diagram: ThemReminder(reminder: Reminder): void
     */
    public void ThemReminder(Reminder reminder) {
        if (this.reminders == null) {
            this.reminders = new ArrayList<>();
        }
        reminder.setAppointment(this);
        this.reminders.add(reminder);
    }
}