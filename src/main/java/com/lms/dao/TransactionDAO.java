package com.lms.dao;

import com.lms.model.Transaction;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private final Connection conn;

    public TransactionDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public void insert(Transaction txn) throws SQLException {
        String sql = "INSERT INTO transactions (member_id, book_id, action, date_time, due_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, txn.getMemberId());
            ps.setInt(2, txn.getBookId());
            ps.setString(3, txn.getAction());
            ps.setString(4, txn.getDateTime().toString());
            ps.setString(5, txn.getDueDate() != null ? txn.getDueDate().toString() : null);
            ps.setString(6, txn.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) txn.setId(keys.getInt(1));
            }
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE transactions SET status=? WHERE id=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public List<Transaction> findRecentActivity(int limit) throws SQLException {
        String sql = """
            SELECT t.*, m.name as member_name, b.title as book_title
            FROM transactions t
            JOIN members m ON t.member_id = m.id
            JOIN books b ON t.book_id = b.id
            ORDER BY t.date_time DESC
            LIMIT ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return queryWithJoin(ps);
        }
    }

    public List<Transaction> findActiveBorrowings() throws SQLException {
        String sql = """
            SELECT t.*, m.name as member_name, b.title as book_title
            FROM transactions t
            JOIN members m ON t.member_id = m.id
            JOIN books b ON t.book_id = b.id
            WHERE t.action = 'Borrow' AND t.status IN ('Active', 'Overdue')
            ORDER BY t.due_date ASC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            return queryWithJoin(ps);
        }
    }

    public List<Transaction> findReturnHistory() throws SQLException {
        String sql = """
            SELECT t.*, m.name as member_name, b.title as book_title
            FROM transactions t
            JOIN members m ON t.member_id = m.id
            JOIN books b ON t.book_id = b.id
            WHERE t.action = 'Return'
            ORDER BY t.date_time DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            return queryWithJoin(ps);
        }
    }

    public List<Transaction> findOverdue() throws SQLException {
        String today = LocalDate.now().toString();
        String sql = """
            SELECT t.*, m.name as member_name, b.title as book_title
            FROM transactions t
            JOIN members m ON t.member_id = m.id
            JOIN books b ON t.book_id = b.id
            WHERE t.action = 'Borrow' AND t.status = 'Active' AND t.due_date < ?
            ORDER BY t.due_date ASC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, today);
            return queryWithJoin(ps);
        }
    }

    public Transaction findActiveBorrowByBook(int bookId) throws SQLException {
        String sql = """
            SELECT t.*, m.name as member_name, b.title as book_title
            FROM transactions t
            JOIN members m ON t.member_id = m.id
            JOIN books b ON t.book_id = b.id
            WHERE t.book_id = ? AND t.action = 'Borrow' AND t.status IN ('Active', 'Overdue')
            LIMIT 1
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            List<Transaction> results = queryWithJoin(ps);
            return results.isEmpty() ? null : results.get(0);
        }
    }

    public int countCheckedOut() throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) FROM transactions WHERE action='Borrow' AND status IN ('Active','Overdue')")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countOverdue() throws SQLException {
        String today = LocalDate.now().toString();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM transactions WHERE action='Borrow' AND status='Active' AND due_date < ?")) {
            ps.setString(1, today);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Transaction> queryWithJoin(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Transaction> list = new ArrayList<>();
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id"));
                t.setMemberId(rs.getInt("member_id"));
                t.setBookId(rs.getInt("book_id"));
                t.setAction(rs.getString("action"));
                t.setDateTime(LocalDateTime.parse(rs.getString("date_time")));
                String dueStr = rs.getString("due_date");
                if (dueStr != null && !dueStr.isEmpty()) {
                    t.setDueDate(LocalDate.parse(dueStr));
                }
                t.setStatus(rs.getString("status"));
                t.setMemberName(rs.getString("member_name"));
                t.setBookTitle(rs.getString("book_title"));
                list.add(t);
            }
            return list;
        }
    }
}
