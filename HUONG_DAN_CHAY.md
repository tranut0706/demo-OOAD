# 📅 Hướng Dẫn Chạy Hệ Thống Quản Lý Lịch Hẹn

## ⚠️ Yêu Cầu Cơ Bản

Trước khi bắt đầu, hãy chuẩn bị các công cụ sau:

### 1️⃣ Java Development Kit (JDK)

```bash
# Kiểm tra phiên bản Java (phải từ 11 trở lên)
java -version

# Nếu chưa có, tải từ:
# https://www.oracle.com/java/technologies/javase-jdk11-downloads.html
```

### 2️⃣ Maven (quản lý dependencies cho Java)

```bash
# Kiểm tra phiên bản Maven
mvn -version

# Nếu chưa có, tải từ:
# https://maven.apache.org/download.cgi
```

### 3️⃣ Node.js và npm (cho React frontend)

```bash
# Kiểm tra phiên bản Node.js (phải từ 16 trở lên)
node -v

# Kiểm tra phiên bản npm (phải từ 8 trở lên)
npm -v

# Nếu chưa có, tải từ:
# https://nodejs.org
```

### 4️⃣ SQL Server (cơ sở dữ liệu)

```
Tải từ: https://www.microsoft.com/sql-server/sql-server-downloads
Chọn: SQL Server Express (miễn phí)
```

---

## 🗄️ BƯỚC 1: Chuẩn Bị CƠ SỞ DỮ LIỆU

### Cách 1️⃣: Dùng SQL Server Management Studio (SSMS)

1. **Mở SQL Server Management Studio**
   - Nếu chưa có, tải từ: https://learn.microsoft.com/sql/ssms/download-sql-server-management-studio-ssms

2. **Kết nối tới SQL Server**
   - Server name: `.` hoặc `localhost`
   - Authentication: Windows Authentication

3. **Chạy script tạo database**
   - Mở file: `database/scripts/schema.sql`
   - Nhấn F5 hoặc click "Execute"
   - Chờ hoàn thành (sẽ thấy thông báo "Command(s) completed successfully")

4. **Kiểm tra**
   - Mở "Databases" trong Object Explorer
   - Nên thấy database mới tên "AppointmentDB"

### Cách 2️⃣: Dùng Command Line

```bash
# Dành cho Windows với SQL Server
sqlcmd -S localhost -U sa -P YourPassword@123 -i database\scripts\schema.sql
```

---

## 🚀 BƯỚC 2: Chạy BACKEND (Spring Boot)

### Bước 2.1: Cấu Hình Database Connection

1. **Mở file config**

   ```
   backend/appointment-management-backend/src/main/resources/application.properties
   ```

2. **Sửa thông tin kết nối database**
   ```properties
   # Thay YOUR_PASSWORD bằng mật khẩu SQL Server của bạn
   spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=AppointmentDB;encrypt=true;trustServerCertificate=true
   spring.datasource.username=sa
   spring.datasource.password=YourPassword@123
   ```

### Bước 2.2: Mở Command Prompt / PowerShell

```bash
# Cd vào thư mục backend
cd backend/appointment-management-backend
```

### Bước 2.3: Build Backend

```bash
# Download dependencies và biên dịch (lần đầu sẽ mất 5-10 phút)
mvn clean install
```

**Kết quả thành công:** Sẽ thấy dòng:

```
[INFO] BUILD SUCCESS
```

### Bước 2.4: Chạy Backend

```bash
mvn spring-boot:run
```

**Chờ cho đến khi thấy dòng:**

```
Tomcat started on port(s): 8080 (http)
Started AppointmentManagementApplication in X seconds
```

✅ **Backend đã chạy! Truy cập: http://localhost:8080**

### Bước 2.5: Kiểm Tra Backend Hoạt Động

Mở trình duyệt web, truy cập:

```
http://localhost:8080/api/users/USER001
```

Nếu thấy JSON dạng như sau = **thành công**:

```json
{
  "userId": "USER001",
  "name": "Nguyen Van A",
  "calendar": { ... },
  "groupMeetings": []
}
```

---

## 💻 BƯỚC 3: Chạy FRONTEND (React)

### ⚠️ MỞ TERMINAL MỚI (GIỮ BACKEND CHẠY)

```bash
# Cd vào thư mục frontend
cd frontend/appointment-management-frontend
```

### Bước 3.1: Cài Đặt Dependencies

```bash
npm install
```

**Chờ cho đến khi hoàn thành (2-5 phút)**

### Bước 3.2: Chạy Frontend

```bash
npm start
```

**Chờ cho đến khi thấy:**

```
Compiled successfully!

You can now view appointment-management-frontend in the browser.
```

✅ **Frontend sẽ tự động mở ở: http://localhost:3000**

---

## ✨ GIAO DIỆN CHƯƠNG TRÌNH

### Trang Chính

```
┌─────────────────────────────────────────┐
│  📅 Appointment Management System       │
│  User: USER001                          │
├─────────────────────────────────────────┤
│                                         │
│  [➕ Add Calendar Appointment]           │
│  [🔄 Refresh]                           │
│                                         │
├─────────────────────────────────────────┤
│  Your Appointments (0)                  │
│                                         │
│  Chưa có cuộc hẹn nào                   │
│                                         │
└─────────────────────────────────────────┘
```

---

## 📝 HƯỚNG DẪN SỬ DỤNG

### Thêm Cuộc Hẹn Mới

1. **Click nút "➕ Add Calendar Appointment"**

2. **Điền thông tin:**
   - **Tên cuộc hẹn** (bắt buộc): ví dụ "Họp nhóm"
   - **Địa điểm** (không bắt buộc): ví dụ "Phòng họp A"
   - **Thời gian bắt đầu**: chọn ngày giờ
   - **Thời gian kết thúc**: chọn ngày giờ (phải sau thời gian bắt đầu)

3. **Click "✓ Create Appointment"**

### Xem Thông Tin Cuộc Hẹn

- Cuộc hẹn sẽ hiển thị dạng **thẻ card**
- Mỗi thẻ hiển thị:
  - 📌 Tên cuộc hẹn
  - 📍 Địa điểm
  - 🕐 Thời gian bắt đầu
  - 🕑 Thời gian kết thúc
  - ⏱️ Thời lượng cuộc hẹn

### Xóa Cuộc Hẹn

1. **Tìm cuộc hẹn cần xóa**
2. **Click nút 🗑️ trên thẻ**
3. **Xác nhận xóa**

### Làm Mới Danh Sách

- **Click nút "🔄 Refresh"** để tải lại danh sách cuộc hẹn từ server

---

## ⚠️ CÁC LỖI THƯỜNG GẶP

### ❌ "Cannot connect to database"

**Nguyên nhân:** SQL Server không chạy hoặc cấu hình sai

**Giải pháp:**

1. Kiểm tra SQL Server đã chạy chưa
   - Windows: Mở "Services" tìm "SQL Server"
2. Kiểm tra connection string trong `application.properties`
3. Thử tắt/bật lại SQL Server

### ❌ "Port 8080 already in use"

**Nguyên nhân:** Cổng 8080 đang được sử dụng

**Giải pháp:**

```bash
# Windows: Tìm process sử dụng port 8080
netstat -ano | findstr :8080

# Sau đó kill process
taskkill /PID <PID> /F

# HOẶC thay đổi port trong application.properties
server.port=8081
```

### ❌ "Port 3000 already in use"

**Nguyên nhân:** Cổng 3000 đang được sử dụng

**Giải pháp:**

```bash
# Windows
netstat -ano | findstr :3000
taskkill /PID <PID> /F

# HOẶC dùng port khác
PORT=3001 npm start
```

### ❌ "No appointments showing"

**Nguyên nhân:** Có thể backend chưa chạy hoặc mất kết nối

**Giải pháp:**

1. Bấm F12 để mở Developer Tools
2. Xem tab "Network"
3. Kiểm tra request đến API
4. Đảm bảo backend đang chạy ở `http://localhost:8080`

### ❌ "npm install fails"

**Nguyên nhân:** Cache npm bị lỗi

**Giải pháp:**

```bash
# Xóa cache npm
npm cache clean --force

# Xóa node_modules
rmdir /s /q node_modules

# Cài lại
npm install
```

---

## 🔄 TÓM TẮT CÁC LỆNH CHẠY

### Terminal 1 - Backend

```bash
cd backend/appointment-management-backend
mvn spring-boot:run
# Chạy ở http://localhost:8080
```

### Terminal 2 - Frontend

```bash
cd frontend/appointment-management-frontend
npm install  # (lần đầu)
npm start
# Chạy ở http://localhost:3000
```

### Terminal 3 - SQL Server (nếu cần)

```bash
# Windows
net start MSSQLSERVER

# Hoặc mở SQL Server Management Studio
```

---

## 📊 KIỂM TRA CƠ SỞ DỮ LIỆU

Để xem dữ liệu trong database:

```sql
-- Xem tất cả người dùng
SELECT * FROM users;

-- Xem tất cả cuộc hẹn
SELECT * FROM appointments ORDER BY start_time DESC;

-- Xem lịch của người dùng
SELECT * FROM calendars WHERE user_id = 'USER001';

-- Xem nhắc nhở
SELECT * FROM reminders;
```

---

## 🎯 QUYỄN CÔNG ABLE MỚI (Ngoài Ngoài Tasks Mặc Định)

### Tạo Người Dùng Mới (qua API)

```bash
# Mở Command Prompt/PowerShell
curl -X POST http://localhost:8080/api/users ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": \"USER002\", \"name\": \"Tran Thi B\"}"
```

### Tạo Cuộc Hẹn qua API

```bash
curl -X POST "http://localhost:8080/api/appointments?userId=USER001" ^
  -H "Content-Type: application/json" ^
  -d "{\"name\": \"Họp kế hoạch\", \"location\": \"Phòng họp\", \"start\": \"2026-05-01T10:00:00\", \"end\": \"2026-05-01T11:00:00\"}"
```

---

## 📚 TỆPIC TÀI LIỆU

| Tệp                           | Mục Đích                   |
| ----------------------------- | -------------------------- |
| `README.md`                   | Hướng dẫn toàn bộ dự án    |
| `INSTALLATION_GUIDE.md`       | Hướng dẫn cài đặt chi tiết |
| `ARCHITECTURE.md`             | Mô tả kiến trúc hệ thống   |
| `IMPLEMENTATION_TESTING.md`   | Hướng dẫn kiểm thử         |
| `PROJECT_SUMMARY.md`          | Tóm tắt dự án              |
| `backend/README_BACKEND.md`   | Tài liệu API               |
| `frontend/README_FRONTEND.md` | Hướng dẫn giao diện        |
| `database/scripts/schema.sql` | Cấu trúc database          |

---

## ✅ KIỂM TRA HOÀN THÀNH

Nếu đã hoàn thành tất cả bước trên, bạn sẽ có:

- ✅ Backend chạy ở `http://localhost:8080`
- ✅ Frontend chạy ở `http://localhost:3000`
- ✅ Database có thể kết nối
- ✅ Có thể tạo, xem, xóa cuộc hẹn
- ✅ Giao diện đẹp và responsive

---

## 🔗 LIÊN KẾT CẮP

- **Backend API**: http://localhost:8080
- **Frontend Ứng Dụng**: http://localhost:3000
- **SQL Server**: localhost:1433
- **Database**: AppointmentDB

---

## 💬 GỢI Ý TIẾP THEO

1. **Thử tạo vài cuộc hẹn** để hiểu cách hoạt động
2. **Kiểm tra database** để thấy dữ liệu được lưu
3. **Đọc code** để học cách thiết kế
4. **Mở Developer Tools (F12)** để xem request API

---

## 🎓 GHI CHÚ KHÁC

### Định Dạng Thời Gian

- Hệ thống sử dụng **ISO 8601** format
- Ví dụ: `2026-05-01T10:00:00`
- Frontend tự động chuyển đổi sang định dạng dễ đọc

### Xác Thực Dữ Liệu

- **Thời gian kết thúc phải sau thời gian bắt đầu**
- **Không cho phép 2 cuộc hẹn trùng lịch**
- **Tên cuộc hẹn không được trống**

### Lưu Ý An Toàn

- Backend kiểm tra tất cả input
- Frontend cũng kiểm tra trước khi gửi
- Dữ liệu được bảo vệ khỏi SQL injection

---

## 📞 ĐỖ KHÔI PHỤC NỘP LỖI

Nếu gặp lỗi:

1. **Đọc lại section "CÁC LỖI THƯỜNG GẶP"**
2. **Kiểm tra lại các bước setup**
3. **Mở browser console (F12)** xem có lỗi gì
4. **Kiểm tra terminal xem backend/frontend có lỗi**

---

**Chúc bạn sử dụng chương trình thành công! 🎉**

Nếu có bất kỳ câu hỏi nào, hãy đọc lại các tệp tài liệu.
