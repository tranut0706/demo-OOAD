import React from "react";
import { format } from "date-fns";
import "./AppointmentList.css";

function AppointmentList({ appointments, onDeleteAppointment }) {
  const formatDateTime = (dateString) => {
    try {
      return format(new Date(dateString), "dd/MM/yyyy HH:mm:ss");
    } catch (err) {
      return dateString;
    }
  };

  const getDuration = (startStr, endStr) => {
    try {
      const start = new Date(startStr);
      const end = new Date(endStr);
      const minutes = Math.floor((end - start) / (1000 * 60));
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;

      if (hours > 0) {
        return `${hours}h ${mins}m`;
      }
      return `${mins}m`;
    } catch (err) {
      return "N/A";
    }
  };

  return (
    <div className="appointment-list">
      {appointments.length === 0 ? (
        <p className="empty-message">No appointments to display</p>
      ) : (
        <div className="appointments-grid">
          {appointments.map((appointment) => (
            <div key={appointment.appointmentId} className="appointment-card">
              <div className="appointment-header">
                <h4 className="appointment-title">{appointment.name}</h4>
                <button
                  className="btn-delete"
                  onClick={() => onDeleteAppointment(appointment.appointmentId)}
                  title="Delete appointment"
                >
                  🗑️
                </button>
              </div>

              {appointment.location && (
                <div className="appointment-detail">
                  <span className="detail-label">📍 Location:</span>
                  <span className="detail-value">{appointment.location}</span>
                </div>
              )}

              <div className="appointment-detail">
                <span className="detail-label">🕐 Start:</span>
                <span className="detail-value">
                  {formatDateTime(appointment.start)}
                </span>
              </div>

              <div className="appointment-detail">
                <span className="detail-label">🕑 End:</span>
                <span className="detail-value">
                  {formatDateTime(appointment.end)}
                </span>
              </div>

              <div className="appointment-detail">
                <span className="detail-label">⏱️ Duration:</span>
                <span className="detail-value">
                  {getDuration(appointment.start, appointment.end)}
                </span>
              </div>

              {appointment.reminders && appointment.reminders.length > 0 && (
                <div className="reminders-section">
                  <h5>Reminders ({appointment.reminders.length})</h5>
                  <ul className="reminders-list">
                    {appointment.reminders.map((reminder) => (
                      <li key={reminder.reminderId} className="reminder-item">
                        <span>{formatDateTime(reminder.remindAt)}</span>
                        <span className="reminder-type">{reminder.type}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              <div className="appointment-id">
                <small>ID: {appointment.appointmentId}</small>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default AppointmentList;
