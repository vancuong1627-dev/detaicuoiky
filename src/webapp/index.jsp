<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.model.Court" %>
<%
    // Chỉ chuyển hướng nếu đây là truy cập trực tiếp từ trình duyệt (không phải do Servlet forward sang)
    if (request.getAttribute("javax.servlet.forward.servlet_path") == null && request.getAttribute("courts") == null) {
        response.sendRedirect(request.getContextPath() + "/courts");
        return;
    }
%>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Trang Chủ - Hệ Thống Đặt Sân Thể Thao</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <jsp:include page="navbar.jsp" />

    <div class="container">
        <h1 class="page-title">Hệ Thống Đặt Sân Thể Thao</h1>
        <p class="page-subtitle">Chọn sân thể thao yêu thích và bắt đầu đặt lịch ngay hôm nay!</p>

        <%
            List<Court> courts = (List<Court>) request.getAttribute("courts");
            if (courts == null || courts.isEmpty()) {
        %>
            <div class="alert alert-danger" style="margin-top: 2rem;">
                ⚠️ Hiện tại không có sân nào trong hệ thống hoặc server chưa sẵn sàng.
            </div>
        <% } else { %>
            <div class="grid">
                <% for (Court court : courts) { %>
                    <div class="card">
                        <div class="card-title"><%= court.getCourtName() %></div>
                        
                        <div class="card-subtitle">
                            <% if (court.isBadminton()) { %>
                                <span class="badge badge-sport">🏸 Cầu lông</span>
                            <% } else if (court.isFootball()) { %>
                                <span class="badge badge-sport">⚽ Bóng đá</span>
                            <% } else { %>
                                <span class="badge badge-sport">🏅 <%= court.getCourtType() %></span>
                            <% } %>
                            
                            <% if ("AVAILABLE".equals(court.getStatus())) { %>
                                <span class="badge badge-available">🟢 Sẵn sàng</span>
                            <% } else if ("BOOKED".equals(court.getStatus())) { %>
                                <span class="badge badge-booked">🟡 Đã đặt lịch</span>
                            <% } else { %>
                                <span class="badge badge-playing">🔴 Đang hoạt động</span>
                            <% } %>
                        </div>

                        <div class="card-info">
                            <p style="color: var(--text-secondary); margin-bottom: 0.5rem; min-height: 48px;">
                                <%= court.getDescription() != null && !court.getDescription().trim().isEmpty() ? court.getDescription() : "Sân thể thao chất lượng cao đầy đủ ánh sáng và trang thiết bị hiện đại." %>
                            </p>
                            <div class="card-price">
                                <%= String.format("%,.0f", court.getPricePerHour()) %> <span>VNĐ/giờ</span>
                            </div>
                        </div>

                        <a href="<%= request.getContextPath() %>/booking?courtId=<%= court.getCourtId() %>" class="btn btn-primary" style="width: 100%;">
                            Đặt Sân Ngay
                        </a>
                    </div>
                <% } %>
            </div>
        <% } %>
    </div>
</body>
</html>
