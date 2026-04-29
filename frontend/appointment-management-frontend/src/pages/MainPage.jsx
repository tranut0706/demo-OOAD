import React, { useState, useEffect } from "react";
import { appointmentAPI } from "../services/api";
import AppointmentList from "../components/AppointmentList";
import AddAppointmentForm from "../components/AddAppointmentForm";
import NotificationList from "../components/NotificationList";
import "./MainPage.css";

/**
 * MainPage - Trang chính của ứng dụng
 * 
 * Đóng vai trò UI trong Sequence Diagram:
 * - chooseAddAppointment() -> openAddWindow(slot)
 * - enterDetails(name, location, start, end, reminders) 
 * - validateInput()
 * - requestAddAppointment(user, details)
 * - warnConflicts() -> chooseNewTimeOrReplace()
 * - askJoinGroupMeeting() -> confirmJoin()
 * - <<destroy>> closeAddWindow()
 */
function MainPage({ user, onLogout }) {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showAddForm, setShowAddForm] = useState(false);
  const [isGroupMode, setIsGroupMode] = useState(false);
  const [isNewTimeMode, setIsNewTimeMode] = useState(false); // Track chế độ chọn thời gian mới
  const [error, setError] = useState("");

  // State cho Conflict Dialog (theo Sequence Diagram)
  const [conflictInfo, setConflictInfo] = useState(null); // {conflictWith, conflictAppointmentId}
  const [pendingAppointment, setPendingAppointment] = useState(null); // Dữ liệu cuộc hẹn đang chờ xử lý

  // State cho Group Meeting Dialog (theo Sequence Diagram)
  const [groupMeetingInfo, setGroupMeetingInfo] = useState(null); // {groupMeetingId}

  // Load appointments on component mount
  useEffect(() => {
    if (user) {
      loadAppointments();
    }
  }, [user]);

  // Fetch appointments from backend
  const loadAppointments = async () => {
    setLoading(true);
    setError("");
    try {
      const response = await appointmentAPI.getAppointmentsByUserId(user.userId);
      setAppointments(response.data);
    } catch (err) {
      setError("Không thể tải lịch hẹn: " + (err.response?.data?.message || err.message));
      console.error("Error loading appointments:", err);
    }
    setLoading(false);
  };

  /**
   * chooseAddAppointment() -> detectActiveSlot() -> openAddWindow(slot)
   */
  const handleOpenAddForm = (groupMode = false) => {
    setShowAddForm(true);
    setIsGroupMode(groupMode);
    setError("");
  };

  /**
   * <<destroy>> closeAddWindow()
   */
  const handleCloseAddForm = () => {
    setShowAddForm(false);
    setIsGroupMode(false);
    setIsNewTimeMode(false);
    setPendingAppointment(null);
  };

  /**
   * Xử lý chính: enterDetails() -> validateInput() -> requestAddAppointment(user, details)
   * 
   * Flow theo Sequence Diagram:
   * 1. Gửi request tạo cuộc hẹn
   * 2. Backend trả về:
   *    - SUCCESS -> tạo thành công
   *    - CONFLICT -> hiện dialog chọn thời gian mới hoặc thay thế
   *    - GROUP_MEETING_FOUND -> hiện dialog hỏi gia nhập nhóm
   */
  const handleAddAppointment = async (appointmentData) => {
    try {
      setError("");
      let response;

      if (isGroupMode) {
        // Tạo cuộc họp nhóm
        response = await appointmentAPI.createGroupMeeting(user.userId, appointmentData);
        const result = response.data;
        if (result.status === "SUCCESS") {
          setAppointments([...appointments, result.appointment]);
          handleCloseAddForm();
          setError("");
        }
      } else {
        // requestAddAppointment(user, details)
        response = await appointmentAPI.createAppointment(user.userId, appointmentData);
        const result = response.data;

        if (result.status === "SUCCESS") {
          // Tạo thành công
          setAppointments([...appointments, result.appointment]);
          handleCloseAddForm();
          setError("");
        }
      }
    } catch (err) {
      if (err.response?.status === 409) {
        const result = err.response.data;
        
        if (result.status === "CONFLICT") {
          // [time conflict] -> warnConflicts() -> chooseNewTimeOrReplace()
          setConflictInfo({
            conflictWith: result.conflictWith,
            conflictAppointmentId: result.conflictAppointmentId
          });
          setPendingAppointment(appointmentData);
        } else if (result.status === "GROUP_MEETING_FOUND") {
          // [no conflict] -> findGroupMeeting() -> askJoinGroupMeeting()
          setGroupMeetingInfo({
            groupMeetingId: result.groupMeetingId
          });
          setPendingAppointment(appointmentData);
        }
      } else {
        setError("Lỗi: " + (err.response?.data?.message || err.message));
      }
    }
  };

  /**
   * [choose new time] -> selectNewTime() -> requestAddAppointment(user, updatedDetails)
   */
  const handleChooseNewTime = () => {
    setConflictInfo(null);
    setIsNewTimeMode(true); // Chuyển sang chế độ chọn thời gian mới
    // Giữ form mở để người dùng chọn thời gian mới
    // pendingAppointment vẫn giữ nguyên cho reference
  };

  /**
   * Gửi lại với thời gian mới
   */
  const handleSubmitNewTime = async (appointmentData) => {
    try {
      setError("");
      const response = await appointmentAPI.createWithNewTime(user.userId, appointmentData);
      const result = response.data;

      if (result.status === "SUCCESS") {
        setAppointments([...appointments, result.appointment]);
        handleCloseAddForm();
      }
    } catch (err) {
      setError("Lỗi: " + (err.response?.data?.message || err.message));
    }
  };

  /**
   * [replace old appointment] -> replaceAndSave(user, details)
   */
  const handleReplaceAppointment = async () => {
    if (!pendingAppointment || !conflictInfo) return;

    try {
      setError("");
      const response = await appointmentAPI.replaceAppointment(
        user.userId,
        conflictInfo.conflictAppointmentId,
        pendingAppointment
      );
      const result = response.data;

      if (result.status === "SUCCESS") {
        // Xóa cuộc hẹn cũ khỏi danh sách, thêm cuộc hẹn mới
        const updated = appointments.filter(
          a => a.appointmentId !== conflictInfo.conflictAppointmentId
        );
        updated.push(result.appointment);
        setAppointments(updated);
        setConflictInfo(null);
        setPendingAppointment(null);
        handleCloseAddForm();
      }
    } catch (err) {
      setError("Lỗi khi thay thế: " + (err.response?.data?.message || err.message));
      setConflictInfo(null);
    }
  };

  /**
   * confirmJoin() -> requestJoinGroupMeeting() -> addParticipant(user) -> joined()
   */
  const handleJoinGroupMeeting = async () => {
    if (!groupMeetingInfo) return;

    try {
      setError("");
      const reminders = pendingAppointment?.reminders || [];
      const response = await appointmentAPI.joinGroupMeeting(
        user.userId,
        groupMeetingInfo.groupMeetingId,
        { reminders }
      );
      const result = response.data;

      if (result.status === "SUCCESS") {
        setAppointments([...appointments, result.appointment]);
        setGroupMeetingInfo(null);
        setPendingAppointment(null);
        handleCloseAddForm();
      }
    } catch (err) {
      setError("Không thể gia nhập nhóm: " + (err.response?.data?.message || err.message));
      setGroupMeetingInfo(null);
    }
  };

  /**
   * Hủy gia nhập nhóm -> tạo cuộc hẹn bình thường
   */
  const handleDeclineJoin = () => {
    setGroupMeetingInfo(null);
    // Cho phép tạo bình thường
    if (pendingAppointment) {
      handleSubmitNewTime(pendingAppointment);
    }
  };

  // Handle deleting appointment
  const handleDeleteAppointment = async (appointmentId) => {
    if (window.confirm("Bạn có chắc muốn xóa cuộc hẹn này?")) {
      try {
        await appointmentAPI.deleteAppointment(appointmentId);
        setAppointments(
          appointments.filter((apt) => apt.appointmentId !== appointmentId)
        );
        setError("");
      } catch (err) {
        setError("Lỗi khi xóa: " + (err.response?.data?.message || err.message));
      }
    }
  };

  return (
    <div className="main-page">
      {/* Header */}
      <header className="page-header">
        <div className="header-left">
          <h1>📅 Quản Lý Lịch Hẹn</h1>
          <p>Xin chào, <strong>{user.name}</strong></p>
        </div>
        <button className="btn-logout" onClick={onLogout}>Đăng xuất</button>
      </header>

      {/* Error Message */}
      {error && <div className="error-message">{error}</div>}

      {/* Conflict Dialog - warnConflicts() -> chooseNewTimeOrReplace() */}
      {conflictInfo && (
        <div className="conflict-overlay">
          <div className="conflict-dialog">
            <h3>⚠️ Xung đột thời gian!</h3>
            <p>
              Cuộc hẹn của bạn trùng thời gian với: <span className="conflict-name">{conflictInfo.conflictWith}</span>.
              <br/>Bạn muốn làm gì?
            </p>
            <div className="conflict-actions">
              <button className="btn-new-time" onClick={handleChooseNewTime}>
                🕐 Chọn thời gian mới
              </button>
              <button className="btn-replace" onClick={handleReplaceAppointment}>
                🔄 Thay thế lịch cũ
              </button>
              <button className="btn-cancel-conflict" onClick={() => {
                setConflictInfo(null);
                setPendingAppointment(null);
              }}>
                ✕ Hủy
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Group Meeting Dialog - askJoinGroupMeeting() -> confirmJoin() */}
      {groupMeetingInfo && (
        <div className="conflict-overlay">
          <div className="group-dialog">
            <h3>👥 Phát hiện cuộc họp nhóm!</h3>
            <p>
              Có cuộc họp nhóm đang diễn ra vào thời gian này.
              <br/>Bạn muốn gia nhập không?
            </p>
            <div className="group-actions">
              <button className="btn-join" onClick={handleJoinGroupMeeting}>
                ✓ Gia nhập nhóm
              </button>
              <button className="btn-cancel-join" onClick={handleDeclineJoin}>
                Tạo cuộc hẹn riêng
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Main Layout */}
      <div className="page-layout">
        <div className="main-content">
          {/* Action Buttons - chooseAddAppointment() */}
          <div className="actions-section">
            <button
              className="btn-primary"
              onClick={() => {
                if (showAddForm && !isGroupMode) {
                  handleCloseAddForm();
                } else {
                  handleOpenAddForm(false);
                }
              }}
            >
              {showAddForm && !isGroupMode ? "✕ Hủy" : "➕ Thêm Lịch Hẹn"}
            </button>
            <button
              className="btn-group"
              onClick={() => handleOpenAddForm(true)}
            >
              👥 Tạo Cuộc Họp Nhóm
            </button>
            <button
              className="btn-secondary"
              onClick={loadAppointments}
              disabled={loading}
            >
              {loading ? "Đang tải..." : "🔄 Làm mới"}
            </button>
          </div>

          {/* Add Form - openAddWindow(slot) */}
          {showAddForm && (
            <div className="form-container">
              <h3>{isGroupMode ? "👥 Tạo Cuộc Họp Nhóm Mới" : "📝 Thêm Lịch Hẹn"}</h3>
              <AddAppointmentForm
                onSubmit={isNewTimeMode ? handleSubmitNewTime : handleAddAppointment}
                onCancel={handleCloseAddForm}
                isNewTimeMode={isNewTimeMode}
              />
            </div>
          )}

          {/* Appointments List */}
          <div className="appointments-section">
            <h2>Lịch hẹn của bạn ({appointments.length})</h2>
            {loading ? (
              <p className="loading">Đang tải lịch hẹn...</p>
            ) : appointments.length === 0 ? (
              <p className="empty-state">
                Chưa có lịch hẹn nào. Hãy thêm mới ngay! 🎯
              </p>
            ) : (
              <AppointmentList
                appointments={appointments}
                onDeleteAppointment={handleDeleteAppointment}
              />
            )}
          </div>
        </div>

        {/* Side Panel - Notifications */}
        <aside className="side-panel">
          <NotificationList appointments={appointments} />
        </aside>
      </div>
    </div>
  );
}

export default MainPage;
