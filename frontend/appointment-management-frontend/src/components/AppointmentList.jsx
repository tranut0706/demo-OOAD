import React from "react";
import { format } from "date-fns";
import "./AppointmentList.css";

function AppointmentList({ appointments, onDeleteAppointment }) {
  const formatDateTime = (dateString) => {
    try {
      return format(new Date(dateString), "dd/MM/yyyy HH:mm");
    } catch (err) {
      return dateString;
    }
  };

  /**
   * getDuration() - Theo Class Diagram
   * Hiển thị thời lượng cuộc hẹn
   */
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
      return `${mins} phút`;
    } catch (err) {
      return "N/A";
    }
  };

  // Phân loại: cuộc hẹn nhóm vs cá nhân
  const isGroupMeeting = (appointment) => {
    return appointment.groupMeetingId != null;
  };

  return (
    <div className="appointment-list">
      {appointments.length === 0 ? (
        <p className="empty-message">Chưa có cuộc hẹn nào</p>
      ) : (
        <div className="appointments-grid">
          {appointments.map((appointment) => (
            <div
              key={appointment.appointmentId}
              className={`appointment-card ${isGroupMeeting(appointment) ? "group-card" : ""}`}
            >
              {/* Badge cho group meeting */}
              {isGroupMeeting(appointment) && (
                <div className="group-badge">👥 Họp nhóm</div>
              )}

              <div className="appointment-header">
                <h4 className="appointment-title">{appointment.name}</h4>
                <button
                  className="btn-delete"
                  onClick={() => onDeleteAppointment(appointment.appointmentId)}
                  title="Xóa cuộc hẹn"
                >
                  🗑️
                </button>
              </div>

              {appointment.location && (
                <div className="appointment-detail">
                  <span className="detail-icon">📍</span>
                  <span className="detail-value">{appointment.location}</span>
                </div>
              )}

              <div className="appointment-detail">
                <span className="detail-icon">🕐</span>
                <span className="detail-value">
                  {formatDateTime(appointment.start)} → {formatDateTime(appointment.end)}
                </span>
              </div>

              <div className="appointment-detail">
                <span className="detail-icon">⏱️</span>
                <span className="detail-value duration-value">
                  {getDuration(appointment.start, appointment.end)}
                </span>
              </div>

              {/* Reminders */}
              {appointment.reminders && appointment.reminders.length > 0 && (
                <div className="reminders-section">
                  <h5>🔔 Nhắc nhở ({appointment.reminders.length})</h5>
                  <ul className="reminders-list">
                    {appointment.reminders.map((reminder) => (
                      <li key={reminder.reminderId} className="reminder-item">
                        <span className="reminder-time">{formatDateTime(reminder.remindAt)}</span>
                        <span className="reminder-type">{reminder.type}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default AppointmentList;
