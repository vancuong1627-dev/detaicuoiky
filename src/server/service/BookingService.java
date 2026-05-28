package server.service;

import common.model.*;
import common.protocol.*;
import server.db.*;
import server.xml.ShiftXmlManager;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    private final UserDAO userDAO = new UserDAO();
    private final CourtDAO courtDAO = new CourtDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final ShiftXmlManager shiftManager;

    public BookingService(String shiftXmlPath) {
        this.shiftManager = new ShiftXmlManager(shiftXmlPath);
    }

    public Response handleRequest(Request request, User currentUser) {
        try {
            switch (request.getAction()) {
                case LOGIN: return handleLogin(request);
                case REGISTER: return handleRegister(request);
                case GET_COURTS: return handleGetCourts();
                case BOOK_COURT: return handleBookCourt(request, currentUser);
                case GET_BOOKINGS_BY_DATE: return handleGetBookingsByDate(request);
                case START_PLAYING: return handleStartPlaying(request);
                case COMPLETE_BOOKING: return handleCompleteBooking(request);
                case CANCEL_BOOKING: return handleCancelBooking(request);
                case GET_MEMBERS: return handleGetMembers();
                case ADD_MEMBER: return handleAddMember(request);
                case UPDATE_MEMBER: return handleUpdateMember(request);
                case DELETE_MEMBER: return handleDeleteMember(request);
                case SEARCH_MEMBER: return handleSearchMember(request);
                case CREATE_INVOICE: return handleCreateInvoice(request, currentUser);
                case GET_INVOICES: return handleGetInvoices(request);
                case GET_REVENUE: return handleGetRevenue(request);
                case GET_USERS: return handleGetUsers();
                case ADD_USER: return handleAddUser(request);
                case UPDATE_USER: return handleUpdateUser(request);
                case GET_SHIFTS: return handleGetShifts(request);
                case ADD_SHIFT: return handleAddShift(request);
                case DELETE_SHIFT: return handleDeleteShift(request);
                case GET_MY_BOOKINGS: return handleGetMyBookings(request, currentUser);
                case CUSTOMER_BOOK_COURT: return handleCustomerBookCourt(request, currentUser);
                case CUSTOMER_CANCEL_BOOKING: return handleCustomerCancelBooking(request, currentUser);
                default: return Response.error("Action khong hop le!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.error("Loi server: " + e.getMessage());
        }
    }

    private Response handleLogin(Request req) throws Exception {
        String username = req.getString("username");
        String password = req.getString("password");
        User user = userDAO.authenticate(username, password);
        if (user != null) {
            return Response.ok("Dang nhap thanh cong!", user);
        }
        return Response.error("Sai ten dang nhap hoac mat khau!");
    }

    private Response handleRegister(Request req) throws Exception {
        String username = req.getString("username");
        String password = req.getString("password");
        String fullName = req.getString("fullName");
        String phone = req.getString("phone");
        String role = "CUSTOMER"; // Mặc định khách hàng
        if (userDAO.createUser(username, password, fullName, role, phone)) {
            return Response.ok("Đăng ký tài khoản thành công!");
        }
        return Response.error("Đăng ký thất bại! Tên đăng nhập có thể đã tồn tại.");
    }

    private Response handleGetCourts() throws Exception {
        List<Court> courts = courtDAO.getAllCourts();
        return Response.ok("OK", (Serializable) new ArrayList<>(courts));
    }

    // ============ SYNCHRONIZED BOOKING METHODS ============

    public synchronized Response handleBookCourt(Request req, User currentUser) throws Exception {
        int courtId = req.getInt("courtId");
        String date = req.getString("bookingDate");
        String startTime = req.getString("startTime");
        String endTime = req.getString("endTime");
        String customerName = req.getString("customerName");
        String customerPhone = req.getString("customerPhone");
        int memberId = 0;
        try { memberId = req.getInt("memberId"); } catch (Exception ignored) {}

        // Check conflict
        if (bookingDAO.hasConflict(courtId, date, startTime, endTime)) {
            return Response.error("San da duoc dat trong khung gio nay! Vui long chon khung gio khac.");
        }

        // Calculate amount
        Court court = courtDAO.getCourtById(courtId);
        if (court == null) return Response.error("San khong ton tai!");

        LocalTime start = LocalTime.parse(startTime);
        LocalTime end = LocalTime.parse(endTime);
        long minutes = ChronoUnit.MINUTES.between(start, end);
        double hours = minutes / 60.0;
        double amount = hours * court.getPricePerHour();

        Booking booking = new Booking();
        booking.setCourtId(courtId);
        booking.setMemberId(memberId);
        booking.setCustomerName(customerName);
        booking.setCustomerPhone(customerPhone);
        booking.setBookingDate(date);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setTotalAmount(amount);
        booking.setBookedBy(currentUser.getUserId());
        booking.setStatus("BOOKED");

        if (bookingDAO.createBooking(booking)) {
            // Update court status if booking is for today
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (date.equals(today)) {
                courtDAO.updateCourtStatus(courtId, "BOOKED");
            }
            return Response.ok("Dat san thanh cong! Ma dat: " + booking.getBookingId(), booking);
        }
        return Response.error("Dat san that bai!");
    }

    public synchronized Response handleStartPlaying(Request req) throws Exception {
        int bookingId = req.getInt("bookingId");
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) return Response.error("Khong tim thay booking!");
        if (!"BOOKED".equals(booking.getStatus())) return Response.error("Trang thai khong hop le!");

        bookingDAO.updateBookingStatus(bookingId, "PLAYING");
        courtDAO.updateCourtStatus(booking.getCourtId(), "PLAYING");
        return Response.ok("Da bat dau choi!");
    }

    public synchronized Response handleCompleteBooking(Request req) throws Exception {
        int bookingId = req.getInt("bookingId");
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) return Response.error("Khong tim thay booking!");

        bookingDAO.updateBookingStatus(bookingId, "COMPLETED");
        courtDAO.updateCourtStatus(booking.getCourtId(), "AVAILABLE");
        return Response.ok("Da hoan thanh!");
    }

    public synchronized Response handleCancelBooking(Request req) throws Exception {
        int bookingId = req.getInt("bookingId");
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) return Response.error("Khong tim thay booking!");

        bookingDAO.updateBookingStatus(bookingId, "CANCELLED");
        courtDAO.updateCourtStatus(booking.getCourtId(), "AVAILABLE");
        return Response.ok("Da huy dat san!");
    }

    // ============ MEMBER METHODS ============

    private Response handleGetMembers() throws Exception {
        List<Member> members = memberDAO.getAllMembers();
        return Response.ok("OK", (Serializable) new ArrayList<>(members));
    }

    private Response handleAddMember(Request req) throws Exception {
        Member m = (Member) req.get("member");
        if (memberDAO.addMember(m)) return Response.ok("Them hoi vien thanh cong!");
        return Response.error("Them hoi vien that bai!");
    }

    private Response handleUpdateMember(Request req) throws Exception {
        Member m = (Member) req.get("member");
        if (memberDAO.updateMember(m)) return Response.ok("Cap nhat hoi vien thanh cong!");
        return Response.error("Cap nhat that bai!");
    }

    private Response handleDeleteMember(Request req) throws Exception {
        int memberId = req.getInt("memberId");
        if (memberDAO.deleteMember(memberId)) return Response.ok("Xoa hoi vien thanh cong!");
        return Response.error("Xoa that bai!");
    }

    private Response handleSearchMember(Request req) throws Exception {
        String phone = req.getString("phone");
        List<Member> members = memberDAO.searchByPhone(phone);
        return Response.ok("OK", (Serializable) new ArrayList<>(members));
    }

    // ============ INVOICE METHODS ============

    private Response handleCreateInvoice(Request req, User currentUser) throws Exception {
        int bookingId = req.getInt("bookingId");
        String paymentMethod = req.getString("paymentMethod");
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) return Response.error("Khong tim thay booking!");

        Invoice inv = new Invoice();
        inv.setBookingId(bookingId);
        inv.setAmount(booking.getTotalAmount());
        inv.setPaymentMethod(paymentMethod != null ? paymentMethod : "CASH");
        inv.setCreatedBy(currentUser.getUserId());

        if (invoiceDAO.createInvoice(inv)) {
            // Update member total spent
            if (booking.getMemberId() > 0) {
                memberDAO.updateTotalSpent(booking.getMemberId(), booking.getTotalAmount());
            }
            inv.setCourtName(booking.getCourtName());
            inv.setCustomerName(booking.getCustomerName());
            inv.setBookingDate(booking.getBookingDate());
            inv.setStartTime(booking.getStartTime());
            inv.setEndTime(booking.getEndTime());
            return Response.ok("Thanh toan thanh cong!", inv);
        }
        return Response.error("Thanh toan that bai!");
    }

    private Response handleGetInvoices(Request req) throws Exception {
        String fromDate = req.getString("fromDate");
        String toDate = req.getString("toDate");
        List<Invoice> invoices;
        if (fromDate != null && toDate != null) {
            invoices = invoiceDAO.getInvoicesByDateRange(fromDate, toDate);
        } else {
            invoices = invoiceDAO.getAllInvoices();
        }
        return Response.ok("OK", (Serializable) new ArrayList<>(invoices));
    }

    private Response handleGetRevenue(Request req) throws Exception {
        String fromDate = req.getString("fromDate");
        String toDate = req.getString("toDate");
        double revenue = invoiceDAO.getRevenueByDateRange(fromDate, toDate);
        List<Invoice> invoices = invoiceDAO.getInvoicesByDateRange(fromDate, toDate);
        List<Object> result = new ArrayList<>();
        result.add(revenue);
        result.add(new ArrayList<>(invoices));
        return Response.ok("OK", (Serializable) result);
    }

    private Response handleGetBookingsByDate(Request req) throws Exception {
        String date = req.getString("date");
        List<Booking> bookings = bookingDAO.getBookingsByDate(date);
        return Response.ok("OK", (Serializable) new ArrayList<>(bookings));
    }

    // ============ USER METHODS ============

    private Response handleGetUsers() throws Exception {
        List<User> users = userDAO.getAllUsers();
        return Response.ok("OK", (Serializable) new ArrayList<>(users));
    }

    private Response handleAddUser(Request req) throws Exception {
        String username = req.getString("username");
        String password = req.getString("password");
        String fullName = req.getString("fullName");
        String role = req.getString("role");
        String phone = req.getString("phone");
        if (userDAO.createUser(username, password, fullName, role, phone)) {
            return Response.ok("Them nhan vien thanh cong!");
        }
        return Response.error("Them nhan vien that bai! Username co the da ton tai.");
    }

    private Response handleUpdateUser(Request req) throws Exception {
        User u = (User) req.get("user");
        if (userDAO.updateUser(u)) return Response.ok("Cap nhat thanh cong!");
        return Response.error("Cap nhat that bai!");
    }

    // ============ SHIFT METHODS (XML) ============

    private Response handleGetShifts(Request req) throws Exception {
        String date = req.getString("date");
        List<Shift> shifts;
        if (date != null && !date.isEmpty()) {
            shifts = shiftManager.getShiftsByDate(date);
        } else {
            shifts = shiftManager.loadShifts();
        }
        return Response.ok("OK", (Serializable) new ArrayList<>(shifts));
    }

    private Response handleAddShift(Request req) throws Exception {
        Shift shift = (Shift) req.get("shift");
        if (shiftManager.addShift(shift)) return Response.ok("Them ca lam viec thanh cong!");
        return Response.error("Them ca that bai!");
    }

    private Response handleDeleteShift(Request req) throws Exception {
        int userId = req.getInt("userId");
        String date = req.getString("date");
        String shiftType = req.getString("shiftType");
        if (shiftManager.deleteShift(userId, date, shiftType)) return Response.ok("Xoa ca thanh cong!");
        return Response.error("Xoa ca that bai!");
    }

    // ============ CUSTOMER METHODS ============

    private Response handleGetMyBookings(Request req, User currentUser) throws Exception {
        if (currentUser == null) return Response.error("Chua dang nhap!");
        List<Booking> bookings = bookingDAO.getBookingsByUser(currentUser.getUserId());
        return Response.ok("OK", (Serializable) new ArrayList<>(bookings));
    }

    public synchronized Response handleCustomerBookCourt(Request req, User currentUser) throws Exception {
        if (currentUser == null) return Response.error("Chua dang nhap!");

        int courtId = req.getInt("courtId");
        String date = req.getString("bookingDate");
        String startTime = req.getString("startTime");
        String endTime = req.getString("endTime");

        // Validate time
        LocalTime start = LocalTime.parse(startTime);
        LocalTime end = LocalTime.parse(endTime);
        if (!end.isAfter(start)) {
            return Response.error("Gio ket thuc phai sau gio bat dau!");
        }

        // Validate date not in the past
        LocalDate bookingDate = LocalDate.parse(date);
        if (bookingDate.isBefore(LocalDate.now())) {
            return Response.error("Khong the dat san cho ngay da qua!");
        }

        // Check conflict
        if (bookingDAO.hasConflict(courtId, date, startTime, endTime)) {
            return Response.error("San da duoc dat trong khung gio nay! Vui long chon khung gio khac.");
        }

        // Calculate amount
        Court court = courtDAO.getCourtById(courtId);
        if (court == null) return Response.error("San khong ton tai!");

        long minutes = ChronoUnit.MINUTES.between(start, end);
        double hours = minutes / 60.0;
        double amount = hours * court.getPricePerHour();

        Booking booking = new Booking();
        booking.setCourtId(courtId);
        booking.setCustomerName(currentUser.getFullName());
        booking.setCustomerPhone(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        booking.setBookingDate(date);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setTotalAmount(amount);
        booking.setBookedBy(currentUser.getUserId());
        booking.setStatus("BOOKED");

        if (bookingDAO.createBooking(booking)) {
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (date.equals(today)) {
                courtDAO.updateCourtStatus(courtId, "BOOKED");
            }
            return Response.ok("Dat san thanh cong! Ma dat: " + booking.getBookingId(), booking);
        }
        return Response.error("Dat san that bai!");
    }

    public synchronized Response handleCustomerCancelBooking(Request req, User currentUser) throws Exception {
        if (currentUser == null) return Response.error("Chua dang nhap!");

        int bookingId = req.getInt("bookingId");
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) return Response.error("Khong tim thay booking!");

        // Only allow cancelling own bookings
        if (booking.getBookedBy() != currentUser.getUserId()) {
            return Response.error("Ban chi co the huy booking cua minh!");
        }

        // Only allow cancelling BOOKED status
        if (!"BOOKED".equals(booking.getStatus())) {
            return Response.error("Chi co the huy booking co trang thai 'Da dat'!");
        }

        bookingDAO.updateBookingStatus(bookingId, "CANCELLED");
        courtDAO.updateCourtStatus(booking.getCourtId(), "AVAILABLE");
        return Response.ok("Da huy dat san thanh cong!");
    }
}
