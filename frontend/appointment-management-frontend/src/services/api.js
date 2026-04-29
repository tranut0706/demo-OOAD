// API Service for communicating with backend
import axios from "axios";

const API_BASE_URL = "http://localhost:8080/api";

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Auth APIs
export const authAPI = {
  login: (credentials) => apiClient.post("/auth/login", credentials),
  register: (userData) => apiClient.post("/auth/register", userData),
};

// User APIs
export const userAPI = {
  getUserById: (userId) => apiClient.get(`/users/${userId}`),
  updateUser: (userId, userData) => apiClient.put(`/users/${userId}`, userData),
  deleteUser: (userId) => apiClient.delete(`/users/${userId}`),
};

// Appointment APIs - Theo Sequence Diagram
export const appointmentAPI = {
  // Lấy danh sách cuộc hẹn theo userId
  getAppointmentsByUserId: (userId) =>
    apiClient.get(`/appointments/user/${userId}`),

  // requestAddAppointment(user, details) - Flow chính
  // Trả về: { status: "SUCCESS"|"CONFLICT"|"GROUP_MEETING_FOUND", ... }
  createAppointment: (userId, appointmentData) =>
    apiClient.post(`/appointments?userId=${userId}`, appointmentData),

  // requestAddAppointment(user, updatedDetails) - Chọn thời gian mới
  createWithNewTime: (userId, appointmentData) =>
    apiClient.post(`/appointments/new-time?userId=${userId}`, appointmentData),

  // replaceAndSave(user, details) - Thay thế cuộc hẹn cũ
  replaceAppointment: (userId, oldAppointmentId, appointmentData) =>
    apiClient.post(
      `/appointments/replace?userId=${userId}&oldAppointmentId=${oldAppointmentId}`,
      appointmentData
    ),

  getAppointmentById: (appointmentId) =>
    apiClient.get(`/appointments/${appointmentId}`),

  updateAppointment: (appointmentId, appointmentData) =>
    apiClient.put(`/appointments/${appointmentId}`, appointmentData),

  deleteAppointment: (appointmentId) =>
    apiClient.delete(`/appointments/${appointmentId}`),

  // requestJoinGroupMeeting() -> addParticipant(user)
  joinGroupMeeting: (userId, groupMeetingId, data) =>
    apiClient.post(
      `/appointments/join?userId=${userId}&groupMeetingId=${groupMeetingId}`,
      data || {}
    ),

  // Tạo cuộc họp nhóm mới
  createGroupMeeting: (userId, appointmentData) =>
    apiClient.post(`/appointments/group?userId=${userId}`, appointmentData),
};

// Reminder APIs
export const reminderAPI = {
  addReminder: (appointmentId, reminderData) =>
    apiClient.post(`/appointments/${appointmentId}/reminders`, reminderData),
  getRemindersByAppointmentId: (appointmentId) =>
    apiClient.get(`/appointments/${appointmentId}/reminders`),
  deleteReminder: (reminderId) =>
    apiClient.delete(`/appointments/reminders/${reminderId}`),
};

export default apiClient;
