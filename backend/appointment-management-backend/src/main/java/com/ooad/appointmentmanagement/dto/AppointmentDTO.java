package com.ooad.appointmentmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDTO {
    private String appointmentId;
    private String name;
    private String location;
    private String start;
    private String end;
    private List<ReminderDTO> reminders;
    private Long groupMeetingId;
}
