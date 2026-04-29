package com.ooad.appointmentmanagement.repository;

import com.ooad.appointmentmanagement.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, String> {
    List<Appointment> findByCalendarId(Long calendarId);

    List<Appointment> findByCalendarUserUserId(String userId);

    // Tìm các cuộc hẹn thuộc GroupMeeting tại một khoảng thời gian cụ thể
    List<Appointment> findByGroupMeetingIsNotNullAndStartAndEnd(String start, String end);
}
