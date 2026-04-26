package com.lms.ui.panels;

import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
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

public class DashboardPanel extends JPanel {
    private final BookDAO bookDAO = new BookDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final TransactionDAO txnDAO = new TransactionDAO();
    private JTable activityTable;
    private DefaultTableModel tableModel;
    private JPanel statsPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 40, 30, 40));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Library Management System");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.PRIMARY);
        headerPanel.add(title, BorderLayout.WEST);

        // Stats cards
        statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        // Recent Activity
        JPanel activityPanel = new JPanel(new BorderLayout());
        activityPanel.setOpaque(false);
        activityPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel activityTitle = new JLabel("Recent Activity");
        activityTitle.setFont(Theme.FONT_SUBTITLE);
        activityTitle.setForeground(Theme.PRIMARY);
        activityTitle.setBorder(new EmptyBorder(0, 0, 15, 0));

        String[] columns = {"Book Title", "Member", "Action", "Date / Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        activityTable = new JTable(tableModel);
        Components.styleTable(activityTable);

        // Custom renderer for Action column
        activityTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String action = value != null ? value.toString() : "";
                if (!isSelected) {
                    label.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                }
                if ("Borrow".equals(action)) {
                    label.setForeground(Theme.ACCENT);
                    label.setText("\u2192  Borrow");
                } else if ("Return".equals(action)) {
                    label.setForeground(Theme.STATUS_AVAILABLE);
                    label.setText("\u2190  Return");
                }
                label.setFont(Theme.FONT_HEADING);
                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                return label;
            }
        });

        activityPanel.add(activityTitle, BorderLayout.NORTH);
        activityPanel.add(Components.wrapInScrollPane(activityTable), BorderLayout.CENTER);

        // Assemble
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        headerPanel.setAlignmentX(LEFT_ALIGNMENT);
        statsPanel.setAlignmentX(LEFT_ALIGNMENT);
        topPanel.add(headerPanel);
        topPanel.add(statsPanel);

        add(topPanel, BorderLayout.NORTH);
        add(activityPanel, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        try {
            int totalBooks = bookDAO.countAll();
            int activeMembers = memberDAO.countByStatus("Active");
            int checkedOut = txnDAO.countCheckedOut();
            int overdue = txnDAO.countOverdue();

            statsPanel.removeAll();
            statsPanel.add(Components.createStatCard("Total Books",
                    String.format("%,d", totalBooks), Theme.CARD_BLUE));
            statsPanel.add(Components.createStatCard("Active Members",
                    String.format("%,d", activeMembers), Theme.CARD_GREEN));
            statsPanel.add(Components.createStatCard("Books Checked Out",
                    String.format("%,d", checkedOut), Theme.CARD_ORANGE));
            statsPanel.add(Components.createStatCard("Overdue Items",
                    String.format("%,d", overdue), Theme.CARD_RED));
            statsPanel.revalidate();
            statsPanel.repaint();

            // Recent activity
            tableModel.setRowCount(0);
            List<Transaction> recent = txnDAO.findRecentActivity(10);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a");

            for (Transaction t : recent) {
                String dateStr;
                LocalDateTime dt = t.getDateTime();
                if (dt.toLocalDate().equals(LocalDate.now())) {
                    dateStr = "Today, " + dt.format(DateTimeFormatter.ofPattern("hh:mm a"));
                } else if (dt.toLocalDate().equals(LocalDate.now().minusDays(1))) {
                    dateStr = "Yesterday, " + dt.format(DateTimeFormatter.ofPattern("hh:mm a"));
                } else {
                    dateStr = dt.format(fmt);
                }
                tableModel.addRow(new Object[]{t.getBookTitle(), t.getMemberName(), t.getAction(), dateStr});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading dashboard data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
