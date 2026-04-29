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

@Entity
@Table(name = "calendars")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Calendar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "calendar", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments;

    /**
     * ThemAppointment() - Thêm cuộc hẹn vào lịch
     * Theo Class Diagram: ThemAppointment(app: Appointment): void
     */
    public void themAppointment(Appointment appointment) {
        if (this.appointments == null) {
            this.appointments = new ArrayList<>();
        }
        appointment.setCalendar(this);
        this.appointments.add(appointment);
    }

    /**
     * XoaAppointment() - Xóa cuộc hẹn khỏi lịch
     * Theo Class Diagram: XoaAppointment(app: Appointment): void
     */
    public void xoaAppointment(Appointment appointment) {
        if (this.appointments != null) {
            this.appointments.remove(appointment);
        }
    }

    /**
     * TimAppointmentTrungDot() - Tìm cuộc hẹn trùng thời gian trong khoảng cho trước
     * Theo Class Diagram: TimAppointmentTrungDot(start: datetime, end: datetime): Appointment
     * Dùng để checkConflict(time) trong sequence diagram
     */
    public Appointment timAppointmentTrungDot(String startDateTime, String endDateTime) {
        if (this.appointments == null || this.appointments.isEmpty()) {
            return null;
        }
        // Tạo một appointment tạm để dùng CheckTrung
        Appointment temp = new Appointment();
        temp.setStart(startDateTime);
        temp.setEnd(endDateTime);

        return this.appointments.stream()
            .filter(a -> a.CheckTrung(temp))
            .findFirst()
            .orElse(null);
    }

    /**
     * TimGroupMeetingPhuhop() - Tìm GroupMeeting phù hợp theo tên và thời lượng
     * Theo Class Diagram: TimGroupMeetingPhuhop(name: string, duration: Duration): GroupMeeting
     * Dùng trong flow findGroupMeeting() của sequence diagram
     */
    public GroupMeeting timGroupMeetingPhuhop(String name, Duration duration) {
        if (this.appointments == null || this.appointments.isEmpty()) {
            return null;
        }
        // Tìm trong các cuộc hẹn có GroupMeeting, so sánh name và duration
        return this.appointments.stream()
            .filter(a -> a.getGroupMeeting() != null)
            .filter(a -> a.getName().equalsIgnoreCase(name))
            .filter(a -> a.getDuration().equals(duration))
            .map(Appointment::getGroupMeeting)
            .findFirst()
            .orElse(null);
    }
}
