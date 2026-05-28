<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng Nhập - Hệ Thống Đặt Sân Thể Thao</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <jsp:include page="navbar.jsp" />

    <div class="container">
        <div class="form-container">
            <h2 class="form-title">Chào Mừng Trở Lại</h2>
            <p class="form-desc">Đăng nhập tài khoản khách hàng để đặt sân và theo dõi đơn đặt của bạn</p>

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

            <form action="<%= request.getContextPath() %>/login" method="post">
                <div class="form-group">
                    <label for="username" class="form-label">Tên đăng nhập</label>
                    <input type="text" id="username" name="username" class="form-control" placeholder="Nhập tên đăng nhập" required autocomplete="username">
                </div>
                
                <div class="form-group">
                    <label for="password" class="form-label">Mật khẩu</label>
                    <input type="password" id="password" name="password" class="form-control" placeholder="Nhập mật khẩu" required autocomplete="current-password">
                </div>

                <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 1rem;">Đăng Nhập</button>
            </form>

            <div class="form-footer">
                Chưa có tài khoản? <a href="<%= request.getContextPath() %>/register">Đăng ký ngay</a>
            </div>
        </div>
    </div>
</body>
</html>
