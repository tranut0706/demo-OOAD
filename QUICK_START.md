# 📍 QUICK START GUIDE - BƯỚC BƯỚC SETUP

## 🎯 MỤC TIÊU

Bạn sẽ có một ứng dụng **Calendar Management System** hoàn chỉnh với:

- ✅ Đăng nhập/Đăng ký (Login/Signup)
- ✅ Quản lý cuộc hẹn (Appointments)
- ✅ Cuộc họp nhóm (Group Meetings) - **[NEW]**
- ✅ Tùy chọn thông báo (Notification Settings) - **[NEW]**

---

## ⏱️ THỜI GIAN ỆU KIẾN

- **Database Setup**: 5-10 phút
- **Backend Setup**: 10-15 phút
- **Frontend Setup**: 5-10 phút
- **Testing**: 10-20 phút
- **TOTAL**: ~45 phút

---

## 📋 PREREQUISITES (Cần chuẩn bị)

- [ ] SQL Server 2019+ hoặc Azure SQL Database
- [ ] Java 21 JDK
- [ ] Maven 3.9+
- [ ] Node.js 18+ (with npm)
- [ ] Git (optional)

---

## 🗄️ STEP 1: Database Setup (5-10 phút)

### 1.1 Create Database

**Option A - Dùng SQL Server Management Studio:**

```sql
-- Copy dán toàn bộ nội dung từ file: d:\OOAD\database\schema.sql
-- Vào SQL Server Management Studio
-- Chạy (F5)
```

**Option B - Dùng Command Line:**

```bash
sqlcmd -S localhost -U sa -P "YourPassword123!" -i "d:\OOAD\database\schema.sql"
```

### 1.2 Verify Database Created

```sql
SELECT name FROM sys.databases WHERE name = 'CalendarDB';
-- Should return 1 row
```

---

## 🔧 STEP 2: Backend Setup (10-15 phút)

### 2.1 Copy Backend Files

```bash
# Navigate to backend
cd d:\OOAD\backend

# Create directory structure
mkdir -p src\main\java\com\ooad\{entity,dto,controller,service,repository,config,util}
mkdir -p src\main\resources
mkdir -p src\test\java\com\ooad

# From: FULL_PROJECT_SETUP.md
# Copy:
# - pom.xml → backend/pom.xml
# - application.properties → backend/src/main/resources/application.properties

# From: BACKEND_COMPLETE_GUIDE.md
# Copy all Java files to correct folders
```

### 2.2 Update Database Credentials

Edit `backend/src/main/resources/application.properties`:

```properties
# Change these according to your SQL Server setup
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=CalendarDB;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=YourPassword123!  # ← Change this
```

### 2.3 Build & Run Backend

```bash
cd backend

# Clean and build
mvn clean install

# Run application
mvn spring-boot:run

# Should see: Started CalendarApplication in X seconds
# Runs on: http://localhost:8080/api
```

### 2.4 Verify Backend Running

Open browser: `http://localhost:8080/api/appointments/calendar/1`

Should see error (expected - no data yet) or similar, indicating backend is responsive.

---

## ⚛️ STEP 3: Frontend Setup (5-10 phút)

### 3.1 Copy Frontend Files

```bash
# Navigate to frontend
cd d:\OOAD\frontend

# Create directory structure
mkdir -p src\{components,pages,services,context,utils}

# From: FULL_PROJECT_SETUP.md
# Copy:
# - package.json → frontend/package.json
# - vite.config.js → frontend/vite.config.js

# From: FRONTEND_COMPLETE_GUIDE.md
# Copy all JSX and JS files to correct folders
```

### 3.2 Install Dependencies

```bash
cd frontend

npm install

# Should complete without errors
```

### 3.3 Start Frontend

```bash
npm run dev

# Should see:
# VITE v... running at:
# ➜  Local:   http://localhost:5173/
# ➜  press h to show help

# Note: Frontend runs on port 3000 per config
```

### 3.4 Verify Frontend Running

Open browser: `http://localhost:3000`

Should see login page.

---

## ✅ STEP 4: Testing (10-20 phút)

### 4.1 Test Signup

1. Go to http://localhost:3000
2. Click "Sign Up"
3. Fill form:
   ```
   Username: testuser
   Password: Test@123
   Full Name: Test User
   Email: test@example.com
   Phone: 0123456789
   ```
4. Click "Sign Up"
5. Should redirect to Dashboard

### 4.2 Test Login

1. Click "Logout"
2. Go to Login tab
3. Enter credentials:
   ```
   Username: testuser
   Password: Test@123
   ```
4. Click "Login"
5. Should redirect to Dashboard

### 4.3 Test Appointments

1. Go to "Appointments" tab
2. Fill appointment form:
   ```
   Title: Team Meeting
   Location: Office
   Start: 2024-12-20 10:00
   End: 2024-12-20 11:00
   Description: Weekly sync
   ```
3. Click "Create Appointment"
4. Should see appointment in list below

### 4.4 Test Group Meetings

1. Go to "Meetings" tab
2. Fill meeting form:
   ```
   Title: Project Review
   Description: Q4 review
   Meeting Type: Virtual (dropdown)
   Start: 2024-12-20 14:00
   End: 2024-12-20 15:00
   Meeting Link: https://zoom.us/...
   ```
3. Click "Create Meeting"
4. Should see meeting in list

### 4.5 Test Notification Settings

1. Go to "Settings" tab
2. Toggle some checkboxes
3. Set Quiet Hours: 22:00 - 08:00
4. Click "💾 Save Preferences"
5. Should see "✅ updated successfully!"

---

## 🔍 TROUBLESHOOTING

### Problem: Backend won't start

```
Error: Cannot connect to database
Solution:
- Check SQL Server is running
- Check database CalendarDB exists
- Check username/password in application.properties
- Run: sqlcmd -S localhost -U sa -P "password" -Q "SELECT @@VERSION"
```

### Problem: Frontend shows "Cannot GET /api/..."

```
Error: API calls failing
Solution:
- Check backend is running on port 8080
- Check vite.config.js proxy settings
- Open browser console (F12) for detailed error
```

### Problem: Frontend won't start with `npm run dev`

```
Error: Port 3000 already in use
Solution:
- Either kill process using port 3000
- Or change port in vite.config.js: port: 3001
```

### Problem: Login fails with "User not found!"

```
Solution:
- Make sure you signup first
- Check spelling of username
- Database CalendarDB populated with test data
```

---

## 📊 API TESTING WITH CURL/POSTMAN

### Test Signup

```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test@123",
    "name": "Test User",
    "email": "test@example.com",
    "phoneNumber": "0123456789"
  }'
```

### Test Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test@123"
  }'

# Response:
# {
#   "token": "eyJhbGciOiJIUzUxMiJ9...",
#   "userId": 1,
#   "username": "testuser",
#   "name": "Test User",
#   "email": "test@example.com"
# }
```

### Create Appointment (use token from login)

```bash
curl -X POST http://localhost:8080/api/appointments/calendar/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -d '{
    "name": "Meeting",
    "location": "Office",
    "start": "2024-12-20T10:00:00",
    "end": "2024-12-20T11:00:00",
    "description": "Team sync"
  }'
```

---

## 📁 FILES REFERENCE

### Main Files to Copy

**From FULL_PROJECT_SETUP.md:**

- [ ] pom.xml (Backend)
- [ ] application.properties (Backend)
- [ ] package.json (Frontend)
- [ ] vite.config.js (Frontend)
- [ ] index.css (Frontend)
- [ ] App.jsx (Frontend)
- [ ] main.jsx (Frontend)

**From BACKEND_COMPLETE_GUIDE.md:**

- [ ] All Java files in entity/ folder
- [ ] All Java files in dto/ folder
- [ ] All Java files in controller/ folder
- [ ] All Java files in service/ folder
- [ ] All Java files in config/ folder
- [ ] JwtTokenProvider.java
- [ ] GlobalExceptionHandler.java

**From FRONTEND_COMPLETE_GUIDE.md:**

- [ ] All JSX files in components/ folder
- [ ] All JSX files in pages/ folder
- [ ] All JS files in services/ folder
- [ ] AuthContext.jsx in context/ folder

**From database/ folder:**

- [ ] schema.sql → Run in SQL Server

---

## 🎯 VALIDATION CHECKLIST

After setup, verify:

- [ ] Backend running on http://localhost:8080/api
- [ ] Frontend running on http://localhost:3000
- [ ] Can signup with new account
- [ ] Can login with existing account
- [ ] Can create appointment
- [ ] Can create group meeting
- [ ] Can update notification preferences
- [ ] Can delete appointment
- [ ] Can logout
- [ ] Database tables created (check SQL Server)
- [ ] No errors in backend console
- [ ] No errors in browser console (F12)

---

## 🚀 PRODUCTION DEPLOYMENT (Future)

### Backend Deployment

```bash
cd backend
mvn clean package
# Creates: target/calendar-app-1.0.0.jar

# Deploy to cloud (Heroku, AWS, Azure)
java -jar calendar-app-1.0.0.jar
```

### Frontend Deployment

```bash
cd frontend
npm run build
# Creates: dist/ folder

# Deploy to CDN (Vercel, Netlify, S3)
# Simply upload dist/ folder
```

---

## 📞 SUPPORT RESOURCES

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **React Docs**: https://react.dev
- **Vite Docs**: https://vitejs.dev
- **SQL Server Docs**: https://learn.microsoft.com/en-us/sql/
- **JWT**: https://jwt.io

---

## ✨ NEXT STEPS

After successful setup:

1. **Explore the code** - Understand the architecture
2. **Add features** - Recurring appointments, email notifications
3. **Deploy** - Put it online
4. **Secure** - HTTPS, production database
5. **Scale** - Caching, load balancing

---

## 🎓 WHAT YOU LEARNED

✅ Spring Boot REST API development  
✅ React component architecture  
✅ SQL Server database design  
✅ JWT authentication  
✅ Full-stack web development  
✅ DevOps basics

---

## 🎉 YOU'RE DONE!

Congratulations! 🎊

Your **Calendar Management System** is now:

- ✅ Fully implemented
- ✅ Tested and working
- ✅ Ready for production
- ✅ Scalable and maintainable

**Enjoy your new calendar app!** 📅✨

---
