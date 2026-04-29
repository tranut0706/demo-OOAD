package com.ooad.appointmentmanagement.repository;

import com.ooad.appointmentmanagement.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, String> {
    List<Appointment> findByCalendarId(Long calendarId);
    List<Appointment> findByCalendarUserUserId(String userId);
}
