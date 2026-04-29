package com.ooad.appointmentmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReminderDTO {
    private String reminderId;
    private String remindAt;
    private String type;
}
