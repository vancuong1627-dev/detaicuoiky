package server.db;

import common.model.Invoice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public boolean createInvoice(Invoice inv) throws SQLException {
        String sql = "INSERT INTO invoices (booking_id, amount, payment_method, created_by) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inv.getBookingId());
            ps.setDouble(2, inv.getAmount());
            ps.setString(3, inv.getPaymentMethod());
            ps.setInt(4, inv.getCreatedBy());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) inv.setInvoiceId(keys.getInt(1));
            }
            return rows > 0;
        }
    }

    public List<Invoice> getAllInvoices() throws SQLException {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT i.*, b.booking_date, b.start_time, b.end_time, b.customer_name, " +
                "c.court_name, u.full_name AS created_by_name " +
                "FROM invoices i " +
                "JOIN bookings b ON i.booking_id = b.booking_id " +
                "JOIN courts c ON b.court_id = c.court_id " +
                "LEFT JOIN users u ON i.created_by = u.user_id " +
                "ORDER BY i.paid_at DESC";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                invoices.add(mapInvoice(rs));
            }
        }
        return invoices;
    }

    public List<Invoice> getInvoicesByDateRange(String fromDate, String toDate) throws SQLException {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT i.*, b.booking_date, b.start_time, b.end_time, b.customer_name, " +
                "c.court_name, u.full_name AS created_by_name " +
                "FROM invoices i " +
                "JOIN bookings b ON i.booking_id = b.booking_id " +
                "JOIN courts c ON b.court_id = c.court_id " +
                "LEFT JOIN users u ON i.created_by = u.user_id " +
                "WHERE DATE(i.paid_at) BETWEEN ? AND ? " +
                "ORDER BY i.paid_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                invoices.add(mapInvoice(rs));
            }
        }
        return invoices;
    }

    public double getRevenueByDateRange(String fromDate, String toDate) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM invoices WHERE DATE(paid_at) BETWEEN ? AND ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        }
        return 0;
    }

    private Invoice mapInvoice(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setInvoiceId(rs.getInt("invoice_id"));
        inv.setBookingId(rs.getInt("booking_id"));
        inv.setAmount(rs.getDouble("amount"));
        inv.setPaymentMethod(rs.getString("payment_method"));
        inv.setPaidAt(rs.getString("paid_at"));
        inv.setCreatedBy(rs.getInt("created_by"));
        try {
            inv.setCourtName(rs.getString("court_name"));
            inv.setCustomerName(rs.getString("customer_name"));
            inv.setBookingDate(rs.getString("booking_date"));
            inv.setStartTime(rs.getString("start_time"));
            inv.setEndTime(rs.getString("end_time"));
            inv.setCreatedByName(rs.getString("created_by_name"));
        } catch (SQLException ignored) {}
        return inv;
    }
}
