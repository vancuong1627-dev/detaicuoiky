package server.servlet;

import common.model.Booking;
import common.model.Court;
import common.model.User;
import server.db.BookingDAO;
import server.db.CourtDAO;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CourtDAO courtDAO = new CourtDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String dateParam = request.getParameter("date");
        String courtIdParam = request.getParameter("courtId");

        // Defaults
        String selectedDate = (dateParam != null && !dateParam.trim().isEmpty()) ? dateParam : LocalDate.now().toString();
        int selectedCourtId = 0;
        if (courtIdParam != null && !courtIdParam.trim().isEmpty()) {
            try {
                selectedCourtId = Integer.parseInt(courtIdParam);
            } catch (NumberFormatException ignored) {}
        }

        try {
            List<Court> courts = courtDAO.getAllCourts();
            List<Booking> bookings = bookingDAO.getBookingsByDate(selectedDate);

            request.setAttribute("courts", courts);
            request.setAttribute("bookings", bookings);
            request.setAttribute("selectedDate", selectedDate);
            request.setAttribute("selectedCourtId", selectedCourtId);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Không thể tải dữ liệu lịch đặt sân: " + e.getMessage());
        }

        request.getRequestDispatcher("/booking.jsp").forward(request, response);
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

        String courtIdStr = request.getParameter("courtId");
        String bookingDate = request.getParameter("bookingDate");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");

        if (courtIdStr == null || bookingDate == null || startTimeStr == null || endTimeStr == null ||
            courtIdStr.trim().isEmpty() || bookingDate.trim().isEmpty() || startTimeStr.trim().isEmpty() || endTimeStr.trim().isEmpty()) {
            
            request.setAttribute("errorMessage", "Vui lòng nhập đầy đủ thông tin đặt sân!");
            reloadForm(request, response, bookingDate, courtIdStr);
            return;
        }

        try {
            int courtId = Integer.parseInt(courtIdStr);
            Court court = courtDAO.getCourtById(courtId);
            if (court == null) {
                request.setAttribute("errorMessage", "Sân thể thao được chọn không tồn tại!");
                reloadForm(request, response, bookingDate, courtIdStr);
                return;
            }

            // Parse and validate times
            LocalTime start = LocalTime.parse(startTimeStr);
            LocalTime end = LocalTime.parse(endTimeStr);
            
            if (!end.isAfter(start)) {
                request.setAttribute("errorMessage", "Giờ kết thúc phải sau giờ bắt đầu!");
                reloadForm(request, response, bookingDate, courtIdStr);
                return;
            }

            // Duration calculation
            double hours = Duration.between(start, end).toMinutes() / 60.0;
            if (hours < 0.5) {
                request.setAttribute("errorMessage", "Thời gian đặt sân tối thiểu là 30 phút!");
                reloadForm(request, response, bookingDate, courtIdStr);
                return;
            }

            // Check if selected date is in the past
            LocalDate bDate = LocalDate.parse(bookingDate);
            if (bDate.isBefore(LocalDate.now())) {
                request.setAttribute("errorMessage", "Không thể đặt sân trong quá khứ!");
                reloadForm(request, response, bookingDate, courtIdStr);
                return;
            }

            // Conflict check
            boolean conflict = bookingDAO.hasConflict(courtId, bookingDate, startTimeStr + ":00", endTimeStr + ":00");
            if (conflict) {
                request.setAttribute("errorMessage", "Khung giờ này của sân đã có người đặt trước! Vui lòng chọn giờ khác.");
                reloadForm(request, response, bookingDate, courtIdStr);
                return;
            }

            // Save booking
            double totalAmount = hours * court.getPricePerHour();
            Booking booking = new Booking();
            booking.setCourtId(courtId);
            booking.setCustomerName(user.getFullName());
            booking.setCustomerPhone(user.getPhone());
            booking.setBookingDate(bookingDate);
            booking.setStartTime(startTimeStr + ":00");
            booking.setEndTime(endTimeStr + ":00");
            booking.setStatus("BOOKED");
            booking.setTotalAmount(totalAmount);
            booking.setBookedBy(user.getUserId());

            boolean success = bookingDAO.createBooking(booking);
            if (success) {
                request.setAttribute("successMessage", "Đặt sân thành công! Mã số đơn đặt của bạn là #" + booking.getBookingId());
            } else {
                request.setAttribute("errorMessage", "Không thể tạo đơn đặt sân. Vui lòng thử lại!");
            }
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Thông tin nhập vào không đúng định dạng!");
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }

        reloadForm(request, response, bookingDate, courtIdStr);
    }

    private void reloadForm(HttpServletRequest request, HttpServletResponse response, String date, String courtId) 
            throws ServletException, IOException {
        String selectedDate = (date != null && !date.trim().isEmpty()) ? date : LocalDate.now().toString();
        int selectedCourtId = 0;
        if (courtId != null && !courtId.trim().isEmpty()) {
            try {
                selectedCourtId = Integer.parseInt(courtId);
            } catch (NumberFormatException ignored) {}
        }

        try {
            List<Court> courts = courtDAO.getAllCourts();
            List<Booking> bookings = bookingDAO.getBookingsByDate(selectedDate);
            request.setAttribute("courts", courts);
            request.setAttribute("bookings", bookings);
            request.setAttribute("selectedDate", selectedDate);
            request.setAttribute("selectedCourtId", selectedCourtId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        request.getRequestDispatcher("/booking.jsp").forward(request, response);
    }
}
