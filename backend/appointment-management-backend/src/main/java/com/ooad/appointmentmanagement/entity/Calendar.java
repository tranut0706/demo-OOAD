package com.ooad.appointmentmanagement.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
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

    // Method to add appointment to calendar
    public void themAppointment(Appointment appointment) {
        if (this.appointments == null) {
            this.appointments = new java.util.ArrayList<>();
        }
        appointment.setCalendar(this);
        this.appointments.add(appointment);
    }

    // Method to remove appointment from calendar
    public void xoaAppointment(Appointment appointment) {
        if (this.appointments != null) {
            this.appointments.remove(appointment);
        }
    }

    // Method to find appointment by date range for group meetings
    public Appointment TimAppointment(String startDateTime, String endDateTime) {
        if (this.appointments == null) {
            return null;
        }
        return this.appointments.stream()
            .filter(a -> a.getStart().equals(startDateTime) && a.getEnd().equals(endDateTime))
            .findFirst()
            .orElse(null);
    }
}
