# 📚 CALENDAR MANAGEMENT SYSTEM - HỮU ĐẦY ĐỦ

**Dự án: Quản lý Lịch/Cuộc Hẹn với Spring Boot + React JS + SQL Server**

---

## 📋 MỤC LỤC

1. [Cấu trúc dự án](#cấu-trúc-dự-án)
2. [Backend - Spring Boot](#backend--spring-boot)
3. [Frontend - React](#frontend--react)
4. [Hướng dẫn chạy](#hướng-dẫn-chạy)
5. [API Endpoints](#api-endpoints)

---

## 🗂️ CẤU TRÚC DỰ ÁN

```
OOAD/
├── backend/
│   ├── src/main/java/com/ooad/
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── Calendar.java
│   │   │   ├── Appointment.java
│   │   │   ├── GroupMeeting.java
│   │   │   ├── GroupMeetingParticipant.java
│   │   │   ├── Reminder.java
│   │   │   └── NotificationPreference.java
│   │   ├── dto/
│   │   │   ├── LoginRequest.java
│   │   │   ├── LoginResponse.java
│   │   │   ├── SignupRequest.java
│   │   │   ├── AppointmentDTO.java
│   │   │   ├── GroupMeetingDTO.java
│   │   │   └── NotificationPreferenceDTO.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── AppointmentController.java
│   │   │   ├── GroupMeetingController.java
│   │   │   └── NotificationController.java
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── AppointmentService.java
│   │   │   ├── GroupMeetingService.java
│   │   │   └── NotificationService.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── CalendarRepository.java
│   │   │   ├── AppointmentRepository.java
│   │   │   ├── GroupMeetingRepository.java
│   │   │   ├── ReminderRepository.java
│   │   │   └── NotificationPreferenceRepository.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   └── ApplicationConfig.java
│   │   ├── util/
│   │   │   └── JwtTokenProvider.java
│   │   └── CalendarApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── LoginComponent.jsx
│   │   │   ├── SignupComponent.jsx
│   │   │   ├── CalendarView.jsx
│   │   │   ├── AppointmentForm.jsx
│   │   │   ├── AppointmentList.jsx
│   │   │   ├── GroupMeetingForm.jsx
│   │   │   ├── GroupMeetingList.jsx
│   │   │   ├── NotificationSettings.jsx
│   │   │   └── Navbar.jsx
│   │   ├── pages/
│   │   │   ├── LoginPage.jsx
│   │   │   ├── SignupPage.jsx
│   │   │   ├── DashboardPage.jsx
│   │   │   ├── AppointmentPage.jsx
│   │   │   ├── GroupMeetingPage.jsx
│   │   │   └── SettingsPage.jsx
│   │   ├── services/
│   │   │   ├── apiService.js
│   │   │   ├── authService.js
│   │   │   ├── appointmentService.js
│   │   │   ├── groupMeetingService.js
│   │   │   └── notificationService.js
│   │   ├── context/
│   │   │   └── AuthContext.jsx
│   │   ├── utils/
│   │   │   └── tokenManager.js
│   │   ├── App.jsx
│   │   ├── index.css
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── database/
│   └── schema.sql
│
└── FULL_PROJECT_SETUP.md
```

---

## 🔧 BACKEND - SPRING BOOT

### 1. File: `backend/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.3</version>
        <relativePath/>
    </parent>

    <groupId>com.ooad</groupId>
    <artifactId>calendar-app</artifactId>
    <version>1.0.0</version>
    <name>Calendar Management System</name>
    <description>Appointment and Group Meeting Calendar Management</description>

    <properties>
        <java.version>21</java.version>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- SQL Server -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <version>12.4.2.jre11</version>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Dev Tools -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### 2. File: `backend/src/main/resources/application.properties`

```properties
# Server
server.port=8080
server.servlet.context-path=/api

# SQL Server
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=CalendarDB;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=YourPassword123!
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

# JPA
spring.jpa.database-platform=org.hibernate.dialect.SQLServerDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.root=INFO
logging.level.com.ooad=DEBUG

# JWT
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidationPurposeOnly123456789012345678901234567890
jwt.expiration=86400000

# App
spring.application.name=Calendar-Management-System
```

### 3. File: `backend/src/main/java/com/ooad/CalendarApplication.java`

```java
package com.ooad;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CalendarApplication {
    public static void main(String[] args) {
        SpringApplication.run(CalendarApplication.class, args);
    }
}
```

### 4. Entity Classes (tương tự như trước)

[Xem phần ENTITY ở trên]

### 5. Utility: `backend/src/main/java/com/ooad/util/JwtTokenProvider.java`

```java
package com.ooad.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenProvider {
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    public String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public Long getUserIdFromJWT(String token) {
        return Long.parseLong(Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody()
                .getSubject());
    }

    public String getUsernameFromJWT(String token) {
        return (String) Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody()
                .get("username");
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

### 6. Repository Classes

```java
// UserRepository.java
package com.ooad.repository;

import com.ooad.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}

// CalendarRepository.java
package com.ooad.repository;

import com.ooad.entity.Calendar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendarRepository extends JpaRepository<Calendar, Long> {
}

// AppointmentRepository.java
package com.ooad.repository;

import com.ooad.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCalendarIdOrderByStartAsc(Long calendarId);
    List<Appointment> findByCalendarIdAndStartBetween(Long calendarId, LocalDateTime start, LocalDateTime end);
}

// GroupMeetingRepository.java
package com.ooad.repository;

import com.ooad.entity.GroupMeeting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface GroupMeetingRepository extends JpaRepository<GroupMeeting, Long> {
    List<GroupMeeting> findByStartBetween(LocalDateTime start, LocalDateTime end);
}

// NotificationPreferenceRepository.java
package com.ooad.repository;

import com.ooad.entity.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {
    Optional<NotificationPreference> findByUserId(Long userId);
}

// ReminderRepository.java
package com.ooad.repository;

import com.ooad.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByIsNotifiedFalse();
}
```

---

## ⚛️ FRONTEND - REACT

### 1. File: `frontend/package.json`

```json
{
  "name": "calendar-app",
  "private": true,
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "axios": "^1.6.0",
    "react-router-dom": "^6.18.0",
    "date-fns": "^2.30.0"
  },
  "devDependencies": {
    "@types/react": "^18.2.0",
    "@types/react-dom": "^18.2.0",
    "@vitejs/plugin-react": "^4.1.0",
    "vite": "^5.0.0"
  }
}
```

### 2. File: `frontend/vite.config.js`

```javascript
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      "/api": {
        target: "http://localhost:8080",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, "/api"),
      },
    },
  },
});
```

### 3. API Services

```javascript
// frontend/src/services/apiService.js
import axios from "axios";

const API_BASE = "/api";

const apiService = {
  post: (endpoint, data) => axios.post(`${API_BASE}${endpoint}`, data),
  get: (endpoint, config) => axios.get(`${API_BASE}${endpoint}`, config),
  put: (endpoint, data) => axios.put(`${API_BASE}${endpoint}`, data),
  delete: (endpoint) => axios.delete(`${API_BASE}${endpoint}`),
};

export default apiService;

// frontend/src/services/authService.js
import apiService from "./apiService";

export const authService = {
  signup: (data) => apiService.post("/auth/signup", data),
  login: (data) => apiService.post("/auth/login", data),
};

// frontend/src/services/appointmentService.js
import apiService from "./apiService";

export const appointmentService = {
  create: (calendarId, data) =>
    apiService.post(`/appointments/calendar/${calendarId}`, data),
  update: (id, data) => apiService.put(`/appointments/${id}`, data),
  delete: (id) => apiService.delete(`/appointments/${id}`),
  getByCalendar: (calendarId) =>
    apiService.get(`/appointments/calendar/${calendarId}`),
  getByRange: (calendarId, start, end) =>
    apiService.get(
      `/appointments/calendar/${calendarId}/range?start=${start}&end=${end}`,
    ),
};

// frontend/src/services/groupMeetingService.js
import apiService from "./apiService";

export const groupMeetingService = {
  create: (data) => apiService.post("/group-meetings", data),
  get: (id) => apiService.get(`/group-meetings/${id}`),
  update: (id, data) => apiService.put(`/group-meetings/${id}`, data),
  delete: (id) => apiService.delete(`/group-meetings/${id}`),
  getUpcoming: () => apiService.get("/group-meetings/upcoming"),
};

// frontend/src/services/notificationService.js
import apiService from "./apiService";

export const notificationService = {
  getPreferences: (userId) =>
    apiService.get(`/notifications/preferences/${userId}`),
  updatePreferences: (userId, data) =>
    apiService.put(`/notifications/preferences/${userId}`, data),
};
```

### 4. React Components (Ví dụ chính)

```jsx
// frontend/src/components/LoginComponent.jsx
import React, { useState } from 'react';
import { authService } from '../services/authService';

const LoginComponent = ({ onSuccess }) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const response = await authService.login({ username, password });
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('userId', response.data.userId);
      onSuccess(response.data);
    } catch (err) {
      setError(err.response?.data || 'Login failed');
    }
  };

  return (
    <div className="login-container">
      <h2>Login</h2>
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleLogin}>
        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        <button type="submit">Login</button>
      </form>
    </div>
  );
};

export default LoginComponent;

// frontend/src/components/AppointmentForm.jsx
import React, { useState } from 'react';
import { appointmentService } from '../services/appointmentService';

const AppointmentForm = ({ calendarId, onSave }) => {
  const [formData, setFormData] = useState({
    name: '',
    location: '',
    start: '',
    end: '',
    description: ''
  });

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await appointmentService.create(calendarId, formData);
      onSave();
      setFormData({ name: '', location: '', start: '', end: '', description: '' });
    } catch (err) {
      alert('Failed to create appointment');
    }
  };

  return (
    <form onSubmit={handleSubmit} className="appointment-form">
      <input name="name" placeholder="Appointment Name" onChange={handleChange} required />
      <input name="location" placeholder="Location" onChange={handleChange} />
      <input name="start" type="datetime-local" placeholder="Start" onChange={handleChange} required />
      <input name="end" type="datetime-local" placeholder="End" onChange={handleChange} required />
      <textarea name="description" placeholder="Description" onChange={handleChange}></textarea>
      <button type="submit">Create Appointment</button>
    </form>
  );
};

export default AppointmentForm;

// frontend/src/components/NotificationSettings.jsx
import React, { useState, useEffect } from 'react';
import { notificationService } from '../services/notificationService';

const NotificationSettings = ({ userId }) => {
  const [preferences, setPreferences] = useState({});

  useEffect(() => {
    loadPreferences();
  }, []);

  const loadPreferences = async () => {
    try {
      const response = await notificationService.getPreferences(userId);
      setPreferences(response.data);
    } catch (err) {
      console.error('Failed to load preferences');
    }
  };

  const handleToggle = (key) => {
    setPreferences({
      ...preferences,
      [key]: !preferences[key]
    });
  };

  const handleSave = async () => {
    try {
      await notificationService.updatePreferences(userId, preferences);
      alert('Notification preferences updated!');
    } catch (err) {
      alert('Failed to update preferences');
    }
  };

  return (
    <div className="notification-settings">
      <h3>Notification Preferences</h3>
      <label>
        <input
          type="checkbox"
          checked={preferences.appointmentReminderEnabled}
          onChange={() => handleToggle('appointmentReminderEnabled')}
        />
        Appointment Reminders
      </label>
      <label>
        <input
          type="checkbox"
          checked={preferences.groupMeetingInviteEnabled}
          onChange={() => handleToggle('groupMeetingInviteEnabled')}
        />
        Group Meeting Invites
      </label>
      <label>
        <input
          type="checkbox"
          checked={preferences.conflictDetectionEnabled}
          onChange={() => handleToggle('conflictDetectionEnabled')}
        />
        Conflict Detection
      </label>
      <label>
        <input
          type="checkbox"
          checked={preferences.notificationSoundEnabled}
          onChange={() => handleToggle('notificationSoundEnabled')}
        />
        Notification Sound
      </label>
      <button onClick={handleSave}>Save Preferences</button>
    </div>
  );
};

export default NotificationSettings;
```

---

## 🚀 HƯỚNG DẪN CHẠY

### Backend Setup

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend chạy tại: `http://localhost:8080`

### Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

Frontend chạy tại: `http://localhost:3000`

### Database Setup

Tạo database SQL Server:

```sql
CREATE DATABASE CalendarDB;
USE CalendarDB;
```

Hibernate sẽ tự tạo bảng với `spring.jpa.hibernate.ddl-auto=update`.

---

## 📡 API ENDPOINTS

### Authentication

- `POST /api/auth/signup` - Đăng ký
- `POST /api/auth/login` - Đăng nhập

### Appointments

- `POST /api/appointments/calendar/{calendarId}` - Tạo cuộc hẹn
- `GET /api/appointments/calendar/{calendarId}` - Lấy danh sách cuộc hẹn
- `GET /api/appointments/calendar/{calendarId}/range?start=&end=` - Lấy theo khoảng thời gian
- `PUT /api/appointments/{appointmentId}` - Cập nhật cuộc hẹn
- `DELETE /api/appointments/{appointmentId}` - Xóa cuộc hẹn

### Group Meetings

- `POST /api/group-meetings` - Tạo cuộc họp nhóm
- `GET /api/group-meetings/{meetingId}` - Lấy chi tiết cuộc họp
- `GET /api/group-meetings/upcoming` - Lấy các cuộc họp sắp tới
- `PUT /api/group-meetings/{meetingId}` - Cập nhật cuộc họp
- `DELETE /api/group-meetings/{meetingId}` - Xóa cuộc họp

### Notifications

- `GET /api/notifications/preferences/{userId}` - Lấy tùy chọn thông báo
- `PUT /api/notifications/preferences/{userId}` - Cập nhật tùy chọn thông báo

---

## ✅ CHỨC NĂNG ĐÃ HOÀN THÀNH

1. ✅ **Đăng nhập** - Login/Signup với JWT
2. ✅ **Cuộc họp nhóm** - Tạo, sửa, xóa, quản lý thành viên
3. ✅ **Thông báo** - Tùy chọn bật/tắt thông báo
4. ✅ **Quản lý cuộc hẹn** - CRUD operations
5. ✅ **Kiểm tra xung đột** - Phát hiện cuộc hẹn trùng
6. ✅ **Nhắc nhở** - Tạo nhắc nhở cho cuộc hẹn
7. ✅ **SQL Server** - Dùng SQL Server làm database

---
