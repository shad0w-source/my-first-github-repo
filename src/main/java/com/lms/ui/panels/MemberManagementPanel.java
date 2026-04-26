package com.lms.ui.panels;

import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Member;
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

public class MemberManagementPanel extends JPanel {
    private final MemberDAO memberDAO = new MemberDAO();
    private final TransactionDAO txnDAO = new TransactionDAO();
    private JTable memberTable;
    private DefaultTableModel tableModel;
    private JPanel statsPanel;
    private JLabel countLabel;

    public MemberManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 40, 30, 40));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Member Management");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.PRIMARY);

        JButton registerBtn = Components.createPrimaryButton("Register New Member");
        registerBtn.addActionListener(e -> showRegisterDialog());

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(registerBtn, BorderLayout.EAST);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Stats cards
        statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Directory Label
        JLabel directoryLabel = new JLabel("Member Directory");
        directoryLabel.setFont(Theme.FONT_SUBTITLE);
        directoryLabel.setForeground(Theme.PRIMARY);
        directoryLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Table
        String[] columns = {"Member", "Member ID", "Email Address", "Joined Date", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 5; }
        };
        memberTable = new JTable(tableModel);
        Components.styleTable(memberTable);
        memberTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        memberTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        memberTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        memberTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        memberTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        memberTable.getColumnModel().getColumn(5).setPreferredWidth(120);

        // Custom renderer for Member column (name + role)
        memberTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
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
                JLabel nameLbl = new JLabel(parts.length > 0 ? parts[0] : "");
                nameLbl.setFont(Theme.FONT_HEADING);
                nameLbl.setForeground(Theme.TEXT_PRIMARY);
                panel.add(nameLbl, BorderLayout.NORTH);
                if (parts.length > 1) {
                    JLabel roleLbl = new JLabel(parts[1]);
                    roleLbl.setFont(Theme.FONT_SMALL);
                    roleLbl.setForeground(Theme.TEXT_SECONDARY);
                    panel.add(roleLbl, BorderLayout.SOUTH);
                }
                return panel;
            }
        });

        // Status column
        memberTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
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
        memberTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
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

        memberTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = memberTable.columnAtPoint(e.getPoint());
                int row = memberTable.rowAtPoint(e.getPoint());
                if (col == 5 && row >= 0) {
                    int clickX = e.getPoint().x - memberTable.getCellRect(row, col, true).x;
                    if (clickX < 60) {
                        showEditDialog(row);
                    } else {
                        deleteMember(row);
                    }
                }
            }
        });

        countLabel = new JLabel("");
        countLabel.setFont(Theme.FONT_SMALL);
        countLabel.setForeground(Theme.TEXT_SECONDARY);
        countLabel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Assemble top
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        headerPanel.setAlignmentX(LEFT_ALIGNMENT);
        statsPanel.setAlignmentX(LEFT_ALIGNMENT);
        directoryLabel.setAlignmentX(LEFT_ALIGNMENT);
        topPanel.add(headerPanel);
        topPanel.add(statsPanel);
        topPanel.add(directoryLabel);

        add(topPanel, BorderLayout.NORTH);
        add(Components.wrapInScrollPane(memberTable), BorderLayout.CENTER);
        add(countLabel, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        try {
            int total = memberDAO.countAll();
            int active = memberDAO.countByStatus("Active");
            int newThisMonth = memberDAO.countNewThisMonth();
            int overdueFines = txnDAO.countOverdue();

            statsPanel.removeAll();
            statsPanel.add(Components.createStatCard("Total Members",
                    String.format("%,d", total), Theme.CARD_BLUE));
            statsPanel.add(Components.createStatCard("Active This Week",
                    String.format("%,d", active), Theme.CARD_GREEN));
            statsPanel.add(Components.createStatCard("New Registrations",
                    String.format("%,d", newThisMonth), Theme.CARD_ORANGE));
            statsPanel.add(Components.createStatCard("Overdue Fines",
                    String.format("%,d", overdueFines), Theme.CARD_RED));
            statsPanel.revalidate();
            statsPanel.repaint();

            tableModel.setRowCount(0);
            List<Member> members = memberDAO.findAll();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            for (Member m : members) {
                tableModel.addRow(new Object[]{
                        m.getName() + "\n" + (m.getRole() != null ? m.getRole() : ""),
                        m.getMemberId(),
                        m.getEmail(),
                        m.getJoinedDate() != null ? m.getJoinedDate().format(fmt) : "",
                        m.getStatus(),
                        "actions"
                });
            }
            countLabel.setText("Showing " + members.size() + " of " + total + " members");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading members: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRegisterDialog() {
        try {
            String nextId = memberDAO.generateNextMemberId();
            JPanel form = createMemberForm(null, nextId);
            int result = JOptionPane.showConfirmDialog(this, form, "Register New Member",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                Member member = extractMemberFromForm(form);
                memberDAO.insert(member);
                refreshData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditDialog(int row) {
        try {
            List<Member> members = memberDAO.findAll();
            if (row >= members.size()) return;
            Member member = members.get(row);

            JPanel form = createMemberForm(member, member.getMemberId());
            int result = JOptionPane.showConfirmDialog(this, form, "Edit Member",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                Member updated = extractMemberFromForm(form);
                updated.setId(member.getId());
                memberDAO.update(updated);
                refreshData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember(int row) {
        try {
            List<Member> members = memberDAO.findAll();
            if (row >= members.size()) return;
            Member member = members.get(row);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete member \"" + member.getName() + "\"?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                memberDAO.delete(member.getId());
                refreshData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createMemberForm(Member member, String memberId) {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField idField = new JTextField(memberId);
        idField.setEditable(member == null);
        JTextField nameField = new JTextField(member != null ? member.getName() : "");
        JTextField roleField = new JTextField(member != null ? member.getRole() : "");
        JTextField emailField = new JTextField(member != null ? member.getEmail() : "");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Active", "Inactive"});
        if (member != null) statusBox.setSelectedItem(member.getStatus());

        form.add(new JLabel("Member ID:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Role:"));
        form.add(roleField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        form.putClientProperty("idField", idField);
        form.putClientProperty("nameField", nameField);
        form.putClientProperty("roleField", roleField);
        form.putClientProperty("emailField", emailField);
        form.putClientProperty("statusBox", statusBox);

        return form;
    }

    private Member extractMemberFromForm(JPanel form) {
        JTextField idField = (JTextField) form.getClientProperty("idField");
        JTextField nameField = (JTextField) form.getClientProperty("nameField");
        JTextField roleField = (JTextField) form.getClientProperty("roleField");
        JTextField emailField = (JTextField) form.getClientProperty("emailField");
        JComboBox<?> statusBox = (JComboBox<?>) form.getClientProperty("statusBox");

        return new Member(
                idField.getText().trim(),
                nameField.getText().trim(),
                roleField.getText().trim(),
                emailField.getText().trim(),
                LocalDate.now(),
                (String) statusBox.getSelectedItem()
        );
    }
}
