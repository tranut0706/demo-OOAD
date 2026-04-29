package com.ooad.appointmentmanagement.repository;

import com.ooad.appointmentmanagement.entity.Calendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CalendarRepository extends JpaRepository<Calendar, Long> {
    Calendar findByUserUserId(String userId);
}
