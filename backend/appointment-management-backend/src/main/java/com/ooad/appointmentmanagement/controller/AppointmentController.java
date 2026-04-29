package com.ooad.appointmentmanagement.controller;

import com.ooad.appointmentmanagement.entity.Appointment;
import com.ooad.appointmentmanagement.entity.Reminder;
import com.ooad.appointmentmanagement.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Create new appointment - main business logic from sequence diagram
     */
    @PostMapping
    public ResponseEntity<?> createAppointment(
        @RequestParam String userId,
        @RequestBody Appointment appointment) {
        try {
            Appointment newAppointment = appointmentService.createAppointment(userId, appointment);
            return ResponseEntity.status(HttpStatus.CREATED).body(newAppointment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Validation Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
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
                    .body("Appointment not found");
            }
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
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
                .body("Validation Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Delete appointment
     */
    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<?> deleteAppointment(@PathVariable String appointmentId) {
        try {
            appointmentService.deleteAppointment(appointmentId);
            return ResponseEntity.ok("Appointment deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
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
                .body("Validation Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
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
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Delete reminder
     */
    @DeleteMapping("/reminders/{reminderId}")
    public ResponseEntity<?> deleteReminder(@PathVariable String reminderId) {
        try {
            appointmentService.deleteReminder(reminderId);
            return ResponseEntity.ok("Reminder deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
}
