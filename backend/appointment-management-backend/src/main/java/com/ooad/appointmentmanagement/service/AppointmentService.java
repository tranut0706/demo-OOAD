package com.ooad.appointmentmanagement.service;

import com.ooad.appointmentmanagement.entity.*;
import com.ooad.appointmentmanagement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * =============================================
 * DỊCH VỤ QUẢN LÝ CUỘC HẸN (AppointmentService)
 * =============================================
 * 
 * Lớp này chứa:
 * - Xử lý logic tạo, cập nhật, xóa cuộc hẹn
 * - Kiểm tra xác thực dữ liệu
 * - Kiểm tra xung đột thời gian
 * - Quản lý nhắc nhở
 * 
 * QUAN TRỌNG: Đây là nơi thực hiện quy trình từ Sequence Diagram
 * 
 * @see Appointment (Entity)
 * @see AppointmentRepository (Data Access)
 * @author OOAD Team
 */
@Service
public class AppointmentService {
    
    // ====== KHAI BÁO DEPENDENCIES (Injection) ======
    
    @Autowired
    private AppointmentRepository appointmentRepository;  // Cơ sở dữ liệu cuộc hẹn
    
    @Autowired
    private CalendarRepository calendarRepository;        // Cơ sở dữ liệu lịch
    
    @Autowired
    private ReminderRepository reminderRepository;        // Cơ sở dữ liệu nhắc nhở
    
    @Autowired
    private UserRepository userRepository;                // Cơ sở dữ liệu người dùng

    /**
     * =============================
     * LẤY DANH SÁCH CUỘC HẸN
     * =============================
     * 
     * Chức năng: Lấy tất cả cuộc hẹn của một người dùng
     * 
     * @param userId - Mã người dùng (ví dụ: "USER001")
     * @return Danh sách tất cả cuộc hẹn của người dùng
     */
    public List<Appointment> getAppointmentsByUserId(String userId) {
        return appointmentRepository.findByCalendarUserUserId(userId);
    }

    /**
     * =========================================================================
     * TẠO CUỘC HẸN MỚI - THEO QUY TRÌNH SEQUENCE DIAGRAM
     * =========================================================================
     * 
     * QUY TRÌNH:
     * 
     * BƯỚC 1: KIỂM TRA TÍNH HỢP LỆ (checkValid)
     *   - Kiểm tra xem thời gian kết thúc có sau thời gian bắt đầu không
     *   - Nếu KHÔNG → Ném lỗi (Invalid)
     * 
     * BƯỚC 2: GỌI LẤY LỊCH CỦA NGƯỜI DÙNG (getCalendar)
     *   - Lấy lịch từ database
     *   - Nếu không có → Ném lỗi
     * 
     * BƯỚC 3: KIỂM TRA XUNG ĐỘT THỜI GIAN (CheckTrung)
     *   - Duyệt qua tất cả cuộc hẹn hiện có
     *   - Với mỗi cuộc hẹn, check xem có trùng lịch không
     *   - Nếu CÓ trùng → Ném lỗi (Conflict detected)
     * 
     * BƯỚC 4: TẠO CUỘC HẸN (Save)
     *   - Tạo mã ID duy nhất (UUID)
     *   - Gán lịch cho cuộc hẹn
     *   - Lưu vào database
     * 
     * BƯỚC 5: CẬP NHẬT LỊCH (UpdateCalendar)
     *   - Thêm cuộc hẹn vào lịch
     *   - Lưu lịch cập nhật
     * 
     * BƯỚC 6: TRƯỜNG HỢP THÀNH CÔNG
     *   - HTTP 201 Created
     *   - Trả về dữ liệu cuộc hẹn
     * 
     * @param userId - Mã người dùng
     * @param appointment - Dữ liệu cuộc hẹn từ frontend
     * @return Cuộc hẹn đã được tạo (kèm mã số)
     * @throws Exception Nếu dữ liệu không hợp lệ hoặc có xung đột
     */
    @Transactional  // Đảm bảo tính toàn vẹn dữ liệu (all or nothing)
    public Appointment createAppointment(String userId, Appointment appointment) throws Exception {
        
        // ================================
        // BƯỚC 1: KIỂM TRA TÍNH HỢP LỆ
        // ================================
        // Gọi phương thức từ Appointment entity
        if (!appointment.checkValid()) {
            // Lỗi: Thời gian kết thúc phải sau thời gian bắt đầu
            throw new IllegalArgumentException("Invalid appointment: End time must be after start time");
        }

        // ================================
        // BƯỚC 2: LẤY LỊCH CỦA NGƯỜI DÙNG
        // ================================
        Calendar calendar = calendarRepository.findByUserUserId(userId);
        if (calendar == null) {
            // Lỗi: Không tìm thấy lịch
            throw new IllegalArgumentException("Calendar not found for user: " + userId);
        }

        // ================================
        // BƯỚC 3: KIỂM TRA XUNG ĐỘT
        // ================================
        // Lấy danh sách cuộc hẹn hiện có
        List<Appointment> existingAppointments = calendar.getAppointments();
        if (existingAppointments != null) {
            // Duyệt qua từng cuộc hẹn
            for (Appointment existing : existingAppointments) {
                // Kiểm tra xem có trùng lịch không
                // CheckTrung() trả về TRUE nếu có xung đột
                if (appointment.CheckTrung(existing)) {
                    throw new IllegalArgumentException(
                        "Appointment time conflicts with existing appointment: " + existing.getName()
                    );
                }
            }
        }

        // ================================
        // BƯỚC 4: TẠO CUỘC HẸN
        // ================================
        // Nếu chưa có ID, tạo ID mới (UUID)
        if (appointment.getAppointmentId() == null || appointment.getAppointmentId().isEmpty()) {
            appointment.setAppointmentId("APP_" + UUID.randomUUID().toString());
        }

        // Gán lịch cho cuộc hẹn
        appointment.setCalendar(calendar);
        
        // Lưu cuộc hẹn vào database
        appointment = appointmentRepository.save(appointment);
        
        // ================================
        // BƯỚC 5: CẬP NHẬT LỊCH
        // ================================
        // Thêm cuộc hẹn vào danh sách lịch
        calendar.themAppointment(appointment);
        // Lưu lịch cập nhật vào database
        calendarRepository.save(calendar);
        
        // ================================
        // BƯỚC 6: TRƯỜNG HỢP THÀNH CÔNG
        // ================================
        // Trả về cuộc hẹn đã được tạo
        // HTTP 201 Created sẽ được gửi từ Controller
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
            .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        // Validate appointment
        if (!updatedAppointment.checkValid()) {
            throw new IllegalArgumentException("Invalid appointment: End time must be after start time");
        }

        // Check for conflicts with other appointments (excluding current one)
        List<Appointment> calendarAppointments = appointment.getCalendar().getAppointments();
        if (calendarAppointments != null) {
            for (Appointment existing : calendarAppointments) {
                if (!existing.getAppointmentId().equals(appointmentId)) {
                    if (updatedAppointment.CheckTrung(existing)) {
                        throw new IllegalArgumentException("Appointment time conflicts with: " + existing.getName());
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
            .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        // Validate reminder
        reminder.setAppointment(appointment);
        if (!reminder.checkValid()) {
            throw new IllegalArgumentException("Invalid reminder: Remind time must be before appointment end time");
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
}
