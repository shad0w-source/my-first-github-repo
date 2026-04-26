package com.lms.ui;

import com.lms.ui.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JLabel> navLabels = new LinkedHashMap<>();
    private final Map<String, JPanel> navItems = new LinkedHashMap<>();
    private String activePanel = "Dashboard";

    private DashboardPanel dashboardPanel;
    private BookCatalogPanel bookCatalogPanel;
    private MemberManagementPanel memberManagementPanel;
    private BorrowingReturnsPanel borrowingReturnsPanel;

    public MainFrame() {
        setTitle("Library Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        buildUI();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Content panels
        dashboardPanel = new DashboardPanel();
        bookCatalogPanel = new BookCatalogPanel();
        memberManagementPanel = new MemberManagementPanel();
        borrowingReturnsPanel = new BorrowingReturnsPanel();

        borrowingReturnsPanel.setOnTransactionComplete(() -> {
            dashboardPanel.refreshData();
            bookCatalogPanel.refreshData();
        });

        contentPanel.add(dashboardPanel, "Dashboard");
        contentPanel.add(bookCatalogPanel, "Book Catalog");
        contentPanel.add(memberManagementPanel, "Member Management");
        contentPanel.add(borrowingReturnsPanel, "Borrowing/Returns");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        highlightNav("Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Logo / Title
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(20, 20, 25, 20));
        logoPanel.setMaximumSize(new Dimension(220, 80));

        JLabel logoLabel = new JLabel("<html><b>Library Management</b><br>System</html>");
        logoLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        logoLabel.setForeground(Theme.PRIMARY);
        logoPanel.add(logoLabel, BorderLayout.CENTER);

        sidebar.add(logoPanel);

        // Search field
        JTextField searchField = new JTextField();
        searchField.setMaximumSize(new Dimension(190, 32));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                new EmptyBorder(5, 10, 5, 10)
        ));
        searchField.setFont(Theme.FONT_SMALL);
        searchField.setToolTipText("Search...");
        JPanel searchWrapper = new JPanel();
        searchWrapper.setOpaque(false);
        searchWrapper.setBorder(new EmptyBorder(0, 15, 15, 15));
        searchWrapper.setMaximumSize(new Dimension(220, 50));
        searchWrapper.setLayout(new BorderLayout());
        searchWrapper.add(searchField, BorderLayout.CENTER);
        sidebar.add(searchWrapper);

        // Navigation items
        String[] navNames = {"Dashboard", "Book Catalog", "Member Management", "Borrowing/Returns"};
        for (String name : navNames) {
            JPanel navItem = createNavItem(name);
            sidebar.add(navItem);
            navItems.put(name, navItem);
        }

        sidebar.add(Box.createVerticalGlue());

        // Add New Record button
        JButton addRecordBtn = Components.createPrimaryButton("Add New Record");
        addRecordBtn.setMaximumSize(new Dimension(190, 40));
        addRecordBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addRecordBtn.addActionListener(e -> {
            // Navigate to book catalog and trigger add
            switchTo("Book Catalog");
        });

        JPanel btnWrapper = new JPanel();
        btnWrapper.setOpaque(false);
        btnWrapper.setBorder(new EmptyBorder(10, 15, 10, 15));
        btnWrapper.setMaximumSize(new Dimension(220, 60));
        btnWrapper.setLayout(new BorderLayout());
        btnWrapper.add(addRecordBtn, BorderLayout.CENTER);
        sidebar.add(btnWrapper);

        // Logout
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        logoutPanel.setOpaque(false);
        logoutPanel.setBorder(new EmptyBorder(5, 15, 20, 15));
        logoutPanel.setMaximumSize(new Dimension(220, 50));
        JLabel logoutLabel = new JLabel("\u2190  Logout");
        logoutLabel.setFont(Theme.FONT_BODY);
        logoutLabel.setForeground(Theme.TEXT_SECONDARY);
        logoutLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int confirm = JOptionPane.showConfirmDialog(MainFrame.this,
                        "Are you sure you want to exit?", "Logout",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        logoutPanel.add(logoutLabel);
        sidebar.add(logoutPanel);

        return sidebar;
    }

    private JPanel createNavItem(String name) {
        JPanel item = new JPanel(new BorderLayout());
        item.setOpaque(true);
        item.setBackground(Theme.SIDEBAR_BG);
        item.setMaximumSize(new Dimension(220, 42));
        item.setBorder(new EmptyBorder(10, 20, 10, 20));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel(name);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_SECONDARY);
        item.add(label, BorderLayout.CENTER);

        navLabels.put(name, label);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                switchTo(name);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!name.equals(activePanel)) {
                    item.setBackground(new Color(240, 245, 250));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!name.equals(activePanel)) {
                    item.setBackground(Theme.SIDEBAR_BG);
                }
            }
        });

        return item;
    }

    private void switchTo(String name) {
        activePanel = name;
        cardLayout.show(contentPanel, name);
        highlightNav(name);

        // Refresh the target panel
        switch (name) {
            case "Dashboard" -> dashboardPanel.refreshData();
            case "Book Catalog" -> bookCatalogPanel.refreshData();
            case "Member Management" -> memberManagementPanel.refreshData();
            case "Borrowing/Returns" -> borrowingReturnsPanel.refreshData();
        }
    }

    private void highlightNav(String name) {
        for (Map.Entry<String, JPanel> entry : navItems.entrySet()) {
            boolean isActive = entry.getKey().equals(name);
            JPanel item = entry.getValue();
            JLabel label = navLabels.get(entry.getKey());

            if (isActive) {
                item.setBackground(Theme.SIDEBAR_ACTIVE);
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.PRIMARY),
                        new EmptyBorder(10, 17, 10, 20)
                ));
                label.setFont(new Font("SansSerif", Font.BOLD, 13));
                label.setForeground(Theme.PRIMARY);
            } else {
                item.setBackground(Theme.SIDEBAR_BG);
                item.setBorder(new EmptyBorder(10, 20, 10, 20));
                label.setFont(Theme.FONT_BODY);
                label.setForeground(Theme.TEXT_SECONDARY);
            }
        }
    }
}
