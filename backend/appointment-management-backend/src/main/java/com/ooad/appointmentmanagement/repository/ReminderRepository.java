package com.ooad.appointmentmanagement.repository;

import com.ooad.appointmentmanagement.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, String> {
    List<Reminder> findByAppointmentAppointmentId(String appointmentId);
}
