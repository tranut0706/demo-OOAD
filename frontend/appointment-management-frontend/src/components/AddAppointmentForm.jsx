import React, { useState } from "react";
import "./AddAppointmentForm.css";

/**
 * AddAppointmentForm
 * 
 * Theo Sequence Diagram:
 * enterDetails(name, location, start, end, reminders)
 * validateInput() - kiểm tra dữ liệu đầu vào
 */
function AddAppointmentForm({ onSubmit, onCancel }) {
  const [formData, setFormData] = useState({
    name: "",
    location: "",
    start: "",
    end: "",
  });

  // Danh sách nhắc nhở - theo Class Diagram: Appointment 1 -- 0..* Reminder
  const [reminders, setReminders] = useState([]);
  const [showReminderForm, setShowReminderForm] = useState(false);
  const [reminderData, setReminderData] = useState({
    remindAt: "",
    type: "NOTIFICATION",
  });

  const [error, setError] = useState("");

  // Handle form input changes
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
    setError("");
  };

  // Thêm reminder vào danh sách
  const handleAddReminder = () => {
    if (!reminderData.remindAt) {
      setError("Vui lòng chọn thời gian nhắc nhở");
      return;
    }

    // Validate: remind time phải trước end time
    if (formData.end) {
      const remindTime = new Date(reminderData.remindAt);
      const endTime = new Date(formData.end);
      if (remindTime >= endTime) {
        setError("Thời gian nhắc nhở phải trước khi cuộc hẹn kết thúc");
        return;
      }
    }

    setReminders([...reminders, { ...reminderData }]);
    setReminderData({ remindAt: "", type: "NOTIFICATION" });
    setShowReminderForm(false);
    setError("");
  };

  // Xóa reminder khỏi danh sách
  const handleRemoveReminder = (index) => {
    setReminders(reminders.filter((_, i) => i !== index));
  };

  /**
   * validateInput() - Theo Sequence Diagram
   * Kiểm tra tất cả trường bắt buộc
   */
  const handleSubmit = (e) => {
    e.preventDefault();

    // Validate name
    if (!formData.name.trim()) {
      setError("Vui lòng nhập tên cuộc hẹn");
      return;
    }

    // Validate start & end
    if (!formData.start || !formData.end) {
      setError("Vui lòng chọn thời gian bắt đầu và kết thúc");
      return;
    }

    const startTime = new Date(formData.start);
    const endTime = new Date(formData.end);

    // Check if end time is after start time
    if (endTime <= startTime) {
      setError("Thời gian kết thúc phải sau thời gian bắt đầu");
      return;
    }

    // Prepare appointment data in ISO 8601 format
    const appointmentData = {
      name: formData.name,
      location: formData.location || null,
      start: startTime.toISOString(),
      end: endTime.toISOString(),
      reminders: reminders.map(r => ({
        remindAt: new Date(r.remindAt).toISOString(),
        type: r.type,
      })),
    };

    // Submit to parent
    onSubmit(appointmentData);

    // Reset form
    setFormData({ name: "", location: "", start: "", end: "" });
    setReminders([]);
  };

  const reminderTypeOptions = [
    { value: "NOTIFICATION", label: "🔔 Thông báo" },
    { value: "EMAIL", label: "📧 Email" },
    { value: "SMS", label: "💬 SMS" },
  ];

  return (
    <form className="add-appointment-form" onSubmit={handleSubmit}>
      {error && <div className="form-error">{error}</div>}

      <div className="form-group">
        <label htmlFor="name">Tên cuộc hẹn *</label>
        <input
          type="text"
          id="name"
          name="name"
          value={formData.name}
          onChange={handleChange}
          placeholder="VD: Họp nhóm OOAD"
          maxLength={255}
          required
        />
      </div>

      <div className="form-group">
        <label htmlFor="location">Địa điểm</label>
        <input
          type="text"
          id="location"
          name="location"
          value={formData.location}
          onChange={handleChange}
          placeholder="VD: Phòng họp A"
          maxLength={255}
        />
      </div>

      <div className="form-row">
        <div className="form-group">
          <label htmlFor="start">Bắt đầu *</label>
          <input
            type="datetime-local"
            id="start"
            name="start"
            value={formData.start}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="end">Kết thúc *</label>
          <input
            type="datetime-local"
            id="end"
            name="end"
            value={formData.end}
            onChange={handleChange}
            required
          />
        </div>
      </div>

      {/* === Phần Nhắc nhở - opt [reminders selected] === */}
      <div className="reminders-form-section">
        <div className="reminders-header">
          <label>🔔 Nhắc nhở ({reminders.length})</label>
          <button
            type="button"
            className="btn-add-reminder"
            onClick={() => setShowReminderForm(!showReminderForm)}
          >
            {showReminderForm ? "✕" : "+ Thêm"}
          </button>
        </div>

        {/* Danh sách reminders đã thêm */}
        {reminders.length > 0 && (
          <div className="reminders-preview">
            {reminders.map((rem, index) => (
              <div key={index} className="reminder-tag">
                <span className="reminder-tag-type">
                  {reminderTypeOptions.find(o => o.value === rem.type)?.label || rem.type}
                </span>
                <span className="reminder-tag-time">
                  {new Date(rem.remindAt).toLocaleString("vi-VN")}
                </span>
                <button
                  type="button"
                  className="reminder-tag-remove"
                  onClick={() => handleRemoveReminder(index)}
                >
                  ×
                </button>
              </div>
            ))}
          </div>
        )}

        {/* Form thêm reminder mới */}
        {showReminderForm && (
          <div className="reminder-input-group">
            <div className="reminder-input-row">
              <div className="form-group">
                <label>Thời gian nhắc</label>
                <input
                  type="datetime-local"
                  value={reminderData.remindAt}
                  onChange={(e) => setReminderData({ ...reminderData, remindAt: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Loại</label>
                <select
                  value={reminderData.type}
                  onChange={(e) => setReminderData({ ...reminderData, type: e.target.value })}
                  className="reminder-select"
                >
                  {reminderTypeOptions.map(opt => (
                    <option key={opt.value} value={opt.value}>{opt.label}</option>
                  ))}
                </select>
              </div>
            </div>
            <button type="button" className="btn-confirm-reminder" onClick={handleAddReminder}>
              ✓ Xác nhận nhắc nhở
            </button>
          </div>
        )}
      </div>

      {/* Submit buttons */}
      <div className="form-actions">
        <button type="submit" className="btn-submit">
          ✓ Tạo cuộc hẹn
        </button>
        <button type="button" className="btn-cancel" onClick={onCancel}>
          ✕ Hủy bỏ
        </button>
      </div>
    </form>
  );
}

export default AddAppointmentForm;
