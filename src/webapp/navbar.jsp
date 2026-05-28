<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ page import="common.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    String currentURI = request.getRequestURI();
%>
<nav class="navbar">
    <div class="nav-container">
        <a href="<%= request.getContextPath() %>/courts" class="nav-brand">
            ⚡ SportCourt
        </a>
        <ul class="nav-menu">
            <li>
                <a href="<%= request.getContextPath() %>/courts" class="nav-link <%= currentURI.contains("index.jsp") || currentURI.endsWith("/courts") ? "active" : "" %>">
                    Danh Sách Sân
                </a>
            </li>
            <li>
                <a href="<%= request.getContextPath() %>/booking" class="nav-link <%= currentURI.contains("booking.jsp") || currentURI.endsWith("/booking") ? "active" : "" %>">
                    Đặt Sân
                </a>
            </li>
            <% if (currentUser != null) { %>
            <li>
                <a href="<%= request.getContextPath() %>/my-bookings" class="nav-link <%= currentURI.contains("my-bookings.jsp") || currentURI.endsWith("/my-bookings") ? "active" : "" %>">
                    Đơn Đặt Của Tôi
                </a>
            </li>
            <% } %>
        </ul>
        <div class="nav-user">
            <% if (currentUser != null) { %>
                <span class="user-badge">👤 <%= currentUser.getFullName() %></span>
                <a href="<%= request.getContextPath() %>/logout" class="btn btn-outline btn-sm">Đăng Xuất</a>
            <% } else { %>
                <a href="<%= request.getContextPath() %>/login" class="btn btn-outline btn-sm">Đăng Nhập</a>
                <a href="<%= request.getContextPath() %>/register" class="btn btn-primary btn-sm">Đăng Ký</a>
            <% } %>
        </div>
    </div>
</nav>
