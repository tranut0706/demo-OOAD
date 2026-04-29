package com.ooad.appointmentmanagement.service;

import com.ooad.appointmentmanagement.entity.*;
import com.ooad.appointmentmanagement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * =============================================
 * DỊCH VỤ QUẢN LÝ CUỘC HẸN (AppointmentService)
 * =============================================
 * 
 * Luồng xử lý theo đúng Sequence Diagram:
 * 
 * 1. User -> UI: chooseAddAppointment()
 * 2. UI -> Calendar: detectActiveSlot(), openAddWindow(slot)
 * 3. User -> UI: enterDetails(name, location, start, end, reminders)
 * 4. UI: validateInput()
 * 5. UI -> Calendar: requestAddAppointment(user, details)
 * 6. Calendar -> Appointment: checkConflict(time)
 * 7. [time conflict] -> warnConflicts() -> chooseNewTimeOrReplace()
 *    7a. [choose new time] -> requestAddAppointment(user, updatedDetails)
 *    7b. [replace old] -> replaceAndSave(user, details)
 * 8. [no conflict] -> findGroupMeeting()
 *    8a. [existing group meeting] -> askJoinGroupMeeting() -> addParticipant()
 *    8b. [create normal] -> create() + createReminder()
 * 9. <<destroy>> closeAddWindow()
 */
@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private CalendarRepository calendarRepository;
    
    @Autowired
    private ReminderRepository reminderRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupMeetingRepository groupMeetingRepository;

    /**
     * Lấy tất cả cuộc hẹn của người dùng
     */
    public List<Appointment> getAppointmentsByUserId(String userId) {
        return appointmentRepository.findByCalendarUserUserId(userId);
    }

    /**
     * =========================================================================
     * BƯỚC CHỦ ĐẠO: requestAddAppointment(user, details)
     * =========================================================================
     * 
     * Theo Sequence Diagram - Flow chính:
     * 1. validateInput() - kiểm tra dữ liệu đầu vào
     * 2. checkConflict(time) - kiểm tra xung đột thời gian
     * 3. [time conflict] -> trả về thông tin xung đột
     * 4. [no conflict] -> findGroupMeeting() 
     *    -> [existing group meeting] -> trả về thông tin group meeting
     *    -> [create normal] -> create() + opt[createReminder()]
     * 
     * Trả về Map chứa:
     * - "status": "SUCCESS" | "CONFLICT" | "GROUP_MEETING_FOUND"
     * - "appointment": appointment đã tạo (nếu SUCCESS)
     * - "conflictWith": tên cuộc hẹn xung đột (nếu CONFLICT)
     * - "conflictAppointmentId": ID cuộc hẹn xung đột (nếu CONFLICT)
     * - "groupMeetingId": ID nhóm họp (nếu GROUP_MEETING_FOUND)
     */
    @Transactional
    public Map<String, Object> requestAddAppointment(String userId, Appointment appointment, 
            List<Map<String, String>> reminderDataList) throws Exception {
        
        Map<String, Object> result = new HashMap<>();

        // BƯỚC 1: validateInput() - Kiểm tra tính hợp lệ
        if (!appointment.checkValid()) {
            throw new IllegalArgumentException("Lịch hẹn không hợp lệ: Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        // BƯỚC 2: Lấy Calendar của User (getCalendar)
        Calendar calendar = calendarRepository.findByUserUserId(userId);
        if (calendar == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch cho người dùng: " + userId);
        }

        // BƯỚC 3: checkConflict(time) - Kiểm tra xung đột thời gian
        Appointment conflicting = calendar.timAppointmentTrungDot(appointment.getStart(), appointment.getEnd());
        if (conflicting != null) {
            // [time conflict] -> warnConflicts()
            result.put("status", "CONFLICT");
            result.put("conflictWith", conflicting.getName());
            result.put("conflictAppointmentId", conflicting.getAppointmentId());
            return result;
        }

        // BƯỚC 4: [no conflict] -> findGroupMeeting()
        GroupMeeting existingGroupMeeting = findGroupMeetingAtTime(appointment.getStart(), appointment.getEnd());
        if (existingGroupMeeting != null) {
            // [existing group meeting] -> askJoinGroupMeeting()
            result.put("status", "GROUP_MEETING_FOUND");
            result.put("groupMeetingId", existingGroupMeeting.getId());
            return result;
        }

        // BƯỚC 5: [create normal appointment] -> create()
        Appointment created = createAndSaveAppointment(calendar, appointment, reminderDataList);
        
        result.put("status", "SUCCESS");
        result.put("appointment", created);
        return result;
    }

    /**
     * =========================================================================
     * requestAddAppointment với thời gian mới (choose new time)
     * =========================================================================
     * Theo Sequence Diagram:
     * [choose new time] -> selectNewTime() -> requestAddAppointment(user, updatedDetails)
     */
    @Transactional
    public Appointment requestAddWithNewTime(String userId, Appointment appointment,
            List<Map<String, String>> reminderDataList) throws Exception {
        
        if (!appointment.checkValid()) {
            throw new IllegalArgumentException("Lịch hẹn không hợp lệ: Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        Calendar calendar = calendarRepository.findByUserUserId(userId);
        if (calendar == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch cho người dùng: " + userId);
        }

        // Kiểm tra xung đột lần nữa với thời gian mới
        Appointment conflicting = calendar.timAppointmentTrungDot(appointment.getStart(), appointment.getEnd());
        if (conflicting != null) {
            throw new IllegalArgumentException("Vẫn còn xung đột với cuộc hẹn: " + conflicting.getName());
        }

        return createAndSaveAppointment(calendar, appointment, reminderDataList);
    }

    /**
     * =========================================================================
     * replaceAndSave(user, details) - Thay thế cuộc hẹn cũ
     * =========================================================================
     * Theo Sequence Diagram:
     * [replace old appointment] -> replaceAndSave(user, details) 
     *   -> replace() + opt[createReminder()]
     */
    @Transactional
    public Appointment replaceAndSave(String userId, String oldAppointmentId, 
            Appointment newAppointment, List<Map<String, String>> reminderDataList) throws Exception {
        
        if (!newAppointment.checkValid()) {
            throw new IllegalArgumentException("Lịch hẹn không hợp lệ: Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        Calendar calendar = calendarRepository.findByUserUserId(userId);
        if (calendar == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch cho người dùng: " + userId);
        }

        // Xóa cuộc hẹn cũ (replace)
        Appointment oldAppointment = appointmentRepository.findById(oldAppointmentId).orElse(null);
        if (oldAppointment != null) {
            calendar.xoaAppointment(oldAppointment);
            appointmentRepository.deleteById(oldAppointmentId);
        }

        // Tạo cuộc hẹn mới thay thế
        return createAndSaveAppointment(calendar, newAppointment, reminderDataList);
    }

    /**
     * =========================================================================
     * Logic tạo + lưu appointment chung (được dùng trong nhiều flow)
     * =========================================================================
     * create() + opt[reminders selected] createReminder()
     */
    private Appointment createAndSaveAppointment(Calendar calendar, Appointment appointment,
            List<Map<String, String>> reminderDataList) {
        
        // Tạo ID mới
        if (appointment.getAppointmentId() == null || appointment.getAppointmentId().isEmpty()) {
            appointment.setAppointmentId("APP_" + UUID.randomUUID().toString().substring(0, 8));
        }

        // create() - Gán calendar và lưu
        appointment.setCalendar(calendar);
        appointment = appointmentRepository.save(appointment);

        // opt [reminders selected] -> createReminder()
        if (reminderDataList != null && !reminderDataList.isEmpty()) {
            for (Map<String, String> remData : reminderDataList) {
                Reminder reminder = new Reminder();
                reminder.setReminderId("REM_" + UUID.randomUUID().toString().substring(0, 8));
                reminder.setRemindAt(remData.get("remindAt"));
                reminder.setType(remData.getOrDefault("type", "NOTIFICATION"));
                reminder.setAppointment(appointment);

                // Validate reminder trước khi lưu
                if (reminder.checkValid(appointment)) {
                    reminderRepository.save(reminder);
                    appointment.ThemReminder(reminder);
                }
            }
        }

        // Cập nhật calendar
        calendar.themAppointment(appointment);
        calendarRepository.save(calendar);

        return appointment;
    }

    /**
     * Get appointment by ID
     */
    public Appointment getAppointmentById(String appointmentId) {
        return appointmentRepository.findById(appointmentId).orElse(null);
    }

    /**
     * Update appointment
     */
    @Transactional
    public Appointment updateAppointment(String appointmentId, Appointment updatedAppointment) throws Exception {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc hẹn"));

        // Validate appointment
        if (!updatedAppointment.checkValid()) {
            throw new IllegalArgumentException("Cuộc hẹn không hợp lệ: Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        // Check for conflicts with other appointments (excluding current one)
        List<Appointment> calendarAppointments = appointment.getCalendar().getAppointments();
        if (calendarAppointments != null) {
            for (Appointment existing : calendarAppointments) {
                if (!existing.getAppointmentId().equals(appointmentId)) {
                    if (updatedAppointment.CheckTrung(existing)) {
                        throw new IllegalArgumentException("Thời gian cuộc hẹn bị xung đột với: " + existing.getName());
                    }
                }
            }
        }

        // Update fields
        appointment.setName(updatedAppointment.getName());
        appointment.setLocation(updatedAppointment.getLocation());
        appointment.setStart(updatedAppointment.getStart());
        appointment.setEnd(updatedAppointment.getEnd());

        return appointmentRepository.save(appointment);
    }

    /**
     * Delete appointment
     */
    @Transactional
    public void deleteAppointment(String appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment != null) {
            Calendar calendar = appointment.getCalendar();
            if (calendar != null) {
                calendar.xoaAppointment(appointment);
                calendarRepository.save(calendar);
            }
            appointmentRepository.deleteById(appointmentId);
        }
    }

    /**
     * Add reminder to appointment
     */
    @Transactional
    public Reminder addReminder(String appointmentId, Reminder reminder) throws Exception {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc hẹn"));

        // Validate reminder
        reminder.setAppointment(appointment);
        if (!reminder.checkValid(appointment)) {
            throw new IllegalArgumentException("Nhắc nhở không hợp lệ: Thời gian nhắc phải trước khi cuộc hẹn kết thúc");
        }

        // Generate reminder ID if not provided
        if (reminder.getReminderId() == null || reminder.getReminderId().isEmpty()) {
            reminder.setReminderId("REM_" + UUID.randomUUID().toString());
        }

        reminder = reminderRepository.save(reminder);
        appointment.ThemReminder(reminder);
        appointmentRepository.save(appointment);

        return reminder;
    }

    /**
     * Get reminders for appointment
     */
    public List<Reminder> getRemindersByAppointmentId(String appointmentId) {
        return reminderRepository.findByAppointmentAppointmentId(appointmentId);
    }

    /**
     * Delete reminder
     */
    @Transactional
    public void deleteReminder(String reminderId) {
        Reminder reminder = reminderRepository.findById(reminderId).orElse(null);
        if (reminder != null) {
            Appointment appointment = reminder.getAppointment();
            if (appointment != null && appointment.getReminders() != null) {
                appointment.getReminders().remove(reminder);
                appointmentRepository.save(appointment);
            }
            reminderRepository.deleteById(reminderId);
        }
    }

    /**
     * =============================================
     * findGroupMeeting() - Tìm cuộc họp nhóm
     * =============================================
     * Theo Sequence Diagram: findGroupMeeting()
     * Tìm GroupMeeting có cùng thời gian
     */
    public GroupMeeting findGroupMeetingAtTime(String start, String end) {
        List<Appointment> groupApps = appointmentRepository.findByGroupMeetingIsNotNullAndStartAndEnd(start, end);
        if (groupApps != null && !groupApps.isEmpty()) {
            return groupApps.get(0).getGroupMeeting();
        }
        return null;
    }

    /**
     * =============================================
     * requestJoinGroupMeeting() - Gia nhập cuộc họp nhóm
     * =============================================
     * Theo Sequence Diagram:
     * confirmJoin() -> requestJoinGroupMeeting() -> addParticipant(user) -> joined()
     */
    @Transactional
    public Appointment joinGroupMeeting(String userId, Long groupMeetingId, 
            List<Map<String, String>> reminderDataList) throws Exception {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        
        GroupMeeting groupMeeting = groupMeetingRepository.findById(groupMeetingId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc họp nhóm"));

        Calendar calendar = calendarRepository.findByUserUserId(userId);
        if (calendar == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch cho người dùng: " + userId);
        }

        // addParticipant(user) - Thêm người tham gia vào GroupMeeting
        groupMeeting.ThemParticipant(user);
        groupMeetingRepository.save(groupMeeting);

        // Tạo Appointment cho người dùng này - lấy thông tin từ cuộc hẹn mẫu
        Appointment sampleApp = groupMeeting.getAppointments().get(0);
        
        Appointment newApp = new Appointment();
        newApp.setAppointmentId("APP_G_" + UUID.randomUUID().toString().substring(0, 8));
        newApp.setName(sampleApp.getName());
        newApp.setLocation(sampleApp.getLocation());
        newApp.setStart(sampleApp.getStart());
        newApp.setEnd(sampleApp.getEnd());
        newApp.setCalendar(calendar);
        newApp.setGroupMeeting(groupMeeting);

        // Kiểm tra xung đột cá nhân trước khi gia nhập
        Appointment conflicting = calendar.timAppointmentTrungDot(newApp.getStart(), newApp.getEnd());
        if (conflicting != null) {
            throw new IllegalArgumentException("Không thể gia nhập: Thời gian xung đột với cuộc hẹn hiện tại của bạn: " + conflicting.getName());
        }

        newApp = appointmentRepository.save(newApp);

        // opt [reminders selected] -> createReminder()
        if (reminderDataList != null && !reminderDataList.isEmpty()) {
            for (Map<String, String> remData : reminderDataList) {
                Reminder reminder = new Reminder();
                reminder.setReminderId("REM_" + UUID.randomUUID().toString().substring(0, 8));
                reminder.setRemindAt(remData.get("remindAt"));
                reminder.setType(remData.getOrDefault("type", "NOTIFICATION"));
                reminder.setAppointment(newApp);

                if (reminder.checkValid(newApp)) {
                    reminderRepository.save(reminder);
                    newApp.ThemReminder(reminder);
                }
            }
        }

        calendar.themAppointment(newApp);
        calendarRepository.save(calendar);

        return newApp;
    }

    /**
     * =============================================
     * createGroupMeeting() - Tạo cuộc họp nhóm mới
     * =============================================
     */
    @Transactional
    public Appointment createGroupMeeting(String userId, Appointment appointment,
            List<Map<String, String>> reminderDataList) throws Exception {
        
        if (!appointment.checkValid()) {
            throw new IllegalArgumentException("Lịch hẹn không hợp lệ: Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        Calendar calendar = calendarRepository.findByUserUserId(userId);
        if (calendar == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch cho người dùng: " + userId);
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));

        // 1. Tạo GroupMeeting entity mới
        GroupMeeting groupMeeting = new GroupMeeting();
        groupMeeting.setParticipants(new ArrayList<>());
        groupMeeting.ThemParticipant(user);
        groupMeeting = groupMeetingRepository.save(groupMeeting);
        
        // 2. Gán GroupMeeting cho Appointment
        appointment.setGroupMeeting(groupMeeting);
        
        // 3. Tạo Appointment
        return createAndSaveAppointment(calendar, appointment, reminderDataList);
    }
}
