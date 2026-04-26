package com.lms.ui.panels;

import com.lms.dao.BookDAO;
import com.lms.model.Book;
import com.lms.ui.Components;
import com.lms.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookCatalogPanel extends JPanel {
    private final BookDAO bookDAO = new BookDAO();
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> genreFilter;
    private JComboBox<String> statusFilter;
    private JLabel countLabel;

    public BookCatalogPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 40, 30, 40));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Library Index");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.PRIMARY);

        JButton addBtn = Components.createPrimaryButton("Add New Book");
        addBtn.addActionListener(e -> showAddBookDialog());

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(addBtn, BorderLayout.EAST);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        genreFilter = Components.createStyledComboBox(new String[]{"All Genres"});
        statusFilter = Components.createStyledComboBox(new String[]{"All Statuses", "Available", "Borrowed", "Reserved", "Overdue"});

        genreFilter.addActionListener(e -> refreshData());
        statusFilter.addActionListener(e -> refreshData());

        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(genreFilter);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);

        // Top section
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        headerPanel.setAlignmentX(LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(LEFT_ALIGNMENT);
        topPanel.add(headerPanel);
        topPanel.add(filterPanel);

        // Table
        String[] columns = {"Book Title & Author", "ISBN-13", "Category", "Status", "Date Added", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 5; }
        };
        bookTable = new JTable(tableModel);
        Components.styleTable(bookTable);
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(120);

        // Custom renderers
        bookTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel panel = new JPanel(new BorderLayout());
                panel.setBorder(new EmptyBorder(4, 12, 4, 12));
                if (!isSelected) {
                    panel.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                } else {
                    panel.setBackground(table.getSelectionBackground());
                }
                String val = value != null ? value.toString() : "";
                String[] parts = val.split("\n");
                JLabel titleLbl = new JLabel(parts.length > 0 ? parts[0] : "");
                titleLbl.setFont(Theme.FONT_HEADING);
                titleLbl.setForeground(Theme.TEXT_PRIMARY);
                panel.add(titleLbl, BorderLayout.NORTH);
                if (parts.length > 1) {
                    JLabel authorLbl = new JLabel(parts[1]);
                    authorLbl.setFont(Theme.FONT_SMALL);
                    authorLbl.setForeground(Theme.TEXT_SECONDARY);
                    panel.add(authorLbl, BorderLayout.SOUTH);
                }
                return panel;
            }
        });

        // Status column
        bookTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                String status = value != null ? value.toString() : "";
                JLabel label = new JLabel(status, SwingConstants.CENTER);
                label.setFont(new Font("SansSerif", Font.BOLD, 11));
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBackground(Theme.getStatusColor(status));
                label.setBorder(new EmptyBorder(3, 8, 3, 8));

                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
                if (!isSelected) {
                    panel.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                } else {
                    panel.setBackground(table.getSelectionBackground());
                }
                panel.add(label);
                return panel;
            }
        });

        // Actions column
        bookTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 8));
                if (!isSelected) {
                    panel.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                } else {
                    panel.setBackground(table.getSelectionBackground());
                }
                JButton editBtn = new JButton("Edit");
                editBtn.setFont(Theme.FONT_SMALL);
                editBtn.setForeground(Theme.ACCENT);
                editBtn.setBackground(panel.getBackground());
                editBtn.setBorderPainted(false);
                editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                JButton delBtn = new JButton("Delete");
                delBtn.setFont(Theme.FONT_SMALL);
                delBtn.setForeground(Theme.STATUS_OVERDUE);
                delBtn.setBackground(panel.getBackground());
                delBtn.setBorderPainted(false);
                delBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                panel.add(editBtn);
                panel.add(delBtn);
                return panel;
            }
        });

        // Handle clicks on Edit/Delete
        bookTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = bookTable.columnAtPoint(e.getPoint());
                int row = bookTable.rowAtPoint(e.getPoint());
                if (col == 5 && row >= 0) {
                    int clickX = e.getPoint().x - bookTable.getCellRect(row, col, true).x;
                    if (clickX < 60) {
                        showEditBookDialog(row);
                    } else {
                        deleteBook(row);
                    }
                }
            }
        });

        // Bottom
        countLabel = new JLabel("");
        countLabel.setFont(Theme.FONT_SMALL);
        countLabel.setForeground(Theme.TEXT_SECONDARY);
        countLabel.setBorder(new EmptyBorder(10, 0, 0, 0));

        add(topPanel, BorderLayout.NORTH);
        add(Components.wrapInScrollPane(bookTable), BorderLayout.CENTER);
        add(countLabel, BorderLayout.SOUTH);

        loadCategories();
        refreshData();
    }

    private void loadCategories() {
        try {
            List<String> categories = bookDAO.findAllCategories();
            genreFilter.removeAllItems();
            genreFilter.addItem("All Genres");
            for (String cat : categories) genreFilter.addItem(cat);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void refreshData() {
        try {
            String genre = (String) genreFilter.getSelectedItem();
            String status = (String) statusFilter.getSelectedItem();
            List<Book> books = bookDAO.search(genre, status, null);

            tableModel.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            for (Book b : books) {
                tableModel.addRow(new Object[]{
                        b.getTitle() + "\n" + b.getAuthor(),
                        b.getIsbn(),
                        b.getCategory(),
                        b.getStatus(),
                        b.getDateAdded() != null ? b.getDateAdded().format(fmt) : "",
                        "actions"
                });
            }
            countLabel.setText("Showing " + books.size() + " of " + bookDAO.countAll() + " books");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddBookDialog() {
        JPanel form = createBookForm(null);
        int result = JOptionPane.showConfirmDialog(this, form, "Add New Book",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Book book = extractBookFromForm(form);
                bookDAO.insert(book);
                loadCategories();
                refreshData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error adding book: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditBookDialog(int row) {
        try {
            List<Book> books = bookDAO.search(
                    (String) genreFilter.getSelectedItem(),
                    (String) statusFilter.getSelectedItem(), null);
            if (row >= books.size()) return;
            Book book = books.get(row);

            JPanel form = createBookForm(book);
            int result = JOptionPane.showConfirmDialog(this, form, "Edit Book",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                Book updated = extractBookFromForm(form);
                updated.setId(book.getId());
                bookDAO.update(updated);
                loadCategories();
                refreshData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error editing book: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBook(int row) {
        try {
            List<Book> books = bookDAO.search(
                    (String) genreFilter.getSelectedItem(),
                    (String) statusFilter.getSelectedItem(), null);
            if (row >= books.size()) return;
            Book book = books.get(row);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + book.getTitle() + "\"?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                bookDAO.delete(book.getId());
                loadCategories();
                refreshData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting book: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createBookForm(Book book) {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField titleField = new JTextField(book != null ? book.getTitle() : "");
        JTextField authorField = new JTextField(book != null ? book.getAuthor() : "");
        JTextField isbnField = new JTextField(book != null ? book.getIsbn() : "");
        JTextField categoryField = new JTextField(book != null ? book.getCategory() : "");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Available", "Borrowed", "Reserved", "Overdue"});
        if (book != null) statusBox.setSelectedItem(book.getStatus());

        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("ISBN:"));
        form.add(isbnField);
        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        form.putClientProperty("titleField", titleField);
        form.putClientProperty("authorField", authorField);
        form.putClientProperty("isbnField", isbnField);
        form.putClientProperty("categoryField", categoryField);
        form.putClientProperty("statusBox", statusBox);

        return form;
    }

    private Book extractBookFromForm(JPanel form) {
        JTextField titleField = (JTextField) form.getClientProperty("titleField");
        JTextField authorField = (JTextField) form.getClientProperty("authorField");
        JTextField isbnField = (JTextField) form.getClientProperty("isbnField");
        JTextField categoryField = (JTextField) form.getClientProperty("categoryField");
        JComboBox<?> statusBox = (JComboBox<?>) form.getClientProperty("statusBox");

        return new Book(
                titleField.getText().trim(),
                authorField.getText().trim(),
                isbnField.getText().trim(),
                categoryField.getText().trim(),
                (String) statusBox.getSelectedItem(),
                LocalDate.now()
        );
    }
}
