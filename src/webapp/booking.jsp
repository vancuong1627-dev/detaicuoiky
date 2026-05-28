<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.model.Court" %>
<%@ page import="common.model.Booking" %>
<%@ page import="common.model.User" %>
<%
    List<Court> courts = (List<Court>) request.getAttribute("courts");
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    String selectedDate = (String) request.getAttribute("selectedDate");
    Integer selectedCourtId = (Integer) request.getAttribute("selectedCourtId");
    
    User loggedInUser = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đặt Sân - Hệ Thống Đặt Sân Thể Thao</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <jsp:include page="navbar.jsp" />

    <div class="container">
        <h1 class="page-title">Đặt Sân Thể Thao</h1>
        <p class="page-subtitle">Chọn khung giờ phù hợp và thực hiện đặt lịch online tiện lợi.</p>

        <%
            String error = (String) request.getAttribute("errorMessage");
            String success = (String) request.getAttribute("successMessage");
            if (error != null) {
        %>
            <div class="alert alert-danger">
                ⚠️ <%= error %>
            </div>
        <% } %>

        <% if (success != null) { %>
            <div class="alert alert-success">
                ✅ <%= success %>
            </div>
        <% } %>

        <% if (loggedInUser == null) { %>
            <div class="alert alert-danger" style="margin-bottom: 2rem; border-color: rgba(255, 23, 68, 0.4);">
                🔒 Bạn cần <a href="<%= request.getContextPath() %>/login" style="color: var(--primary-color); font-weight: 600; text-decoration: underline;">Đăng Nhập</a> để thực hiện đặt sân. Nếu chưa có tài khoản, hãy <a href="<%= request.getContextPath() %>/register" style="color: var(--primary-color); font-weight: 600; text-decoration: underline;">Đăng Ký</a> ngay!
            </div>
        <% } %>

        <!-- Filter Form for Schedule -->
        <div style="background: var(--surface-color); border: 1px solid var(--border-color); border-radius: var(--radius-md); padding: 1.2rem; margin-bottom: 2rem;">
            <form action="<%= request.getContextPath() %>/booking" method="get" style="display: flex; gap: 1.5rem; flex-wrap: wrap; align-items: flex-end;">
                <div class="form-group" style="margin-bottom: 0; flex: 1; min-width: 200px;">
                    <label for="filterDate" class="form-label">Xem lịch đặt sân ngày</label>
                    <input type="date" id="filterDate" name="date" class="form-control" value="<%= selectedDate %>" onchange="this.form.submit()">
                </div>
                
                <div class="form-group" style="margin-bottom: 0; flex: 1; min-width: 200px;">
                    <label for="filterCourt" class="form-label">Lọc theo sân</label>
                    <select id="filterCourt" name="courtId" class="form-control" onchange="this.form.submit()">
                        <option value="0">Tất cả các sân</option>
                        <% if (courts != null) { %>
                            <% for (Court court : courts) { %>
                                <option value="<%= court.getCourtId() %>" <%= selectedCourtId != null && selectedCourtId == court.getCourtId() ? "selected" : "" %>>
                                    <%= court.getCourtName() %> (<%= court.isBadminton() ? "Cầu lông" : court.isFootball() ? "Bóng đá" : court.getCourtType() %>)
                                </option>
                            <% } %>
                        <% } %>
                    </select>
                </div>
                
                <button type="submit" class="btn btn-outline" style="height: 44px; min-width: 120px;">Tải Lại</button>
            </form>
        </div>

        <div class="booking-layout">
            <!-- Left: Current Booking Schedule -->
            <div>
                <h3 style="font-size: 1.3rem; font-weight: 700; margin-bottom: 1rem; color: var(--primary-color);">
                    📅 Lịch Đặt Ngày <%= selectedDate %>
                </h3>
                
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Sân</th>
                                <th>Khung giờ</th>
                                <th>Người đặt</th>
                                <th>Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <%
                                boolean hasBookings = false;
                                if (bookings != null && !bookings.isEmpty()) {
                                    for (Booking b : bookings) {
                                        // Filter by court if selected
                                        if (selectedCourtId != null && selectedCourtId > 0 && b.getCourtId() != selectedCourtId) {
                                            continue;
                                        }
                                        hasBookings = true;
                            %>
                                <tr>
                                    <td><strong><%= b.getCourtName() %></strong></td>
                                    <td style="color: var(--primary-color); font-weight: 600;">
                                        <%= b.getStartTime() %> - <%= b.getEndTime() %>
                                    </td>
                                    <td><%= b.getCustomerName() %></td>
                                    <td>
                                        <% if ("BOOKED".equals(b.getStatus())) { %>
                                            <span class="badge badge-booked">🟡 Đã đặt</span>
                                        <% } else if ("PLAYING".equals(b.getStatus())) { %>
                                            <span class="badge badge-playing">🔴 Đang đá/chơi</span>
                                        <% } else { %>
                                            <span class="badge badge-available">🟢 Hoàn thành</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <%
                                    }
                                }
                                
                                if (!hasBookings) {
                            %>
                                <tr>
                                    <td colspan="4" style="text-align: center; color: var(--text-secondary); padding: 3rem 1.5rem;">
                                        Không có lịch đặt nào được ghi nhận cho ngày này. Hãy là người đầu tiên đặt sân!
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Right: Booking Form -->
            <div>
                <div class="card" style="background: rgba(19, 26, 48, 0.9); border-color: rgba(0, 242, 254, 0.15);">
                    <h3 style="font-size: 1.4rem; font-weight: 700; margin-bottom: 1.5rem; border-bottom: 1px solid var(--border-color); padding-bottom: 0.8rem;">
                        👉 Phiếu Đặt Sân
                    </h3>
                    
                    <form action="<%= request.getContextPath() %>/booking" method="post">
                        <div class="form-group">
                            <label for="courtId" class="form-label">Chọn Sân</label>
                            <select id="courtId" name="courtId" class="form-control" required>
                                <option value="" disabled <%= selectedCourtId == null || selectedCourtId == 0 ? "selected" : "" %>>-- Chọn sân muốn đặt --</option>
                                <% if (courts != null) { %>
                                    <% for (Court court : courts) { %>
                                        <option value="<%= court.getCourtId() %>" <%= selectedCourtId != null && selectedCourtId == court.getCourtId() ? "selected" : "" %>>
                                            <%= court.getCourtName() %> (<%= String.format("%,.0f", court.getPricePerHour()) %> VNĐ/h)
                                        </option>
                                    <% } %>
                                <% } %>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="bookingDate" class="form-label">Ngày Đặt Sân</label>
                            <input type="date" id="bookingDate" name="bookingDate" class="form-control" value="<%= selectedDate %>" required>
                        </div>

                        <div class="form-group">
                            <label for="startTime" class="form-label">Giờ Bắt Đầu</label>
                            <input type="time" id="startTime" name="startTime" class="form-control" step="1800" placeholder="HH:mm" required>
                            <small style="color: var(--text-secondary); font-size: 0.8rem; display: block; margin-top: 0.25rem;">Ví dụ: 17:00, 18:30 (bước 30 phút)</small>
                        </div>

                        <div class="form-group">
                            <label for="endTime" class="form-label">Giờ Kết Thúc</label>
                            <input type="time" id="endTime" name="endTime" class="form-control" step="1800" placeholder="HH:mm" required>
                            <small style="color: var(--text-secondary); font-size: 0.8rem; display: block; margin-top: 0.25rem;">Ví dụ: 19:00, 20:00 (bước 30 phút)</small>
                        </div>

                        <% if (loggedInUser != null) { %>
                            <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 1rem;">
                                Xác Nhận Đặt Sân
                            </button>
                        <% } else { %>
                            <button type="button" class="btn btn-outline" style="width: 100%; margin-top: 1rem; cursor: not-allowed;" disabled>
                                Vui Lòng Đăng Nhập
                            </button>
                        <% } %>
                    </form>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
