package com.ooad.appointmentmanagement.repository;

import com.ooad.appointmentmanagement.entity.GroupMeeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupMeetingRepository extends JpaRepository<GroupMeeting, Long> {
}
