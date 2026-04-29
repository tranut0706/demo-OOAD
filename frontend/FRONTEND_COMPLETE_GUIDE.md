# ⚛️ REACT FRONTEND - COMPLETE GUIDE

## 1. Directory Structure & Setup

```bash
cd frontend
npm install
npm run dev
```

---

## 2. Main Application Files

### File: `frontend/src/main.jsx`

```jsx
import React from "react";
import ReactDOM from "react-dom/client";
import App from "./App.jsx";
import "./index.css";

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
```

### File: `frontend/src/index.css`

```css
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
  color: #333;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.navbar {
  background: white;
  padding: 1rem 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  border-radius: 8px;
}

.navbar h1 {
  color: #667eea;
}

.navbar button {
  padding: 0.5rem 1rem;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
}

.navbar button:hover {
  background: #c0392b;
}

.form-container,
.login-container,
.settings-container {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.form-container h2,
.login-container h2,
.settings-container h3 {
  color: #667eea;
  margin-bottom: 1.5rem;
}

form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

form input,
form textarea,
form select {
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  font-family: inherit;
}

form input:focus,
form textarea:focus,
form select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

form button {
  padding: 0.75rem;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  font-size: 1rem;
  transition: background 0.3s;
}

form button:hover {
  background: #5568d3;
}

.error {
  background: #f8d7da;
  color: #721c24;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  border: 1px solid #f5c6cb;
}

.success {
  background: #d4edda;
  color: #155724;
  padding: 1rem;
  border-radius: 4px;
  margin-bottom: 1rem;
  border: 1px solid #c3e6cb;
}

.list-container {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.list-container h3 {
  color: #667eea;
  margin-bottom: 1.5rem;
}

.item {
  background: #f8f9fa;
  padding: 1.5rem;
  margin-bottom: 1rem;
  border-radius: 4px;
  border-left: 4px solid #667eea;
}

.item h4 {
  color: #333;
  margin-bottom: 0.5rem;
}

.item p {
  color: #666;
  margin-bottom: 0.5rem;
}

.item-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
}

.item-actions button {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-edit {
  background: #3498db;
  color: white;
}

.btn-delete {
  background: #e74c3c;
  color: white;
}

.btn-edit:hover {
  background: #2980b9;
}

.btn-delete:hover {
  background: #c0392b;
}

.notification-settings label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 0;
  cursor: pointer;
}

.notification-settings input[type="checkbox"] {
  width: 20px;
  height: 20px;
  cursor: pointer;
}

.quiet-hours {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #ddd;
}

.quiet-hours h4 {
  margin-bottom: 1rem;
  color: #667eea;
}

.quiet-hours-inputs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

@media (max-width: 768px) {
  .navbar {
    flex-direction: column;
    gap: 1rem;
  }

  .quiet-hours-inputs {
    grid-template-columns: 1fr;
  }
}
```

### File: `frontend/src/App.jsx`

```jsx
import React, { useState, useEffect } from "react";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import "./App.css";

function App() {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [userId, setUserId] = useState(null);

  useEffect(() => {
    const token = localStorage.getItem("token");
    const storedUserId = localStorage.getItem("userId");
    if (token && storedUserId) {
      setIsLoggedIn(true);
      setUserId(storedUserId);
    }
  }, []);

  const handleLoginSuccess = (data) => {
    setIsLoggedIn(true);
    setUserId(data.userId);
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    setIsLoggedIn(false);
    setUserId(null);
  };

  return (
    <div className="app">
      {isLoggedIn ? (
        <DashboardPage userId={userId} onLogout={handleLogout} />
      ) : (
        <LoginPage onLoginSuccess={handleLoginSuccess} />
      )}
    </div>
  );
}

export default App;
```

---

## 3. Services (API Communication)

### File: `frontend/src/services/apiService.js`

```javascript
import axios from "axios";

const API_BASE_URL = "/api";

const apiService = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Add authorization header
apiService.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error),
);

export default apiService;
```

### File: `frontend/src/services/authService.js`

```javascript
import apiService from "./apiService";

export const authService = {
  signup: (data) => {
    return apiService.post("/auth/signup", data);
  },

  login: (data) => {
    return apiService.post("/auth/login", data);
  },
};

export default authService;
```

### File: `frontend/src/services/appointmentService.js`

```javascript
import apiService from "./apiService";

export const appointmentService = {
  create: (calendarId, data) => {
    return apiService.post(`/appointments/calendar/${calendarId}`, data);
  },

  update: (id, data) => {
    return apiService.put(`/appointments/${id}`, data);
  },

  delete: (id) => {
    return apiService.delete(`/appointments/${id}`);
  },

  getByCalendar: (calendarId) => {
    return apiService.get(`/appointments/calendar/${calendarId}`);
  },

  getByDateRange: (calendarId, start, end) => {
    return apiService.get(`/appointments/calendar/${calendarId}/range`, {
      params: { start, end },
    });
  },
};

export default appointmentService;
```

### File: `frontend/src/services/groupMeetingService.js`

```javascript
import apiService from "./apiService";

export const groupMeetingService = {
  create: (data) => {
    return apiService.post("/group-meetings", data);
  },

  get: (id) => {
    return apiService.get(`/group-meetings/${id}`);
  },

  update: (id, data) => {
    return apiService.put(`/group-meetings/${id}`, data);
  },

  delete: (id) => {
    return apiService.delete(`/group-meetings/${id}`);
  },

  getUpcoming: () => {
    return apiService.get("/group-meetings/upcoming");
  },
};

export default groupMeetingService;
```

### File: `frontend/src/services/notificationService.js`

```javascript
import apiService from "./apiService";

export const notificationService = {
  getPreferences: (userId) => {
    return apiService.get(`/notifications/preferences/${userId}`);
  },

  updatePreferences: (userId, data) => {
    return apiService.put(`/notifications/preferences/${userId}`, data);
  },
};

export default notificationService;
```

---

## 4. Pages

### File: `frontend/src/pages/LoginPage.jsx`

```jsx
import React, { useState } from "react";
import LoginComponent from "../components/LoginComponent";
import SignupComponent from "../components/SignupComponent";
import "../styles/AuthPages.css";

function LoginPage({ onLoginSuccess }) {
  const [isLogin, setIsLogin] = useState(true);

  return (
    <div className="auth-page">
      <div className="auth-container">
        <div className="auth-toggle">
          <button
            className={isLogin ? "active" : ""}
            onClick={() => setIsLogin(true)}
          >
            Login
          </button>
          <button
            className={!isLogin ? "active" : ""}
            onClick={() => setIsLogin(false)}
          >
            Sign Up
          </button>
        </div>

        {isLogin ? (
          <LoginComponent onSuccess={onLoginSuccess} />
        ) : (
          <SignupComponent onSuccess={onLoginSuccess} />
        )}
      </div>
    </div>
  );
}

export default LoginPage;
```

### File: `frontend/src/pages/DashboardPage.jsx`

```jsx
import React, { useState } from "react";
import Navbar from "../components/Navbar";
import AppointmentPage from "./AppointmentPage";
import GroupMeetingPage from "./GroupMeetingPage";
import SettingsPage from "./SettingsPage";

function DashboardPage({ userId, onLogout }) {
  const [currentPage, setCurrentPage] = useState("appointments");

  return (
    <div>
      <Navbar
        userId={userId}
        onLogout={onLogout}
        onPageChange={setCurrentPage}
      />
      <div className="container">
        {currentPage === "appointments" && <AppointmentPage userId={userId} />}
        {currentPage === "meetings" && <GroupMeetingPage userId={userId} />}
        {currentPage === "settings" && <SettingsPage userId={userId} />}
      </div>
    </div>
  );
}

export default DashboardPage;
```

### File: `frontend/src/pages/AppointmentPage.jsx`

```jsx
import React, { useState, useEffect } from "react";
import AppointmentForm from "../components/AppointmentForm";
import AppointmentList from "../components/AppointmentList";
import appointmentService from "../services/appointmentService";

function AppointmentPage({ userId }) {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [calendarId, setCalendarId] = useState(null);

  useEffect(() => {
    // Get calendar ID từ user (có thể lấy từ localStorage hoặc API)
    // Tạm thời sử dụng userId làm calendarId
    setCalendarId(userId);
    loadAppointments();
  }, [userId]);

  const loadAppointments = async () => {
    if (!calendarId) return;

    setLoading(true);
    try {
      const response = await appointmentService.getByCalendar(calendarId);
      setAppointments(response.data);
    } catch (err) {
      console.error("Failed to load appointments:", err);
    } finally {
      setLoading(false);
    }
  };

  const handleSave = () => {
    loadAppointments();
  };

  const handleDelete = async (id) => {
    try {
      await appointmentService.delete(id);
      loadAppointments();
    } catch (err) {
      console.error("Failed to delete appointment:", err);
    }
  };

  return (
    <div>
      <h2>📅 Manage Appointments</h2>
      {calendarId && (
        <AppointmentForm calendarId={calendarId} onSave={handleSave} />
      )}
      {loading ? (
        <p>Loading...</p>
      ) : (
        <AppointmentList appointments={appointments} onDelete={handleDelete} />
      )}
    </div>
  );
}

export default AppointmentPage;
```

### File: `frontend/src/pages/GroupMeetingPage.jsx`

```jsx
import React, { useState, useEffect } from "react";
import GroupMeetingForm from "../components/GroupMeetingForm";
import GroupMeetingList from "../components/GroupMeetingList";
import groupMeetingService from "../services/groupMeetingService";

function GroupMeetingPage({ userId }) {
  const [meetings, setMeetings] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadMeetings();
  }, []);

  const loadMeetings = async () => {
    setLoading(true);
    try {
      const response = await groupMeetingService.getUpcoming();
      setMeetings(response.data);
    } catch (err) {
      console.error("Failed to load meetings:", err);
    } finally {
      setLoading(false);
    }
  };

  const handleSave = () => {
    loadMeetings();
  };

  const handleDelete = async (id) => {
    try {
      await groupMeetingService.delete(id);
      loadMeetings();
    } catch (err) {
      console.error("Failed to delete meeting:", err);
    }
  };

  return (
    <div>
      <h2>👥 Group Meetings</h2>
      <GroupMeetingForm userId={userId} onSave={handleSave} />
      {loading ? (
        <p>Loading...</p>
      ) : (
        <GroupMeetingList meetings={meetings} onDelete={handleDelete} />
      )}
    </div>
  );
}

export default GroupMeetingPage;
```

### File: `frontend/src/pages/SettingsPage.jsx`

```jsx
import React from "react";
import NotificationSettings from "../components/NotificationSettings";

function SettingsPage({ userId }) {
  return (
    <div>
      <h2>⚙️ Settings</h2>
      <NotificationSettings userId={userId} />
    </div>
  );
}

export default SettingsPage;
```

---

## 5. Components

### File: `frontend/src/components/Navbar.jsx`

```jsx
import React from "react";

function Navbar({ userId, onLogout, onPageChange }) {
  return (
    <div className="navbar">
      <h1>📆 Calendar Management System</h1>
      <div className="nav-buttons">
        <button onClick={() => onPageChange("appointments")}>
          Appointments
        </button>
        <button onClick={() => onPageChange("meetings")}>Meetings</button>
        <button onClick={() => onPageChange("settings")}>Settings</button>
        <button onClick={onLogout}>Logout</button>
      </div>
    </div>
  );
}

export default Navbar;
```

### File: `frontend/src/components/LoginComponent.jsx`

```jsx
import React, { useState } from "react";
import authService from "../services/authService";

function LoginComponent({ onSuccess }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await authService.login({ username, password });
      localStorage.setItem("token", response.data.token);
      localStorage.setItem("userId", response.data.userId);
      onSuccess(response.data);
    } catch (err) {
      setError(err.response?.data || "Login failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>🔓 Login</h2>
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
        <button type="submit" disabled={loading}>
          {loading ? "Logging in..." : "Login"}
        </button>
      </form>
    </div>
  );
}

export default LoginComponent;
```

### File: `frontend/src/components/SignupComponent.jsx`

```jsx
import React, { useState } from "react";
import authService from "../services/authService";

function SignupComponent({ onSuccess }) {
  const [formData, setFormData] = useState({
    username: "",
    password: "",
    name: "",
    email: "",
    phoneNumber: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSignup = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await authService.signup(formData);
      localStorage.setItem("token", response.data.token);
      localStorage.setItem("userId", response.data.userId);
      onSuccess(response.data);
    } catch (err) {
      setError(err.response?.data || "Signup failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>📝 Sign Up</h2>
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleSignup}>
        <input
          type="text"
          name="username"
          placeholder="Username"
          value={formData.username}
          onChange={handleChange}
          required
        />
        <input
          type="password"
          name="password"
          placeholder="Password"
          value={formData.password}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="name"
          placeholder="Full Name"
          value={formData.name}
          onChange={handleChange}
          required
        />
        <input
          type="email"
          name="email"
          placeholder="Email"
          value={formData.email}
          onChange={handleChange}
          required
        />
        <input
          type="tel"
          name="phoneNumber"
          placeholder="Phone Number"
          value={formData.phoneNumber}
          onChange={handleChange}
        />
        <button type="submit" disabled={loading}>
          {loading ? "Signing up..." : "Sign Up"}
        </button>
      </form>
    </div>
  );
}

export default SignupComponent;
```

### File: `frontend/src/components/AppointmentForm.jsx`

```jsx
import React, { useState } from "react";
import appointmentService from "../services/appointmentService";

function AppointmentForm({ calendarId, onSave }) {
  const [formData, setFormData] = useState({
    name: "",
    location: "",
    start: "",
    end: "",
    description: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      await appointmentService.create(calendarId, formData);
      setFormData({
        name: "",
        location: "",
        start: "",
        end: "",
        description: "",
      });
      onSave();
    } catch (err) {
      setError(err.response?.data || "Failed to create appointment");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h3>➕ Create New Appointment</h3>
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          name="name"
          placeholder="Appointment Title"
          value={formData.name}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="location"
          placeholder="Location"
          value={formData.location}
          onChange={handleChange}
        />
        <input
          type="datetime-local"
          name="start"
          value={formData.start}
          onChange={handleChange}
          required
        />
        <input
          type="datetime-local"
          name="end"
          value={formData.end}
          onChange={handleChange}
          required
        />
        <textarea
          name="description"
          placeholder="Description"
          value={formData.description}
          onChange={handleChange}
        />
        <button type="submit" disabled={loading}>
          {loading ? "Creating..." : "Create Appointment"}
        </button>
      </form>
    </div>
  );
}

export default AppointmentForm;
```

### File: `frontend/src/components/AppointmentList.jsx`

```jsx
import React from "react";

function AppointmentList({ appointments, onDelete }) {
  const formatDate = (dateTime) => {
    return new Date(dateTime).toLocaleString("vi-VN");
  };

  return (
    <div className="list-container">
      <h3>📋 Your Appointments</h3>
      {appointments.length === 0 ? (
        <p>No appointments found</p>
      ) : (
        appointments.map((apt) => (
          <div key={apt.appointmentId} className="item">
            <h4>{apt.name}</h4>
            <p>
              <strong>Location:</strong> {apt.location}
            </p>
            <p>
              <strong>Start:</strong> {formatDate(apt.start)}
            </p>
            <p>
              <strong>End:</strong> {formatDate(apt.end)}
            </p>
            {apt.description && (
              <p>
                <strong>Notes:</strong> {apt.description}
              </p>
            )}
            <div className="item-actions">
              <button
                className="btn-delete"
                onClick={() => onDelete(apt.appointmentId)}
              >
                Delete
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
}

export default AppointmentList;
```

### File: `frontend/src/components/GroupMeetingForm.jsx`

```jsx
import React, { useState } from "react";
import groupMeetingService from "../services/groupMeetingService";

function GroupMeetingForm({ userId, onSave }) {
  const [formData, setFormData] = useState({
    title: "",
    description: "",
    start: "",
    end: "",
    location: "",
    meetingLink: "",
    meetingType: "VIRTUAL",
    participantIds: [userId],
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      await groupMeetingService.create(formData);
      setFormData({
        title: "",
        description: "",
        start: "",
        end: "",
        location: "",
        meetingLink: "",
        meetingType: "VIRTUAL",
        participantIds: [userId],
      });
      onSave();
    } catch (err) {
      setError(err.response?.data || "Failed to create meeting");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h3>➕ Create New Group Meeting</h3>
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          name="title"
          placeholder="Meeting Title"
          value={formData.title}
          onChange={handleChange}
          required
        />
        <textarea
          name="description"
          placeholder="Meeting Description"
          value={formData.description}
          onChange={handleChange}
        />
        <input
          type="datetime-local"
          name="start"
          value={formData.start}
          onChange={handleChange}
          required
        />
        <input
          type="datetime-local"
          name="end"
          value={formData.end}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="location"
          placeholder="Location (if in-person)"
          value={formData.location}
          onChange={handleChange}
        />
        <input
          type="url"
          name="meetingLink"
          placeholder="Meeting Link (if virtual)"
          value={formData.meetingLink}
          onChange={handleChange}
        />
        <select
          name="meetingType"
          value={formData.meetingType}
          onChange={handleChange}
        >
          <option value="VIRTUAL">🌐 Virtual</option>
          <option value="IN_PERSON">🏢 In-Person</option>
          <option value="HYBRID">🔀 Hybrid</option>
        </select>
        <button type="submit" disabled={loading}>
          {loading ? "Creating..." : "Create Meeting"}
        </button>
      </form>
    </div>
  );
}

export default GroupMeetingForm;
```

### File: `frontend/src/components/GroupMeetingList.jsx`

```jsx
import React from "react";

function GroupMeetingList({ meetings, onDelete }) {
  const formatDate = (dateTime) => {
    return new Date(dateTime).toLocaleString("vi-VN");
  };

  const getMeetingTypeEmoji = (type) => {
    switch (type) {
      case "VIRTUAL":
        return "🌐";
      case "IN_PERSON":
        return "🏢";
      case "HYBRID":
        return "🔀";
      default:
        return "📌";
    }
  };

  return (
    <div className="list-container">
      <h3>👥 Upcoming Group Meetings</h3>
      {meetings.length === 0 ? (
        <p>No meetings found</p>
      ) : (
        meetings.map((meeting) => (
          <div key={meeting.meetingId} className="item">
            <h4>
              {getMeetingTypeEmoji(meeting.meetingType)} {meeting.title}
            </h4>
            <p>
              <strong>Description:</strong> {meeting.description}
            </p>
            <p>
              <strong>Start:</strong> {formatDate(meeting.start)}
            </p>
            <p>
              <strong>End:</strong> {formatDate(meeting.end)}
            </p>
            {meeting.location && (
              <p>
                <strong>Location:</strong> {meeting.location}
              </p>
            )}
            {meeting.meetingLink && (
              <p>
                <strong>Link:</strong> {meeting.meetingLink}
              </p>
            )}
            <p>
              <strong>Participants:</strong> {meeting.participantCount}
            </p>
            <div className="item-actions">
              <button
                className="btn-delete"
                onClick={() => onDelete(meeting.meetingId)}
              >
                Delete
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
}

export default GroupMeetingList;
```

### File: `frontend/src/components/NotificationSettings.jsx`

```jsx
import React, { useState, useEffect } from "react";
import notificationService from "../services/notificationService";

function NotificationSettings({ userId }) {
  const [preferences, setPreferences] = useState({
    appointmentReminderEnabled: true,
    groupMeetingInviteEnabled: true,
    conflictDetectionEnabled: true,
    notificationSoundEnabled: true,
    emailNotificationEnabled: false,
    pushNotificationEnabled: true,
    inAppNotificationEnabled: true,
    quietHoursStart: "22:00",
    quietHoursEnd: "08:00",
  });
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");

  useEffect(() => {
    loadPreferences();
  }, []);

  const loadPreferences = async () => {
    setLoading(true);
    try {
      const response = await notificationService.getPreferences(userId);
      setPreferences(response.data);
    } catch (err) {
      console.error("Failed to load preferences");
    } finally {
      setLoading(false);
    }
  };

  const handleToggle = (key) => {
    setPreferences({
      ...preferences,
      [key]: !preferences[key],
    });
  };

  const handleTimeChange = (e) => {
    setPreferences({
      ...preferences,
      [e.target.name]: e.target.value,
    });
  };

  const handleSave = async () => {
    setLoading(true);
    try {
      await notificationService.updatePreferences(userId, preferences);
      setMessage("✅ Notification preferences updated successfully!");
      setTimeout(() => setMessage(""), 3000);
    } catch (err) {
      setMessage("❌ Failed to update preferences");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="settings-container">
      <h3>🔔 Notification Preferences</h3>
      {message && (
        <div className={message.includes("✅") ? "success" : "error"}>
          {message}
        </div>
      )}

      <div className="notification-settings">
        <h4>Notification Types</h4>
        <label>
          <input
            type="checkbox"
            checked={preferences.appointmentReminderEnabled || false}
            onChange={() => handleToggle("appointmentReminderEnabled")}
          />
          Appointment Reminders
        </label>
        <label>
          <input
            type="checkbox"
            checked={preferences.groupMeetingInviteEnabled || false}
            onChange={() => handleToggle("groupMeetingInviteEnabled")}
          />
          Group Meeting Invites
        </label>
        <label>
          <input
            type="checkbox"
            checked={preferences.conflictDetectionEnabled || false}
            onChange={() => handleToggle("conflictDetectionEnabled")}
          />
          Conflict Detection Alerts
        </label>

        <h4 style={{ marginTop: "1.5rem" }}>Delivery Methods</h4>
        <label>
          <input
            type="checkbox"
            checked={preferences.emailNotificationEnabled || false}
            onChange={() => handleToggle("emailNotificationEnabled")}
          />
          Email Notifications
        </label>
        <label>
          <input
            type="checkbox"
            checked={preferences.pushNotificationEnabled || false}
            onChange={() => handleToggle("pushNotificationEnabled")}
          />
          Push Notifications
        </label>
        <label>
          <input
            type="checkbox"
            checked={preferences.inAppNotificationEnabled || false}
            onChange={() => handleToggle("inAppNotificationEnabled")}
          />
          In-App Notifications
        </label>

        <h4 style={{ marginTop: "1.5rem" }}>Sound</h4>
        <label>
          <input
            type="checkbox"
            checked={preferences.notificationSoundEnabled || false}
            onChange={() => handleToggle("notificationSoundEnabled")}
          />
          Enable Notification Sound
        </label>

        <div className="quiet-hours">
          <h4>Quiet Hours (Do Not Disturb)</h4>
          <p
            style={{ fontSize: "0.9rem", color: "#666", marginBottom: "1rem" }}
          >
            Notifications will be silenced during these hours
          </p>
          <div className="quiet-hours-inputs">
            <div>
              <label htmlFor="quietStart">Start Time:</label>
              <input
                id="quietStart"
                type="time"
                name="quietHoursStart"
                value={preferences.quietHoursStart || "22:00"}
                onChange={handleTimeChange}
              />
            </div>
            <div>
              <label htmlFor="quietEnd">End Time:</label>
              <input
                id="quietEnd"
                type="time"
                name="quietHoursEnd"
                value={preferences.quietHoursEnd || "08:00"}
                onChange={handleTimeChange}
              />
            </div>
          </div>
        </div>

        <button
          onClick={handleSave}
          disabled={loading}
          style={{ marginTop: "1.5rem" }}
        >
          {loading ? "Saving..." : "💾 Save Preferences"}
        </button>
      </div>
    </div>
  );
}

export default NotificationSettings;
```

---

## 6. Context (State Management)

### File: `frontend/src/context/AuthContext.jsx`

```jsx
import React, { createContext, useState, useContext } from "react";

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem("token"));

  const login = (userData, token) => {
    setUser(userData);
    setToken(token);
    localStorage.setItem("token", token);
    localStorage.setItem("userId", userData.userId);
  };

  const logout = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
  };

  return (
    <AuthContext.Provider value={{ user, token, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
```

---
