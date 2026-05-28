package server.servlet;

import server.db.UserDAO;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (fullName == null || fullName.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty() ||
            username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            
            request.setAttribute("errorMessage", "Vui lòng điền đầy đủ tất cả thông tin!");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        try {
            // Check if username already exists by trying to authenticate or getUserById?
            // A simple and robust way: try to insert, and if SQLException occurs (duplicate key), handle it.
            boolean success = userDAO.createUser(
                username.trim(), 
                password, 
                fullName.trim(), 
                "CUSTOMER", 
                phone.trim()
            );

            if (success) {
                request.setAttribute("successMessage", "Đăng ký tài khoản thành công! Hãy đăng nhập tại đây.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
            } else {
                request.setAttribute("errorMessage", "Không thể tạo tài khoản. Vui lòng thử lại!");
                request.getRequestDispatcher("/register.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            String msg = e.getMessage();
            if (msg.contains("Duplicate entry") || msg.contains("users.username") || msg.contains("UNIQUE")) {
                request.setAttribute("errorMessage", "Tên đăng nhập '" + username + "' đã tồn tại! Vui lòng chọn tên khác.");
            } else {
                request.setAttribute("errorMessage", "Lỗi cơ sở dữ liệu: " + msg);
            }
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
    
}
