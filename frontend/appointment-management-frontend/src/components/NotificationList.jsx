import React, { useState, useEffect } from 'react';
import { reminderAPI } from '../services/api';
import './NotificationList.css';

const NotificationList = ({ appointments }) => {
  const [reminders, setReminders] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchAllReminders = async () => {
      if (!appointments || appointments.length === 0) return;
      
      setLoading(true);
      try {
        const allReminders = [];
        for (const app of appointments) {
          const res = await reminderAPI.getRemindersByAppointmentId(app.appointmentId);
          if (res.data) {
            // Thêm tên cuộc hẹn vào mỗi reminder để hiển thị
            const remindersWithAppName = res.data.map(r => ({
              ...r,
              appointmentName: app.name
            }));
            allReminders.push(...remindersWithAppName);
          }
        }
        // Sắp xếp theo thời gian nhắc nhở
        allReminders.sort((a, b) => new Date(a.remindAt) - new Date(b.remindAt));
        setReminders(allReminders);
      } catch (err) {
        console.error("Lỗi khi tải thông báo:", err);
      } finally {
        setLoading(false);
      }
    };

    fetchAllReminders();
  }, [appointments]);

  const handleDelete = async (id) => {
    try {
      await reminderAPI.deleteReminder(id);
      setReminders(reminders.filter(r => r.reminderId !== id));
    } catch (err) {
      alert("Không thể xóa thông báo");
    }
  };

  if (loading && reminders.length === 0) return <div className="notif-loading">Đang tải thông báo...</div>;

  return (
    <div className="notif-panel">
      <h3>🔔 Thông báo & Nhắc nhở</h3>
      {reminders.length === 0 ? (
        <p className="notif-empty">Không có nhắc nhở nào</p>
      ) : (
        <div className="notif-list">
          {reminders.map((notif) => (
            <div key={notif.reminderId} className="notif-item">
              <div className="notif-content">
                <span className="notif-type">{notif.type}</span>
                <p className="notif-text">
                  Nhắc nhở cho: <strong>{notif.appointmentName}</strong>
                </p>
                <small className="notif-time">
                  {new Date(notif.remindAt).toLocaleString('vi-VN')}
                </small>
              </div>
              <button onClick={() => handleDelete(notif.reminderId)} className="notif-delete">×</button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default NotificationList;
