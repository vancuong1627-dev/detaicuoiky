<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng Ký Tài Khoản - Hệ Thống Đặt Sân Thể Thao</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <jsp:include page="navbar.jsp" />

    <div class="container">
        <div class="form-container">
            <h2 class="form-title">Đăng Ký Tài Khoản</h2>
            <p class="form-desc">Tạo tài khoản khách hàng để trải nghiệm đặt sân nhanh chóng</p>

            <%
                String error = (String) request.getAttribute("errorMessage");
                if (error != null) {
            %>
                <div class="alert alert-danger">
                    ⚠️ <%= error %>
                </div>
            <% } %>

            <form action="<%= request.getContextPath() %>/register" method="post">
                <div class="form-group">
                    <label for="fullName" class="form-label">Họ và tên</label>
                    <input type="text" id="fullName" name="fullName" class="form-control" placeholder="Nguyễn Văn A" required autocomplete="name">
                </div>

                <div class="form-group">
                    <label for="phone" class="form-label">Số điện thoại</label>
                    <input type="tel" id="phone" name="phone" class="form-control" placeholder="0987654321" required autocomplete="tel">
                </div>

                <div class="form-group">
                    <label for="username" class="form-label">Tên đăng nhập</label>
                    <input type="text" id="username" name="username" class="form-control" placeholder="Tên đăng nhập mong muốn" required autocomplete="username">
                </div>
                
                <div class="form-group">
                    <label for="password" class="form-label">Mật khẩu</label>
                    <input type="password" id="password" name="password" class="form-control" placeholder="Nhập mật khẩu" required autocomplete="new-password">
                </div>

                <button type="submit" class="btn btn-secondary" style="width: 100%; margin-top: 1rem;">Đăng Ký</button>
            </form>

            <div class="form-footer">
                Đã có tài khoản? <a href="<%= request.getContextPath() %>/login">Đăng nhập</a>
            </div>
        </div>
    </div>
</body>
</html>
