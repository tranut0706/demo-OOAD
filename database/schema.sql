-- =====================================================
-- CƠ SỞ DỮ LIỆU SQL SERVER
-- Hệ Thống Quản Lý Lịch Hẹn (Appointment Management)
-- Theo đúng Class Diagram & Entity Java
-- =====================================================

-- Tạo Cơ sở dữ liệu (bỏ comment nếu chưa có database)
-- CREATE DATABASE AppointmentDB;
-- GO

USE AppointmentDB;
GO

-- =====================================================
-- XÓA BẢNG CŨ (nếu có) - Chạy phần này khi cần RESET database
-- Thứ tự xóa: bảng con trước, bảng cha sau (tránh lỗi khóa ngoại)
-- =====================================================
IF OBJECT_ID('reminders', 'U') IS NOT NULL DROP TABLE reminders;
IF OBJECT_ID('group_meeting_participants', 'U') IS NOT NULL DROP TABLE group_meeting_participants;
IF OBJECT_ID('appointments', 'U') IS NOT NULL DROP TABLE appointments;
IF OBJECT_ID('group_meetings', 'U') IS NOT NULL DROP TABLE group_meetings;
IF OBJECT_ID('calendars', 'U') IS NOT NULL DROP TABLE calendars;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;

-- Xóa Views cũ (nếu có)
IF OBJECT_ID('v_CuocHenNguoiDung', 'V') IS NOT NULL DROP VIEW v_CuocHenNguoiDung;
IF OBJECT_ID('v_CuocHenSapToi', 'V') IS NOT NULL DROP VIEW v_CuocHenSapToi;
IF OBJECT_ID('v_ThanhVienCuocHopNhom', 'V') IS NOT NULL DROP VIEW v_ThanhVienCuocHopNhom;
IF OBJECT_ID('v_NhacNhoKemCuocHen', 'V') IS NOT NULL DROP VIEW v_NhacNhoKemCuocHen;

-- Xóa Stored Procedures cũ (nếu có)
IF OBJECT_ID('sp_LayDanhSachCuocHen', 'P') IS NOT NULL DROP PROCEDURE sp_LayDanhSachCuocHen;
IF OBJECT_ID('sp_LayCuocHenTheoKhoangThoiGian', 'P') IS NOT NULL DROP PROCEDURE sp_LayCuocHenTheoKhoangThoiGian;
IF OBJECT_ID('sp_KiemTraXungDot', 'P') IS NOT NULL DROP PROCEDURE sp_KiemTraXungDot;
IF OBJECT_ID('sp_LayCuocHopNhomSapToi', 'P') IS NOT NULL DROP PROCEDURE sp_LayCuocHopNhomSapToi;
IF OBJECT_ID('sp_LayDanhSachNguoiThamGia', 'P') IS NOT NULL DROP PROCEDURE sp_LayDanhSachNguoiThamGia;
GO

PRINT N'✅ Đã xóa bảng/view/procedure cũ thành công!'
GO

-- =====================================================
-- BẢNG NGƯỜI DÙNG (Users)
-- Tương ứng Entity: User.java
-- Thuộc tính theo Class Diagram: UserID, Name
-- Mở rộng thêm: username, password cho chức năng đăng nhập
-- =====================================================
CREATE TABLE users (
    user_id NVARCHAR(50) PRIMARY KEY,           -- Mã người dùng (VD: USER_abc12345)
    username NVARCHAR(100) NOT NULL UNIQUE,      -- Tên đăng nhập (duy nhất)
    password NVARCHAR(255) NOT NULL,             -- Mật khẩu
    name NVARCHAR(255) NOT NULL                  -- Họ tên đầy đủ (hỗ trợ tiếng Việt Unicode)
);

-- Chỉ mục tìm kiếm theo tên đăng nhập
CREATE INDEX idx_users_username ON users(username);

-- =====================================================
-- BẢNG LỊCH (Calendars)
-- Tương ứng Entity: Calendar.java
-- Quan hệ: User 1 -- 1 Calendar (Mỗi người dùng có 1 lịch)
-- Thuộc tính: appointments (danh sách cuộc hẹn, quan hệ OneToMany)
-- Phương thức: ThemAppointment, XoaAppointment, TimAppointmentTrungDot
-- =====================================================
CREATE TABLE calendars (
    id BIGINT PRIMARY KEY IDENTITY(1,1),        -- Mã lịch (tự tăng)
    user_id NVARCHAR(50) NOT NULL UNIQUE,        -- Khóa ngoại đến bảng người dùng
    CONSTRAINT FK_calendars_users
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE                        -- Xóa người dùng thì xóa lịch
);

-- Chỉ mục tìm kiếm theo người dùng
CREATE INDEX idx_calendars_user_id ON calendars(user_id);

-- =====================================================
-- BẢNG CUỘC HỌP NHÓM (Group Meetings)
-- Tương ứng Entity: GroupMeeting.java
-- Thuộc tính theo Class Diagram: participants (danh sách người tham gia)
-- Phương thức: ThemParticipant, CheckNameandDuration
-- =====================================================
CREATE TABLE group_meetings (
    id BIGINT PRIMARY KEY IDENTITY(1,1)         -- Mã cuộc họp nhóm (tự tăng)
);

-- =====================================================
-- BẢNG CUỘC HẸN (Appointments)
-- Tương ứng Entity: Appointment.java
-- Thuộc tính theo Class Diagram:
--   appointmentID, name, location, start (datetime), end (datetime)
-- Phương thức: checkValid, getDuration, CheckTrung, ThemReminder
-- Quan hệ:
--   Calendar 1 -- 0..* Appointment (Mỗi lịch có nhiều cuộc hẹn)
--   GroupMeeting 1 -- 0..* Appointment (Mỗi cuộc họp nhóm có nhiều cuộc hẹn)
-- =====================================================
CREATE TABLE appointments (
    appointment_id NVARCHAR(50) PRIMARY KEY,     -- Mã cuộc hẹn (VD: APP_abc12345)
    name NVARCHAR(255) NOT NULL,                 -- Tên cuộc hẹn
    location NVARCHAR(255),                      -- Địa điểm (không bắt buộc)
    start_time NVARCHAR(50) NOT NULL,            -- Thời gian bắt đầu (định dạng ISO 8601)
    end_time NVARCHAR(50) NOT NULL,              -- Thời gian kết thúc (định dạng ISO 8601)
    calendar_id BIGINT NOT NULL,                 -- Khóa ngoại đến bảng lịch
    group_meeting_id BIGINT,                     -- Khóa ngoại đến bảng cuộc họp nhóm (có thể NULL)
    CONSTRAINT FK_appointments_calendars
        FOREIGN KEY (calendar_id) REFERENCES calendars(id)
        ON DELETE CASCADE,                       -- Xóa lịch thì xóa cuộc hẹn
    CONSTRAINT FK_appointments_group_meetings
        FOREIGN KEY (group_meeting_id) REFERENCES group_meetings(id)
);

-- Chỉ mục tìm kiếm theo lịch
CREATE INDEX idx_appointments_calendar_id ON appointments(calendar_id);
-- Chỉ mục tìm kiếm theo cuộc họp nhóm
CREATE INDEX idx_appointments_group_meeting_id ON appointments(group_meeting_id);
-- Chỉ mục tìm kiếm theo thời gian bắt đầu và kết thúc
CREATE INDEX idx_appointments_start_end ON appointments(start_time, end_time);

-- =====================================================
-- BẢNG NHẮC NHỞ (Reminders)
-- Tương ứng Entity: Reminder.java
-- Thuộc tính theo Class Diagram:
--   ReminderID, RemindAt (DateTime), Type (loại nhắc nhở)
-- Phương thức: checkValid (kiểm tra tính hợp lệ)
-- Quan hệ: Appointment 1 -- 0..* Reminder
-- =====================================================
CREATE TABLE reminders (
    reminder_id NVARCHAR(50) PRIMARY KEY,        -- Mã nhắc nhở (VD: REM_abc12345)
    remind_at NVARCHAR(50) NOT NULL,             -- Thời gian nhắc (định dạng ISO 8601)
    type NVARCHAR(50),                           -- Loại nhắc nhở: NOTIFICATION, EMAIL, SMS
    appointment_id NVARCHAR(50) NOT NULL,         -- Khóa ngoại đến bảng cuộc hẹn
    CONSTRAINT FK_reminders_appointments
        FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
        ON DELETE CASCADE                        -- Xóa cuộc hẹn thì xóa nhắc nhở
);

-- Chỉ mục tìm kiếm theo cuộc hẹn
CREATE INDEX idx_reminders_appointment_id ON reminders(appointment_id);

-- =====================================================
-- BẢNG NGƯỜI THAM GIA CUỘC HỌP NHÓM
-- (Group Meeting Participants - Bảng trung gian ManyToMany)
-- Quan hệ theo Class Diagram: GroupMeeting 0..* -- 0..* User
-- =====================================================
CREATE TABLE group_meeting_participants (
    group_meeting_id BIGINT NOT NULL,             -- Khóa ngoại đến bảng cuộc họp nhóm
    user_id NVARCHAR(50) NOT NULL,                -- Khóa ngoại đến bảng người dùng
    PRIMARY KEY (group_meeting_id, user_id),      -- Khóa chính kết hợp (mỗi cặp duy nhất)
    CONSTRAINT FK_gmp_group_meetings
        FOREIGN KEY (group_meeting_id) REFERENCES group_meetings(id)
        ON DELETE CASCADE,                        -- Xóa cuộc họp thì xóa người tham gia
    CONSTRAINT FK_gmp_users
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE                         -- Xóa người dùng thì xóa khỏi nhóm
);

-- Chỉ mục tìm kiếm theo cuộc họp nhóm
CREATE INDEX idx_gmp_group_meeting_id ON group_meeting_participants(group_meeting_id);
-- Chỉ mục tìm kiếm theo người dùng
CREATE INDEX idx_gmp_user_id ON group_meeting_participants(user_id);

-- =====================================================
-- THỦ TỤC LƯU TRỮ (Stored Procedures)
-- =====================================================

-- Lấy tất cả cuộc hẹn của một lịch
GO
CREATE PROCEDURE sp_LayDanhSachCuocHen
    @MaLich BIGINT
AS
BEGIN
    SELECT * FROM appointments
    WHERE calendar_id = @MaLich
    ORDER BY start_time ASC;
END;
GO

-- Lấy cuộc hẹn theo khoảng thời gian
CREATE PROCEDURE sp_LayCuocHenTheoKhoangThoiGian
    @MaLich BIGINT,
    @ThoiGianBatDau NVARCHAR(50),
    @ThoiGianKetThuc NVARCHAR(50)
AS
BEGIN
    SELECT * FROM appointments
    WHERE calendar_id = @MaLich
    AND start_time >= @ThoiGianBatDau
    AND end_time <= @ThoiGianKetThuc
    ORDER BY start_time ASC;
END;
GO

-- Kiểm tra xung đột thời gian cuộc hẹn
-- Tương ứng: CheckTrung() trong Appointment, checkConflict() trong Sequence Diagram
CREATE PROCEDURE sp_KiemTraXungDot
    @MaLich BIGINT,
    @ThoiGianBatDau NVARCHAR(50),
    @ThoiGianKetThuc NVARCHAR(50)
AS
BEGIN
    SELECT COUNT(*) AS SoLuongXungDot FROM appointments
    WHERE calendar_id = @MaLich
    AND (
        (start_time < @ThoiGianKetThuc AND end_time > @ThoiGianBatDau)
    );
END;
GO

-- Lấy cuộc họp nhóm sắp tới
CREATE PROCEDURE sp_LayCuocHopNhomSapToi
    @SoNgay INT = 30
AS
BEGIN
    SELECT gm.id AS MaCuocHopNhom,
           a.name AS TenCuocHop,
           a.start_time AS ThoiGianBatDau,
           a.end_time AS ThoiGianKetThuc,
           a.location AS DiaDiem
    FROM group_meetings gm
    JOIN appointments a ON a.group_meeting_id = gm.id
    WHERE a.start_time >= CONVERT(NVARCHAR(50), GETDATE(), 126)
    GROUP BY gm.id, a.name, a.start_time, a.end_time, a.location
    ORDER BY a.start_time ASC;
END;
GO

-- Lấy danh sách người tham gia cuộc họp nhóm
-- Tương ứng: participants trong GroupMeeting
CREATE PROCEDURE sp_LayDanhSachNguoiThamGia
    @MaCuocHopNhom BIGINT
AS
BEGIN
    SELECT
        gmp.group_meeting_id AS MaCuocHopNhom,
        gmp.user_id AS MaNguoiDung,
        u.username AS TenDangNhap,
        u.name AS HoTen
    FROM group_meeting_participants gmp
    JOIN users u ON gmp.user_id = u.user_id
    WHERE gmp.group_meeting_id = @MaCuocHopNhom
    ORDER BY u.name;
END;
GO

-- =====================================================
-- KHUNG NHÌN (Views)
-- =====================================================

-- Khung nhìn: Cuộc hẹn của người dùng
CREATE VIEW v_CuocHenNguoiDung AS
SELECT
    u.user_id AS MaNguoiDung,
    u.username AS TenDangNhap,
    u.name AS HoTen,
    a.appointment_id AS MaCuocHen,
    a.name AS TenCuocHen,
    a.location AS DiaDiem,
    a.start_time AS ThoiGianBatDau,
    a.end_time AS ThoiGianKetThuc
FROM users u
JOIN calendars c ON u.user_id = c.user_id
JOIN appointments a ON c.id = a.calendar_id;
GO

-- Khung nhìn: Cuộc hẹn sắp tới
CREATE VIEW v_CuocHenSapToi AS
SELECT
    a.appointment_id AS MaCuocHen,
    a.name AS TenCuocHen,
    a.location AS DiaDiem,
    a.start_time AS ThoiGianBatDau,
    a.end_time AS ThoiGianKetThuc,
    c.user_id AS MaNguoiDung,
    u.username AS TenDangNhap,
    u.name AS HoTen,
    CASE
        WHEN a.group_meeting_id IS NOT NULL THEN N'Họp nhóm'
        ELSE N'Cá nhân'
    END AS LoaiCuocHen
FROM appointments a
JOIN calendars c ON a.calendar_id = c.id
JOIN users u ON c.user_id = u.user_id;
GO

-- Khung nhìn: Thành viên cuộc họp nhóm
CREATE VIEW v_ThanhVienCuocHopNhom AS
SELECT
    gm.id AS MaCuocHopNhom,
    gmp.user_id AS MaNguoiDung,
    u.username AS TenDangNhap,
    u.name AS HoTen
FROM group_meetings gm
JOIN group_meeting_participants gmp ON gm.id = gmp.group_meeting_id
JOIN users u ON gmp.user_id = u.user_id;
GO

-- Khung nhìn: Nhắc nhở kèm thông tin cuộc hẹn
CREATE VIEW v_NhacNhoKemCuocHen AS
SELECT
    r.reminder_id AS MaNhacNho,
    r.remind_at AS ThoiGianNhac,
    r.type AS LoaiNhacNho,
    a.appointment_id AS MaCuocHen,
    a.name AS TenCuocHen,
    a.start_time AS ThoiGianBatDau,
    a.end_time AS ThoiGianKetThuc,
    c.user_id AS MaNguoiDung
FROM reminders r
JOIN appointments a ON r.appointment_id = a.appointment_id
JOIN calendars c ON a.calendar_id = c.id;
GO

-- =====================================================
-- DỮ LIỆU MẪU (Không bắt buộc)
-- =====================================================

-- Thêm người dùng mẫu
INSERT INTO users (user_id, username, password, name)
VALUES ('USER_testuser', 'testuser', 'matkhau123', N'Người Dùng Thử');

-- Thêm lịch cho người dùng mẫu
INSERT INTO calendars (user_id)
VALUES ('USER_testuser');

-- Thêm cuộc hẹn mẫu
INSERT INTO appointments (appointment_id, name, location, start_time, end_time, calendar_id)
VALUES (
    'APP_test0001',
    N'Họp nhóm OOAD',
    N'Phòng họp A - Tòa nhà chính',
    '2026-04-30T09:00:00',
    '2026-04-30T10:30:00',
    1
);

-- Thêm nhắc nhở mẫu
INSERT INTO reminders (reminder_id, remind_at, type, appointment_id)
VALUES (
    'REM_test0001',
    '2026-04-30T08:45:00',
    'NOTIFICATION',
    'APP_test0001'
);

-- =====================================================
-- KẾT THÚC TẠO CƠ SỞ DỮ LIỆU
-- =====================================================
