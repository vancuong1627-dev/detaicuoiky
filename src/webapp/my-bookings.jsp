<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.model.Booking" %>
<%@ page import="common.model.User" %>
<%
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    User loggedInUser = (User) session.getAttribute("user");
    if (loggedInUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đơn Đặt Của Tôi - Hệ Thống Đặt Sân Thể Thao</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <jsp:include page="navbar.jsp" />

    <div class="container">
        <h1 class="page-title">Đơn Đặt Của Tôi</h1>
        <p class="page-subtitle">Theo dõi, kiểm tra lịch sử hoặc thực hiện hủy đặt sân khi thay đổi lịch trình.</p>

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

        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Mã Đặt</th>
                        <th>Sân</th>
                        <th>Ngày Đặt</th>
                        <th>Khung Giờ</th>
                        <th>Tổng Chi Phí</th>
                        <th>Trạng Thái</th>
                        <th>Thao Tác</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (bookings != null && !bookings.isEmpty()) {
                            for (Booking b : bookings) {
                    %>
                        <tr>
                            <td><strong>#<%= b.getBookingId() %></strong></td>
                            <td><%= b.getCourtName() %></td>
                            <td><%= b.getBookingDate() %></td>
                            <td style="color: var(--primary-color); font-weight: 600;">
                                <%= b.getStartTime() %> - <%= b.getEndTime() %>
                            </td>
                            <td style="font-weight: 700;">
                                <%= String.format("%,.0f VNĐ", b.getTotalAmount()) %>
                            </td>
                            <td>
                                <% if ("BOOKED".equals(b.getStatus())) { %>
                                    <span class="badge badge-booked">🟡 Đã đặt</span>
                                <% } else if ("PLAYING".equals(b.getStatus())) { %>
                                    <span class="badge badge-playing">🔴 Đang hoạt động</span>
                                <% } else if ("CANCELLED".equals(b.getStatus())) { %>
                                    <span class="badge" style="background: rgba(255, 255, 255, 0.05); color: var(--text-secondary); border: 1px solid var(--border-color);">⚪ Đã hủy</span>
                                <% } else { %>
                                    <span class="badge badge-available">🟢 Hoàn thành</span>
                                <% } %>
                            </td>
                            <td>
                                <% if ("BOOKED".equals(b.getStatus())) { %>
                                    <form action="<%= request.getContextPath() %>/my-bookings" method="post" onsubmit="return confirm('Bạn có chắc chắn muốn hủy đơn đặt sân này không?');" style="display:inline;">
                                        <input type="hidden" name="action" value="cancel">
                                        <input type="hidden" name="bookingId" value="<%= b.getBookingId() %>">
                                        <button type="submit" class="btn btn-danger btn-sm">Hủy Sân</button>
                                    </form>
                                <% } else { %>
                                    <span style="color: var(--text-secondary); font-size: 0.85rem;">Không thể thao tác</span>
                                <% } %>
                            </td>
                        </tr>
                    <%
                            }
                        } else {
                    %>
                        <tr>
                            <td colspan="7" style="text-align: center; color: var(--text-secondary); padding: 4rem 1.5rem;">
                                Bạn chưa có đơn đặt sân nào trong hệ thống. <a href="<%= request.getContextPath() %>/booking" style="color: var(--primary-color); font-weight:600; text-decoration: underline;">Đặt sân ngay!</a>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
