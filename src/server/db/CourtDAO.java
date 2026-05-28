package server.db;

import common.model.Court;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourtDAO {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public List<Court> getAllCourts() throws SQLException {
        List<Court> courts = new ArrayList<>();
        String sql = "SELECT * FROM courts ORDER BY court_id";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                courts.add(mapCourt(rs));
            }
        }
        return courts;
    }

    public Court getCourtById(int courtId) throws SQLException {
        String sql = "SELECT * FROM courts WHERE court_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, courtId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapCourt(rs);
        }
        return null;
    }

    public boolean updateCourtStatus(int courtId, String status) throws SQLException {
        String sql = "UPDATE courts SET status = ? WHERE court_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, courtId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Court> getCourtsByType(String courtType) throws SQLException {
        List<Court> courts = new ArrayList<>();
        String sql = "SELECT * FROM courts WHERE court_type = ? ORDER BY court_id";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, courtType);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                courts.add(mapCourt(rs));
            }
        }
        return courts;
    }

    private Court mapCourt(ResultSet rs) throws SQLException {
        Court c = new Court();
        c.setCourtId(rs.getInt("court_id"));
        c.setCourtName(rs.getString("court_name"));
        c.setCourtType(rs.getString("court_type"));
        c.setPricePerHour(rs.getDouble("price_per_hour"));
        c.setStatus(rs.getString("status"));
        c.setDescription(rs.getString("description"));
        return c;
    }
}
