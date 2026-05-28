package server.db;

import common.model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public boolean createBooking(Booking b) throws SQLException {
        String sql = "INSERT INTO bookings (court_id, member_id, customer_name, customer_phone, booking_date, start_time, end_time, status, total_amount, booked_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getCourtId());
            if (b.getMemberId() > 0) ps.setInt(2, b.getMemberId()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, b.getCustomerName());
            ps.setString(4, b.getCustomerPhone());
            ps.setString(5, b.getBookingDate());
            ps.setString(6, b.getStartTime());
            ps.setString(7, b.getEndTime());
            ps.setString(8, b.getStatus() != null ? b.getStatus() : "BOOKED");
            ps.setDouble(9, b.getTotalAmount());
            ps.setInt(10, b.getBookedBy());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) b.setBookingId(keys.getInt(1));
            }
            return rows > 0;
        }
    }

    public List<Booking> getBookingsByDate(String date) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, c.court_name, u.full_name AS booked_by_name FROM bookings b " +
                "JOIN courts c ON b.court_id = c.court_id " +
                "LEFT JOIN users u ON b.booked_by = u.user_id " +
                "WHERE b.booking_date = ? AND b.status != 'CANCELLED' ORDER BY b.start_time";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
        }
        return bookings;
    }

    public Booking getBookingById(int bookingId) throws SQLException {
        String sql = "SELECT b.*, c.court_name, u.full_name AS booked_by_name FROM bookings b " +
                "JOIN courts c ON b.court_id = c.court_id " +
                "LEFT JOIN users u ON b.booked_by = u.user_id " +
                "WHERE b.booking_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBooking(rs);
        }
        return null;
    }

    public boolean updateBookingStatus(int bookingId, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasConflict(int courtId, String date, String startTime, String endTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE court_id = ? AND booking_date = ? " +
                "AND status IN ('BOOKED', 'PLAYING') " +
                "AND ((start_time < ? AND end_time > ?) OR (start_time < ? AND end_time > ?) OR (start_time >= ? AND end_time <= ?))";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, courtId);
            ps.setString(2, date);
            ps.setString(3, endTime);
            ps.setString(4, startTime);
            ps.setString(5, endTime);
            ps.setString(6, startTime);
            ps.setString(7, startTime);
            ps.setString(8, endTime);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        }
        return false;
    }

    public List<Booking> getCompletedUnpaid() throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, c.court_name, u.full_name AS booked_by_name FROM bookings b " +
                "JOIN courts c ON b.court_id = c.court_id " +
                "LEFT JOIN users u ON b.booked_by = u.user_id " +
                "WHERE b.status = 'COMPLETED' AND b.booking_id NOT IN (SELECT booking_id FROM invoices) " +
                "ORDER BY b.booking_date DESC, b.start_time";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
        }
        return bookings;
    }

    public List<Booking> getBookingsByUser(int userId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, c.court_name, u.full_name AS booked_by_name FROM bookings b " +
                "JOIN courts c ON b.court_id = c.court_id " +
                "LEFT JOIN users u ON b.booked_by = u.user_id " +
                "WHERE b.booked_by = ? ORDER BY b.booking_date DESC, b.start_time DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
        }
        return bookings;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setCourtId(rs.getInt("court_id"));
        b.setMemberId(rs.getInt("member_id"));
        b.setCustomerName(rs.getString("customer_name"));
        b.setCustomerPhone(rs.getString("customer_phone"));
        b.setBookingDate(rs.getString("booking_date"));
        b.setStartTime(rs.getString("start_time"));
        b.setEndTime(rs.getString("end_time"));
        b.setStatus(rs.getString("status"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setBookedBy(rs.getInt("booked_by"));
        b.setCreatedAt(rs.getString("created_at"));
        b.setCourtName(rs.getString("court_name"));
        try { b.setBookedByName(rs.getString("booked_by_name")); } catch (SQLException ignored) {}
        return b;
    }
}
