package com.ooad.appointmentmanagement.controller;

import com.ooad.appointmentmanagement.entity.Appointment;
import com.ooad.appointmentmanagement.entity.Reminder;
import com.ooad.appointmentmanagement.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:3000")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    /**
     * Get all appointments for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getAppointmentsByUserId(@PathVariable String userId) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByUserId(userId);
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * requestAddAppointment(user, details) - Theo Sequence Diagram
     * 
     * Body JSON: {
     *   "name": "...",
     *   "location": "...",
     *   "start": "ISO datetime",
     *   "end": "ISO datetime",
     *   "reminders": [{"remindAt": "ISO datetime", "type": "NOTIFICATION"}]
     * }
     * 
     * Trả về:
     * - 201 + appointment (SUCCESS - tạo thành công)
     * - 409 + {status, conflictWith, conflictAppointmentId} (CONFLICT - xung đột)
     * - 409 + {status, groupMeetingId} (GROUP_MEETING_FOUND - tìm thấy nhóm họp)
     */
    @PostMapping
    public ResponseEntity<?> createAppointment(
        @RequestParam String userId,
        @RequestBody Map<String, Object> body) {
        try {
            Appointment appointment = parseAppointment(body);
            List<Map<String, String>> reminders = parseReminders(body);

            Map<String, Object> result = appointmentService.requestAddAppointment(userId, appointment, reminders);
            
            String status = (String) result.get("status");
            
            switch (status) {
                case "SUCCESS":
                    return ResponseEntity.status(HttpStatus.CREATED).body(result);
                case "CONFLICT":
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
                case "GROUP_MEETING_FOUND":
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
                default:
                    return ResponseEntity.ok(result);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * requestAddAppointment với thời gian mới (choose new time)
     * Theo Sequence Diagram: selectNewTime() -> requestAddAppointment(user, updatedDetails)
     */
    @PostMapping("/new-time")
    public ResponseEntity<?> createWithNewTime(
        @RequestParam String userId,
        @RequestBody Map<String, Object> body) {
        try {
            Appointment appointment = parseAppointment(body);
            List<Map<String, String>> reminders = parseReminders(body);

            Appointment created = appointmentService.requestAddWithNewTime(userId, appointment, reminders);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("status", "SUCCESS", "appointment", created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * replaceAndSave(user, details) - Thay thế cuộc hẹn cũ
     * Theo Sequence Diagram: [replace old appointment] -> replaceAndSave()
     */
    @PostMapping("/replace")
    public ResponseEntity<?> replaceAppointment(
        @RequestParam String userId,
        @RequestParam String oldAppointmentId,
        @RequestBody Map<String, Object> body) {
        try {
            Appointment appointment = parseAppointment(body);
            List<Map<String, String>> reminders = parseReminders(body);

            Appointment created = appointmentService.replaceAndSave(userId, oldAppointmentId, appointment, reminders);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("status", "SUCCESS", "appointment", created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Get appointment by ID
     */
    @GetMapping("/{appointmentId}")
    public ResponseEntity<?> getAppointmentById(@PathVariable String appointmentId) {
        try {
            Appointment appointment = appointmentService.getAppointmentById(appointmentId);
            if (appointment == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Không tìm thấy cuộc hẹn");
            }
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Update appointment
     */
    @PutMapping("/{appointmentId}")
    public ResponseEntity<?> updateAppointment(
        @PathVariable String appointmentId,
        @RequestBody Appointment appointment) {
        try {
            Appointment updatedAppointment = appointmentService.updateAppointment(appointmentId, appointment);
            return ResponseEntity.ok(updatedAppointment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Lỗi xác thực: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Delete appointment
     */
    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<?> deleteAppointment(@PathVariable String appointmentId) {
        try {
            appointmentService.deleteAppointment(appointmentId);
            return ResponseEntity.ok("Đã xóa cuộc hẹn thành công");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Add reminder to appointment
     */
    @PostMapping("/{appointmentId}/reminders")
    public ResponseEntity<?> addReminder(
        @PathVariable String appointmentId,
        @RequestBody Reminder reminder) {
        try {
            Reminder newReminder = appointmentService.addReminder(appointmentId, reminder);
            return ResponseEntity.status(HttpStatus.CREATED).body(newReminder);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Lỗi xác thực: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Get reminders for appointment
     */
    @GetMapping("/{appointmentId}/reminders")
    public ResponseEntity<?> getRemindersByAppointmentId(@PathVariable String appointmentId) {
        try {
            List<Reminder> reminders = appointmentService.getRemindersByAppointmentId(appointmentId);
            return ResponseEntity.ok(reminders);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Delete reminder
     */
    @DeleteMapping("/reminders/{reminderId}")
    public ResponseEntity<?> deleteReminder(@PathVariable String reminderId) {
        try {
            appointmentService.deleteReminder(reminderId);
            return ResponseEntity.ok("Đã xóa nhắc nhở thành công");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Join an existing group meeting
     * Theo Sequence Diagram: requestJoinGroupMeeting() -> addParticipant(user)
     */
    @PostMapping("/join")
    public ResponseEntity<?> joinGroupMeeting(
        @RequestParam String userId,
        @RequestParam Long groupMeetingId,
        @RequestBody(required = false) Map<String, Object> body) {
        try {
            List<Map<String, String>> reminders = body != null ? parseReminders(body) : null;
            Appointment newAppointment = appointmentService.joinGroupMeeting(userId, groupMeetingId, reminders);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("status", "SUCCESS", "appointment", newAppointment));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Create a new group meeting
     */
    @PostMapping("/group")
    public ResponseEntity<?> createGroupMeeting(
        @RequestParam String userId,
        @RequestBody Map<String, Object> body) {
        try {
            Appointment appointment = parseAppointment(body);
            List<Map<String, String>> reminders = parseReminders(body);

            Appointment newAppointment = appointmentService.createGroupMeeting(userId, appointment, reminders);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("status", "SUCCESS", "appointment", newAppointment));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    // ========== Helper methods ==========

    private Appointment parseAppointment(Map<String, Object> body) {
        Appointment appointment = new Appointment();
        appointment.setName((String) body.get("name"));
        appointment.setLocation((String) body.get("location"));
        appointment.setStart((String) body.get("start"));
        appointment.setEnd((String) body.get("end"));
        return appointment;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> parseReminders(Map<String, Object> body) {
        Object remindersObj = body.get("reminders");
        if (remindersObj instanceof List) {
            return (List<Map<String, String>>) remindersObj;
        }
        return null;
    }
}
