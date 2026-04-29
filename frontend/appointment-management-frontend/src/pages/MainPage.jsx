import React, { useState, useEffect } from "react";
import { appointmentAPI } from "../services/api";
import AppointmentList from "../components/AppointmentList";
import AddAppointmentForm from "../components/AddAppointmentForm";
import "./MainPage.css";

function MainPage() {
  const [userId] = useState("USER001");
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showAddForm, setShowAddForm] = useState(false);
  const [error, setError] = useState("");

  // Load appointments on component mount
  useEffect(() => {
    loadAppointments();
  }, []);

  // Fetch appointments from backend
  const loadAppointments = async () => {
    setLoading(true);
    setError("");
    try {
      const response = await appointmentAPI.getAppointmentsByUserId(userId);
      setAppointments(response.data);
    } catch (err) {
      setError(
        "Failed to load appointments: " + (err.response?.data || err.message),
      );
      console.error("Error loading appointments:", err);
    }
    setLoading(false);
  };

  // Handle adding new appointment
  const handleAddAppointment = async (appointmentData) => {
    try {
      const response = await appointmentAPI.createAppointment(
        userId,
        appointmentData,
      );
      setAppointments([...appointments, response.data]);
      setShowAddForm(false);
      setError("");
      alert("Appointment added successfully!");
    } catch (err) {
      setError(
        "Failed to add appointment: " + (err.response?.data || err.message),
      );
      console.error("Error adding appointment:", err);
    }
  };

  // Handle deleting appointment
  const handleDeleteAppointment = async (appointmentId) => {
    if (window.confirm("Are you sure you want to delete this appointment?")) {
      try {
        await appointmentAPI.deleteAppointment(appointmentId);
        setAppointments(
          appointments.filter((apt) => apt.appointmentId !== appointmentId),
        );
        setError("");
      } catch (err) {
        setError(
          "Failed to delete appointment: " +
            (err.response?.data || err.message),
        );
        console.error("Error deleting appointment:", err);
      }
    }
  };

  return (
    <div className="main-page">
      <header className="page-header">
        <h1>📅 Appointment Management System</h1>
        <p>User: {userId}</p>
      </header>

      {error && <div className="error-message">{error}</div>}

      <div className="page-content">
        <div className="actions-section">
          <button
            className="btn-primary"
            onClick={() => setShowAddForm(!showAddForm)}
          >
            {showAddForm ? "✕ Cancel" : "➕ Add Calendar Appointment"}
          </button>
          <button
            className="btn-secondary"
            onClick={loadAppointments}
            disabled={loading}
          >
            {loading ? "Loading..." : "🔄 Refresh"}
          </button>
        </div>

        {showAddForm && (
          <div className="form-container">
            <AddAppointmentForm
              onSubmit={handleAddAppointment}
              onCancel={() => setShowAddForm(false)}
            />
          </div>
        )}

        <div className="appointments-section">
          <h2>Your Appointments ({appointments.length})</h2>
          {loading ? (
            <p className="loading">Loading appointments...</p>
          ) : appointments.length === 0 ? (
            <p className="empty-state">
              No appointments found. Click "Add Calendar Appointment" to create
              one.
            </p>
          ) : (
            <AppointmentList
              appointments={appointments}
              onDeleteAppointment={handleDeleteAppointment}
            />
          )}
        </div>
      </div>
    </div>
  );
}

export default MainPage;
