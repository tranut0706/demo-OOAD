# 📆 CALENDAR MANAGEMENT SYSTEM - COMPLETE SETUP GUIDE

## 📝 Project Overview

**Calendar Management System** là một ứng dụng web hiện đại cho phép người dùng quản lý lịch hẹn cá nhân, tạo cuộc họp nhóm, thiết lập nhắc nhở, kiểm tra xung đột lịch, và tùy chỉnh thông báo theo ý thích.

### **Công Nghệ Sử Dụng:**

- **Backend**: Spring Boot 3.2.3 + Java 21
- **Frontend**: React 18 + Vite
- **Database**: SQL Server
- **API**: RESTful
- **Authentication**: JWT Token

### **3 Chức Năng Chính Đã Bổ Sung:**

1. ✅ **Đăng Nhập/Đăng Ký** - JWT Authentication
2. ✅ **Cuộc Họp Nhóm** - Quản lý thành viên, loại cuộc họp (Virtual/In-Person/Hybrid)
3. ✅ **Tùy Chọn Thông Báo** - Bật/tắt từng loại thông báo, đặt giờ yên tĩnh

---

## 🏗️ KIẾN TRÚC ỨNG DỤNG

```
┌─────────────────────────────────────────────────────────────┐
│                    Frontend (React)                         │
│  Port 3000 | Vite Dev Server | UI Components               │
└────────────────────┬────────────────────────────────────────┘
                     │ HTTP/REST
┌────────────────────▼────────────────────────────────────────┐
│                   API Gateway                              │
│              CORS Enabled (Port 8080)                      │
└────────────────────┬────────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────────┐
│              Backend (Spring Boot)                         │
│  Controllers → Services → Repositories                    │
└────────────────────┬────────────────────────────────────────┘
                     │ JDBC
┌────────────────────▼────────────────────────────────────────┐
│           SQL Server Database (CalendarDB)                 │
│  Users | Calendars | Appointments | GroupMeetings | etc   │
└─────────────────────────────────────────────────────────────┘
```

---

## 🚀 QUICK START (Bắt Đầu Nhanh)

### **Bước 1: Setup Database**

```bash
# Mở SQL Server Management Studio hoặc Azure Data Studio
# Chạy script:

CREATE DATABASE CalendarDB;
USE CalendarDB;
```

Sau đó copy toàn bộ nội dung từ `database/schema.sql` vào Query và chạy.

### **Bước 2: Setup Backend**

```bash
cd backend

# Tạo directories (nếu chưa có)
mkdir -p src/main/java/com/ooad/{entity,dto,controller,service,repository,config,util}
mkdir -p src/main/resources
mkdir -p src/test/java/com/ooad

# Copy pom.xml từ FULL_PROJECT_SETUP.md
# Copy application.properties từ FULL_PROJECT_SETUP.md
# Copy tất cả Java files từ BACKEND_COMPLETE_GUIDE.md vào đúng thư mục

# Cài đặt dependencies
mvn clean install

# Chạy application
mvn spring-boot:run
```

**Backend chạy tại:** `http://localhost:8080/api`

### **Bước 3: Setup Frontend**

```bash
cd frontend

# Copy package.json và vite.config.js từ FULL_PROJECT_SETUP.md
# Copy tất cả React files từ FRONTEND_COMPLETE_GUIDE.md

# Cài đặt dependencies
npm install

# Chạy dev server
npm run dev
```

**Frontend chạy tại:** `http://localhost:3000`

---

## 📊 DATABASE SCHEMA

### **Main Tables:**

| Table                        | Purpose                      |
| ---------------------------- | ---------------------------- |
| **Users**                    | Lưu trữ thông tin người dùng |
| **Calendars**                | Lịch cá nhân của mỗi user    |
| **Appointments**             | Cuộc hẹn cá nhân             |
| **Reminders**                | Nhắc nhở cho cuộc hẹn        |
| **GroupMeetings**            | Cuộc họp nhóm                |
| **GroupMeetingParticipants** | Thành viên tham gia cuộc họp |
| **NotificationPreferences**  | Tùy chọn thông báo của user  |

---

## 🔐 API ENDPOINTS

### **Authentication**

```
POST   /api/auth/signup              - Đăng ký tài khoản mới
POST   /api/auth/login               - Đăng nhập
```

### **Appointments**

```
POST   /api/appointments/calendar/{calendarId}                    - Tạo cuộc hẹn
GET    /api/appointments/calendar/{calendarId}                    - Lấy tất cả cuộc hẹn
GET    /api/appointments/calendar/{calendarId}/range              - Lấy theo khoảng thời gian
PUT    /api/appointments/{appointmentId}                          - Cập nhật cuộc hẹn
DELETE /api/appointments/{appointmentId}                          - Xóa cuộc hẹn
```

### **Group Meetings**

```
POST   /api/group-meetings                    - Tạo cuộc họp nhóm
GET    /api/group-meetings/{meetingId}        - Lấy chi tiết cuộc họp
GET    /api/group-meetings/upcoming           - Lấy các cuộc họp sắp tới
PUT    /api/group-meetings/{meetingId}        - Cập nhật cuộc họp
DELETE /api/group-meetings/{meetingId}        - Xóa cuộc họp
```

### **Reminders**

```
POST   /api/reminders/appointment/{appointmentId}     - Tạo nhắc nhở
DELETE /api/reminders/{reminderId}                    - Xóa nhắc nhở
GET    /api/reminders/pending                         - Lấy nhắc nhở chưa gửi
POST   /api/reminders/{reminderId}/notify             - Đánh dấu đã gửi
```

### **Notifications**

```
GET    /api/notifications/preferences/{userId}       - Lấy tùy chọn thông báo
PUT    /api/notifications/preferences/{userId}       - Cập nhật tùy chọn
```

---

## 🔍 CÁC CHỨC NĂNG CHI TIẾT

### **1. Đăng Nhập/Đăng Ký (Login/Signup)**

**Quy trình:**

1. Người dùng nhập thông tin (username, password, email, name, phone)
2. Backend validate dữ liệu
3. Tạo User mới + Calendar + NotificationPreferences
4. Trả về JWT Token
5. Frontend lưu token vào localStorage
6. Token được gửi kèm mỗi request (Authorization header)

**Bảo mật:**

- Mật khẩu được hash bằng BCrypt trước khi lưu
- JWT Token có expiration time (86400000ms = 24 giờ)
- CORS được bảo vệ (chỉ cho phép localhost:3000)

### **2. Cuộc Họp Nhóm (Group Meeting)**

**Quy trình tạo cuộc họp:**

1. User điền form (title, description, date/time, location, meeting link)
2. Chọn loại cuộc họp: VIRTUAL (🌐) / IN_PERSON (🏢) / HYBRID (🔀)
3. Chọn danh sách participants
4. Backend tạo GroupMeeting record
5. Backend tạo GroupMeetingParticipant records với status = INVITED
6. Participants có thể ACCEPT/DECLINE/TENTATIVE

**Features:**

- ✅ Tạo, sửa, xóa cuộc họp
- ✅ Quản lý thành viên (thêm/xóa participants)
- ✅ Tracking trạng thái tham gia (Invited, Accepted, Declined, Tentative)
- ✅ Lưu meeting link (cho virtual meetings)
- ✅ Notification khi có lời mời cuộc họp

### **3. Tùy Chọn Thông Báo (Notification Preferences)**

**Tùy chọn:**

| Tùy Chọn              | Mặc Định    | Tác Dụng                                   |
| --------------------- | ----------- | ------------------------------------------ |
| Appointment Reminders | ON          | Nhắc nhở cuộc hẹn sắp tới                  |
| Group Meeting Invites | ON          | Thông báo lời mời cuộc họp                 |
| Conflict Detection    | ON          | Cảnh báo xung đột lịch                     |
| Notification Sound    | ON          | Bật âm báo thông báo                       |
| Email Notifications   | OFF         | Gửi thông báo qua email                    |
| Push Notifications    | ON          | Thông báo trên browser/mobile              |
| In-App Notifications  | ON          | Thông báo trong ứng dụng                   |
| Quiet Hours           | 22:00-08:00 | Không làm phiền trong khoảng thời gian này |

**Khi thay đổi tùy chọn:**

- Thay đổi lưu ngay vào database
- Áp dụng cho tất cả thông báo sau đó
- User có thể bất cứ lúc nào chỉnh sửa

---

## 📱 UI/UX COMPONENTS

### **Trang Chính (Dashboard)**

```
┌─────────────────────────────────────────────────────┐
│ 📆 Calendar Management System     [Appointments]  │
│                                    [Meetings]      │
│                                    [Settings]      │
│                                    [Logout]        │
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ ➕ Create New Appointment                          │
│ ┌─────────────────────────────────────────────┐   │
│ │ Title: [________________]                   │   │
│ │ Location: [________________]                │   │
│ │ Start: [________________]                   │   │
│ │ End: [________________]                     │   │
│ │ Description: [________________]             │   │
│ │           [Create Appointment]              │   │
│ └─────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 📋 Your Appointments                               │
│ ┌─────────────────────────────────────────────┐   │
│ │ Meeting with John                           │   │
│ │ Location: Office Room 201                   │   │
│ │ Start: 2024-01-15 10:00 AM                  │   │
│ │ End: 2024-01-15 11:00 AM                    │   │
│ │ Notes: Discuss project status               │   │
│ │                    [Delete]                 │   │
│ └─────────────────────────────────────────────┘   │
│ ┌─────────────────────────────────────────────┐   │
│ │ Team Standup                                │   │
│ │ Location: Virtual                           │   │
│ │ Start: 2024-01-15 3:00 PM                   │   │
│ │ End: 2024-01-15 3:30 PM                     │   │
│ │                    [Delete]                 │   │
│ └─────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘
```

### **Trang Group Meetings**

```
┌─────────────────────────────────────────────────────┐
│ 👥 Group Meetings                                  │
│ ┌─────────────────────────────────────────────┐   │
│ │ 🌐 Virtual Standup Meeting                 │   │
│ │ Description: Daily team sync                │   │
│ │ Start: 2024-01-15 9:00 AM                   │   │
│ │ End: 2024-01-15 9:30 AM                     │   │
│ │ Link: https://meet.google.com/xyz...        │   │
│ │ Participants: 5                             │   │
│ │                    [Delete]                 │   │
│ └─────────────────────────────────────────────┘   │
│ ┌─────────────────────────────────────────────┐   │
│ │ 🏢 Project Review Meeting                  │   │
│ │ Description: Q1 project status review       │   │
│ │ Start: 2024-01-15 2:00 PM                   │   │
│ │ End: 2024-01-15 3:30 PM                     │   │
│ │ Location: Conference Room A                 │   │
│ │ Participants: 8                             │   │
│ │                    [Delete]                 │   │
│ └─────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘
```

### **Trang Notification Settings**

```
┌─────────────────────────────────────────────────────┐
│ 🔔 Notification Preferences                        │
│                                                    │
│ Notification Types                                │
│ ☑ Appointment Reminders                          │
│ ☑ Group Meeting Invites                          │
│ ☑ Conflict Detection Alerts                      │
│                                                    │
│ Delivery Methods                                  │
│ ☐ Email Notifications                            │
│ ☑ Push Notifications                             │
│ ☑ In-App Notifications                           │
│                                                    │
│ Sound                                             │
│ ☑ Enable Notification Sound                      │
│                                                    │
│ Quiet Hours (Do Not Disturb)                     │
│ Start Time: [22:00]    End Time: [08:00]        │
│                                                    │
│                    [💾 Save Preferences]          │
└─────────────────────────────────────────────────────┘
```

---

## ⚙️ CONFIGURATION

### **Backend Configuration** (`application.properties`)

```properties
# Server
server.port=8080
server.servlet.context-path=/api

# Database - SQL Server
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=CalendarDB;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=YourPassword123!

# JWT
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidationPurposeOnly...
jwt.expiration=86400000  # 24 hours
```

### **Frontend Configuration** (`vite.config.js`)

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    }
  }
}
```

---

## 🧪 TESTING

### **Backend Testing**

```bash
cd backend
mvn test
```

### **Frontend Testing (Optional)**

```bash
cd frontend
npm test
```

---

## 📦 BUILD & DEPLOYMENT

### **Backend Build**

```bash
cd backend
mvn clean package

# JAR file sẽ ở: target/calendar-app-1.0.0.jar
java -jar target/calendar-app-1.0.0.jar
```

### **Frontend Build**

```bash
cd frontend
npm run build

# Output folder: dist/
# Deploy to any static hosting (Vercel, Netlify, etc.)
```

---

## 🐛 TROUBLESHOOTING

### **Issue: Database connection failed**

```
Solution: Kiểm tra SQL Server có chạy, database CalendarDB tồn tại, credentials đúng
```

### **Issue: CORS error từ frontend**

```
Solution: Kiểm tra SecurityConfig.java, CORS ngất allowed origins
```

### **Issue: JWT Token hết hạn**

```
Solution: User phải login lại, hoặc tăng jwt.expiration trong application.properties
```

### **Issue: Appointment conflict không detect**

```
Solution: Kiểm tra Calendar.hasConflict() method, logic so sánh LocalDateTime
```

---

## 📚 FILE STRUCTURE REFERENCE

**Backend:**

```
backend/
├── pom.xml                          # Maven configuration
├── src/main/
│   ├── java/com/ooad/
│   │   ├── CalendarApplication.java # Main entry point
│   │   ├── entity/                  # JPA entities
│   │   ├── dto/                     # Data transfer objects
│   │   ├── controller/              # REST controllers
│   │   ├── service/                 # Business logic
│   │   ├── repository/              # Database access
│   │   ├── config/                  # Spring configuration
│   │   └── util/                    # Utilities
│   └── resources/
│       └── application.properties   # Configuration
└── src/test/                        # Unit tests
```

**Frontend:**

```
frontend/
├── vite.config.js                  # Vite configuration
├── package.json                    # NPM dependencies
└── src/
    ├── main.jsx                    # React entry point
    ├── App.jsx                     # Main component
    ├── index.css                   # Global styles
    ├── components/                 # Reusable components
    ├── pages/                      # Page components
    ├── services/                   # API services
    ├── context/                    # Context API
    └── utils/                      # Utilities
```

---

## 🎯 NEXT STEPS (Bước Tiếp Theo)

### **Phase 2 - Advanced Features**

- [ ] Email notifications (SMTP)
- [ ] Recurring appointments
- [ ] Calendar sharing
- [ ] File attachments
- [ ] Video conferencing integration
- [ ] Mobile app (React Native)

### **Phase 3 - Performance & Security**

- [ ] Caching (Redis)
- [ ] Rate limiting
- [ ] Advanced encryption
- [ ] Two-factor authentication
- [ ] Audit logging

---

## 📞 SUPPORT

Nếu có bất kỳ vấn đề nào, vui lòng kiểm tra:

1. File logs trong backend
2. Browser console (F12) cho frontend
3. SQL Server error messages
4. Application configuration files

---

## 📄 LICENSE

Dự án này được phát triển cho mục đích học tập.

---

**Xin chúc mừng! Ứng dụng Calendar Management System của bạn đã sẵn sàng để sử dụng! 🎉**
