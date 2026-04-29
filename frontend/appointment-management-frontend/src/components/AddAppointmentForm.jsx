import React, { useState } from "react";
import "./AddAppointmentForm.css";

function AddAppointmentForm({ onSubmit, onCancel }) {
  const [formData, setFormData] = useState({
    name: "",
    location: "",
    start: "",
    end: "",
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

  // Handle form submission - follows sequence diagram validation
  const handleSubmit = (e) => {
    e.preventDefault();

    // Basic validation
    if (!formData.name.trim()) {
      setError("Appointment name is required");
      return;
    }

    if (!formData.start || !formData.end) {
      setError("Start and end time are required");
      return;
    }

    const startTime = new Date(formData.start);
    const endTime = new Date(formData.end);

    // Check if end time is after start time
    if (endTime <= startTime) {
      setError("End time must be after start time");
      return;
    }

    // Prepare appointment data in ISO 8601 format
    const appointmentData = {
      name: formData.name,
      location: formData.location || null,
      start: startTime.toISOString(),
      end: endTime.toISOString(),
    };

    // Submit to parent
    onSubmit(appointmentData);

    // Reset form
    setFormData({
      name: "",
      location: "",
      start: "",
      end: "",
    });
  };

  return (
    <form className="add-appointment-form" onSubmit={handleSubmit}>
      <h3>Add New Appointment</h3>

      {error && <div className="form-error">{error}</div>}

      <div className="form-group">
        <label htmlFor="name">Appointment Name *</label>
        <input
          type="text"
          id="name"
          name="name"
          value={formData.name}
          onChange={handleChange}
          placeholder="e.g., Team Meeting"
          maxLength={255}
          required
        />
      </div>

      <div className="form-group">
        <label htmlFor="location">Location</label>
        <input
          type="text"
          id="location"
          name="location"
          value={formData.location}
          onChange={handleChange}
          placeholder="e.g., Conference Room A"
          maxLength={255}
        />
      </div>

      <div className="form-row">
        <div className="form-group">
          <label htmlFor="start">Start Time *</label>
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
          <label htmlFor="end">End Time *</label>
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

      <div className="form-actions">
        <button type="submit" className="btn-submit">
          ✓ Create Appointment
        </button>
        <button type="button" className="btn-cancel" onClick={onCancel}>
          ✕ Cancel
        </button>
      </div>
    </form>
  );
}

export default AddAppointmentForm;
