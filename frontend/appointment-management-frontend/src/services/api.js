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

// User APIs
export const userAPI = {
  getUserById: (userId) => apiClient.get(`/users/${userId}`),
  createUser: (userData) => apiClient.post("/users", userData),
  updateUser: (userId, userData) => apiClient.put(`/users/${userId}`, userData),
  deleteUser: (userId) => apiClient.delete(`/users/${userId}`),
};

// Appointment APIs
export const appointmentAPI = {
  getAppointmentsByUserId: (userId) =>
    apiClient.get(`/appointments/user/${userId}`),
  createAppointment: (userId, appointmentData) =>
    apiClient.post(`/appointments?userId=${userId}`, appointmentData),
  getAppointmentById: (appointmentId) =>
    apiClient.get(`/appointments/${appointmentId}`),
  updateAppointment: (appointmentId, appointmentData) =>
    apiClient.put(`/appointments/${appointmentId}`, appointmentData),
  deleteAppointment: (appointmentId) =>
    apiClient.delete(`/appointments/${appointmentId}`),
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
