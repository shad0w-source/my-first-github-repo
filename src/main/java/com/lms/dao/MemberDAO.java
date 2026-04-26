package com.lms.dao;

import com.lms.model.Member;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    private final Connection conn;

    public MemberDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public void insert(Member member) throws SQLException {
        String sql = "INSERT INTO members (member_id, name, role, email, joined_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getName());
            ps.setString(3, member.getRole());
            ps.setString(4, member.getEmail());
            ps.setString(5, member.getJoinedDate() != null ? member.getJoinedDate().toString() : null);
            ps.setString(6, member.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) member.setId(keys.getInt(1));
            }
        }
    }

    public void update(Member member) throws SQLException {
        String sql = "UPDATE members SET member_id=?, name=?, role=?, email=?, joined_date=?, status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getName());
            ps.setString(3, member.getRole());
            ps.setString(4, member.getEmail());
            ps.setString(5, member.getJoinedDate() != null ? member.getJoinedDate().toString() : null);
            ps.setString(6, member.getStatus());
            ps.setInt(7, member.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM members WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Member> findAll() throws SQLException {
        return query("SELECT * FROM members ORDER BY id");
    }

    public Member findById(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM members WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Member findByMemberId(String memberId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM members WHERE member_id=?")) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int countAll() throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM members")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM members WHERE status=?")) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countNewThisMonth() throws SQLException {
        String firstOfMonth = LocalDate.now().withDayOfMonth(1).toString();
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM members WHERE joined_date >= ?")) {
            ps.setString(1, firstOfMonth);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String generateNextMemberId() throws SQLException {
        int year = LocalDate.now().getYear();
        String prefix = "MMC-" + year + "-";
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT member_id FROM members WHERE member_id LIKE ? ORDER BY member_id DESC LIMIT 1")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastId = rs.getString("member_id");
                    int num = Integer.parseInt(lastId.substring(prefix.length()));
                    return prefix + String.format("%03d", num + 1);
                }
            }
        }
        return prefix + "001";
    }

    private List<Member> query(String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Member> members = new ArrayList<>();
            while (rs.next()) members.add(mapRow(rs));
            return members;
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setId(rs.getInt("id"));
        member.setMemberId(rs.getString("member_id"));
        member.setName(rs.getString("name"));
        member.setRole(rs.getString("role"));
        member.setEmail(rs.getString("email"));
        String dateStr = rs.getString("joined_date");
        if (dateStr != null && !dateStr.isEmpty()) {
            member.setJoinedDate(LocalDate.parse(dateStr));
        }
        member.setStatus(rs.getString("status"));
        return member;
    }
}
