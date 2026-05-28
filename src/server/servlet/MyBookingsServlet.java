package server.servlet;

import common.model.Booking;
import common.model.User;
import server.db.BookingDAO;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class MyBookingsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            List<Booking> bookings = bookingDAO.getBookingsByUser(user.getUserId());
            request.setAttribute("bookings", bookings);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Không thể tải danh sách đơn đặt: " + e.getMessage());
        }

        request.getRequestDispatcher("/my-bookings.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String bookingIdStr = request.getParameter("bookingId");

        if ("cancel".equals(action) && bookingIdStr != null && !bookingIdStr.trim().isEmpty()) {
            try {
                int bookingId = Integer.parseInt(bookingIdStr);
                Booking booking = bookingDAO.getBookingById(bookingId);

                if (booking == null) {
                    request.setAttribute("errorMessage", "Đơn đặt sân không tồn tại!");
                } else if (booking.getBookedBy() != user.getUserId()) {
                    request.setAttribute("errorMessage", "Bạn không có quyền thực hiện thao tác này!");
                } else if (!"BOOKED".equals(booking.getStatus())) {
                    request.setAttribute("errorMessage", "Chỉ có thể hủy sân ở trạng thái 'Đã đặt'!");
                } else {
                    boolean success = bookingDAO.updateBookingStatus(bookingId, "CANCELLED");
                    if (success) {
                        request.setAttribute("successMessage", "Đã hủy đơn đặt sân #" + bookingId + " thành công!");
                    } else {
                        request.setAttribute("errorMessage", "Hủy đặt sân thất bại. Vui lòng thử lại!");
                    }
                }
            } catch (NumberFormatException e) {
                request.setAttribute("errorMessage", "Mã đơn đặt không hợp lệ!");
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("errorMessage", "Lỗi cơ sở dữ liệu: " + e.getMessage());
            }
        }

        // Reload data and show list
        try {
            List<Booking> bookings = bookingDAO.getBookingsByUser(user.getUserId());
            request.setAttribute("bookings", bookings);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Không thể tải danh sách đơn đặt: " + e.getMessage());
        }

        request.getRequestDispatcher("/my-bookings.jsp").forward(request, response);
    }
}
