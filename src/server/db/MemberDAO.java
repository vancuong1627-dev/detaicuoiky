package server.db;

import common.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public List<Member> getAllMembers() throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY member_id";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                members.add(mapMember(rs));
            }
        }
        return members;
    }

    public Member getMemberById(int memberId) throws SQLException {
        String sql = "SELECT * FROM members WHERE member_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapMember(rs);
        }
        return null;
    }

    public List<Member> searchByPhone(String phone) throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members WHERE phone LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, "%" + phone + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                members.add(mapMember(rs));
            }
        }
        return members;
    }

    public boolean addMember(Member m) throws SQLException {
        String sql = "INSERT INTO members (full_name, phone, email, member_type) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getPhone());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getMemberType());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMember(Member m) throws SQLException {
        String sql = "UPDATE members SET full_name = ?, phone = ?, email = ?, member_type = ? WHERE member_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getPhone());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getMemberType());
            ps.setInt(5, m.getMemberId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteMember(int memberId) throws SQLException {
        String sql = "DELETE FROM members WHERE member_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    public void updateTotalSpent(int memberId, double amount) throws SQLException {
        String sql = "UPDATE members SET total_spent = total_spent + ? WHERE member_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, memberId);
            ps.executeUpdate();
        }
    }

    private Member mapMember(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setMemberId(rs.getInt("member_id"));
        m.setFullName(rs.getString("full_name"));
        m.setPhone(rs.getString("phone"));
        m.setEmail(rs.getString("email"));
        m.setMemberType(rs.getString("member_type"));
        m.setTotalSpent(rs.getDouble("total_spent"));
        m.setCreatedAt(rs.getString("created_at"));
        return m;
    }
}
