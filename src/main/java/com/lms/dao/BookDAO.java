package com.lms.dao;

import com.lms.model.Book;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private final Connection conn;

    public BookDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public void insert(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, isbn, category, status, date_added) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setString(5, book.getStatus());
            ps.setString(6, book.getDateAdded() != null ? book.getDateAdded().toString() : null);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) book.setId(keys.getInt(1));
            }
        }
    }

    public void update(Book book) throws SQLException {
        String sql = "UPDATE books SET title=?, author=?, isbn=?, category=?, status=?, date_added=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setString(5, book.getStatus());
            ps.setString(6, book.getDateAdded() != null ? book.getDateAdded().toString() : null);
            ps.setInt(7, book.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Book> findAll() throws SQLException {
        return query("SELECT * FROM books ORDER BY id");
    }

    public Book findById(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM books WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Book findByIsbn(String isbn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM books WHERE isbn=?")) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Book> search(String genre, String status, String searchText) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM books WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (genre != null && !genre.equals("All Genres")) {
            sql.append(" AND category = ?");
            params.add(genre);
        }
        if (status != null && !status.equals("All Statuses")) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (searchText != null && !searchText.isEmpty()) {
            sql.append(" AND (title LIKE ? OR author LIKE ? OR isbn LIKE ?)");
            String like = "%" + searchText + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY id");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            return query(ps);
        }
    }

    public int countAll() throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM books")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM books WHERE status=?")) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<String> findAllCategories() throws SQLException {
        List<String> categories = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT category FROM books WHERE category IS NOT NULL ORDER BY category")) {
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        }
        return categories;
    }

    private List<Book> query(String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Book> books = new ArrayList<>();
            while (rs.next()) books.add(mapRow(rs));
            return books;
        }
    }

    private List<Book> query(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Book> books = new ArrayList<>();
            while (rs.next()) books.add(mapRow(rs));
            return books;
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setIsbn(rs.getString("isbn"));
        book.setCategory(rs.getString("category"));
        book.setStatus(rs.getString("status"));
        String dateStr = rs.getString("date_added");
        if (dateStr != null && !dateStr.isEmpty()) {
            book.setDateAdded(LocalDate.parse(dateStr));
        }
        return book;
    }
}
