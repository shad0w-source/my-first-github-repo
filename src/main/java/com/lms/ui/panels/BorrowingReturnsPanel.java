package com.lms.ui.panels;

import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Book;
import com.lms.model.Member;
import com.lms.model.Transaction;
import com.lms.ui.Components;
import com.lms.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BorrowingReturnsPanel extends JPanel {
    private final BookDAO bookDAO = new BookDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final TransactionDAO txnDAO = new TransactionDAO();
    private JTextField memberIdField;
    private JTextField isbnField;
    private JTable recordsTable;
    private DefaultTableModel tableModel;
    private JTabbedPane tabbedPane;
    private Runnable onTransactionComplete;

    public BorrowingReturnsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 40, 30, 40));
        buildUI();
    }

    public void setOnTransactionComplete(Runnable callback) {
        this.onTransactionComplete = callback;
    }

    private void buildUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("The Archival Modernist");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.PRIMARY);

        JTextField searchField = Components.createStyledTextField("Search...");
        searchField.setPreferredSize(new Dimension(200, 36));

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(searchField, BorderLayout.EAST);
        headerPanel.setBorder(new EmptyBorder(0, 0, 25, 0));

        // Main content split
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();

        // Left: Process Transaction
        JPanel processPanel = createProcessTransactionPanel();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.35;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 20);
        contentPanel.add(processPanel, gbc);

        // Right: Records tabs
        JPanel recordsPanel = createRecordsPanel();
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, 0, 0, 0);
        contentPanel.add(recordsPanel, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createProcessTransactionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel heading = new JLabel("Process Transaction");
        heading.setFont(Theme.FONT_SUBTITLE);
        heading.setForeground(Theme.PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel memberLabel = new JLabel("MEMBER ID");
        memberLabel.setFont(Theme.FONT_SMALL);
        memberLabel.setForeground(Theme.TEXT_SECONDARY);
        memberLabel.setAlignmentX(LEFT_ALIGNMENT);
        memberLabel.setBorder(new EmptyBorder(20, 0, 5, 0));

        memberIdField = Components.createStyledTextField("Enter or Scan ID");
        memberIdField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        memberIdField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel isbnLabel = new JLabel("ASSET ISBN");
        isbnLabel.setFont(Theme.FONT_SMALL);
        isbnLabel.setForeground(Theme.TEXT_SECONDARY);
        isbnLabel.setAlignmentX(LEFT_ALIGNMENT);
        isbnLabel.setBorder(new EmptyBorder(15, 0, 5, 0));

        isbnField = Components.createStyledTextField("Scan ISBN Barcode");
        isbnField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        isbnField.setAlignmentX(LEFT_ALIGNMENT);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(LEFT_ALIGNMENT);
        btnPanel.setBorder(new EmptyBorder(25, 0, 0, 0));

        JButton issueBtn = Components.createPrimaryButton("Issue");
        issueBtn.addActionListener(e -> processIssue());

        JButton returnBtn = Components.createSecondaryButton("Return");
        returnBtn.addActionListener(e -> processReturn());

        btnPanel.add(issueBtn);
        btnPanel.add(returnBtn);

        panel.add(heading);
        panel.add(memberLabel);
        panel.add(memberIdField);
        panel.add(isbnLabel);
        panel.add(isbnField);
        panel.add(btnPanel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_HEADING);
        tabbedPane.setBackground(Color.WHITE);

        // Active Borrowings tab
        String[] columns = {"Member", "Book Title", "Due Date", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 4; }
        };
        recordsTable = new JTable(tableModel);
        Components.styleTable(recordsTable);
        recordsTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        recordsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        recordsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        recordsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        recordsTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        // Status column renderer
        recordsTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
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
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
                if (!isSelected) {
                    p.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                } else {
                    p.setBackground(table.getSelectionBackground());
                }
                p.add(label);
                return p;
            }
        });

        // Actions column
        recordsTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
                if (!isSelected) {
                    p.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                } else {
                    p.setBackground(table.getSelectionBackground());
                }
                JButton returnBtn = new JButton("Return");
                returnBtn.setFont(Theme.FONT_SMALL);
                returnBtn.setForeground(Theme.ACCENT);
                returnBtn.setBackground(p.getBackground());
                returnBtn.setBorderPainted(false);
                returnBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                p.add(returnBtn);
                return p;
            }
        });

        recordsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = recordsTable.columnAtPoint(e.getPoint());
                int row = recordsTable.rowAtPoint(e.getPoint());
                if (col == 4 && row >= 0) {
                    returnBookFromTable(row);
                }
            }
        });

        JPanel activePanel = new JPanel(new BorderLayout());
        activePanel.setBackground(Color.WHITE);
        activePanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        JLabel currentLabel = new JLabel("Currently Issued Records");
        currentLabel.setFont(Theme.FONT_HEADING);
        currentLabel.setForeground(Theme.PRIMARY);
        currentLabel.setBorder(new EmptyBorder(0, 5, 10, 0));
        activePanel.add(currentLabel, BorderLayout.NORTH);
        activePanel.add(Components.wrapInScrollPane(recordsTable), BorderLayout.CENTER);

        tabbedPane.addTab("Active Borrowings", activePanel);
        tabbedPane.addTab("Return History", createReturnHistoryTab());
        tabbedPane.addTab("Overdue Queue", createOverdueTab());

        tabbedPane.addChangeListener(e -> refreshData());

        panel.add(tabbedPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReturnHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 0, 0, 0));
        return panel;
    }

    private JPanel createOverdueTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 0, 0, 0));
        return panel;
    }

    private void processIssue() {
        String membIdStr = memberIdField.getText().trim();
        String isbn = isbnField.getText().trim();

        if (membIdStr.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Member ID and ISBN.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Member member = memberDAO.findByMemberId(membIdStr);
            if (member == null) {
                JOptionPane.showMessageDialog(this, "Member not found: " + membIdStr,
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Book book = bookDAO.findByIsbn(isbn);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "Book not found with ISBN: " + isbn,
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!"Available".equals(book.getStatus())) {
                JOptionPane.showMessageDialog(this,
                        "Book is not available. Current status: " + book.getStatus(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Transaction txn = new Transaction(
                    member.getId(), book.getId(), "Borrow",
                    LocalDateTime.now(), LocalDate.now().plusDays(14), "Active"
            );
            txnDAO.insert(txn);

            book.setStatus("Borrowed");
            bookDAO.update(book);

            memberIdField.setText("");
            isbnField.setText("");

            JOptionPane.showMessageDialog(this,
                    "Book \"" + book.getTitle() + "\" issued to " + member.getName() + ".\nDue: " + txn.getDueDate(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            refreshData();
            if (onTransactionComplete != null) onTransactionComplete.run();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error processing issue: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processReturn() {
        String membIdStr = memberIdField.getText().trim();
        String isbn = isbnField.getText().trim();

        if (isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the ISBN of the book to return.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Book book = bookDAO.findByIsbn(isbn);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "Book not found with ISBN: " + isbn,
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Transaction activeTxn = txnDAO.findActiveBorrowByBook(book.getId());
            if (activeTxn == null) {
                JOptionPane.showMessageDialog(this,
                        "No active borrowing found for this book.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create return transaction
            Member member = memberDAO.findById(activeTxn.getMemberId());
            Transaction returnTxn = new Transaction(
                    activeTxn.getMemberId(), book.getId(), "Return",
                    LocalDateTime.now(), null, "Returned"
            );
            txnDAO.insert(returnTxn);

            // Update borrow status
            txnDAO.updateStatus(activeTxn.getId(), "Returned");

            // Update book status
            book.setStatus("Available");
            bookDAO.update(book);

            memberIdField.setText("");
            isbnField.setText("");

            String memberName = member != null ? member.getName() : "Unknown";
            JOptionPane.showMessageDialog(this,
                    "Book \"" + book.getTitle() + "\" returned by " + memberName + ".",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            refreshData();
            if (onTransactionComplete != null) onTransactionComplete.run();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error processing return: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnBookFromTable(int row) {
        try {
            List<Transaction> active = txnDAO.findActiveBorrowings();
            if (row >= active.size()) return;
            Transaction txn = active.get(row);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Return \"" + txn.getBookTitle() + "\" from " + txn.getMemberName() + "?",
                    "Confirm Return", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Transaction returnTxn = new Transaction(
                        txn.getMemberId(), txn.getBookId(), "Return",
                        LocalDateTime.now(), null, "Returned"
                );
                txnDAO.insert(returnTxn);
                txnDAO.updateStatus(txn.getId(), "Returned");

                Book book = bookDAO.findById(txn.getBookId());
                if (book != null) {
                    book.setStatus("Available");
                    bookDAO.update(book);
                }

                refreshData();
                if (onTransactionComplete != null) onTransactionComplete.run();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        try {
            int selectedTab = tabbedPane.getSelectedIndex();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");

            if (selectedTab == 0) {
                // Active Borrowings
                tableModel.setRowCount(0);
                List<Transaction> active = txnDAO.findActiveBorrowings();
                for (Transaction t : active) {
                    String status = t.getStatus();
                    if ("Active".equals(status) && t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now())) {
                        status = "Overdue";
                    }
                    tableModel.addRow(new Object[]{
                            t.getMemberName(),
                            t.getBookTitle(),
                            t.getDueDate() != null ? t.getDueDate().format(fmt) : "",
                            status,
                            "return"
                    });
                }
            } else if (selectedTab == 1) {
                // Return History
                JPanel histPanel = (JPanel) tabbedPane.getComponentAt(1);
                histPanel.removeAll();

                String[] cols = {"Member", "Book Title", "Returned On", "Status"};
                DefaultTableModel histModel = new DefaultTableModel(cols, 0) {
                    @Override
                    public boolean isCellEditable(int row, int col) { return false; }
                };
                JTable histTable = new JTable(histModel);
                Components.styleTable(histTable);

                List<Transaction> returns = txnDAO.findReturnHistory();
                for (Transaction t : returns) {
                    histModel.addRow(new Object[]{
                            t.getMemberName(),
                            t.getBookTitle(),
                            t.getDateTime().format(DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a")),
                            "Returned"
                    });
                }

                histPanel.add(Components.wrapInScrollPane(histTable), BorderLayout.CENTER);
                histPanel.revalidate();
                histPanel.repaint();
            } else if (selectedTab == 2) {
                // Overdue Queue
                JPanel overduePanel = (JPanel) tabbedPane.getComponentAt(2);
                overduePanel.removeAll();

                String[] cols = {"Member", "Book Title", "Due Date", "Days Overdue"};
                DefaultTableModel overdueModel = new DefaultTableModel(cols, 0) {
                    @Override
                    public boolean isCellEditable(int row, int col) { return false; }
                };
                JTable overdueTable = new JTable(overdueModel);
                Components.styleTable(overdueTable);

                List<Transaction> overdue = txnDAO.findOverdue();
                for (Transaction t : overdue) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(t.getDueDate(), LocalDate.now());
                    overdueModel.addRow(new Object[]{
                            t.getMemberName(),
                            t.getBookTitle(),
                            t.getDueDate().format(fmt),
                            days + " days"
                    });
                }

                overduePanel.add(Components.wrapInScrollPane(overdueTable), BorderLayout.CENTER);
                overduePanel.revalidate();
                overduePanel.repaint();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading records: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
