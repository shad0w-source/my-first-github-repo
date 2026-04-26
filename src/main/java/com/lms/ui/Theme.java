package com.lms.ui;

import java.awt.*;

public class Theme {
    // Colors from the Figma design
    public static final Color PRIMARY = new Color(26, 54, 93);       // Dark navy blue
    public static final Color PRIMARY_DARK = new Color(17, 37, 65);  // Darker navy
    public static final Color ACCENT = new Color(37, 99, 170);       // Medium blue
    public static final Color BACKGROUND = new Color(245, 247, 250); // Light gray background
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(30, 30, 30);
    public static final Color TEXT_SECONDARY = new Color(120, 120, 120);
    public static final Color BORDER = new Color(220, 225, 230);
    public static final Color TABLE_HEADER = new Color(245, 247, 250);
    public static final Color TABLE_ROW_ALT = new Color(250, 251, 253);
    public static final Color SIDEBAR_BG = new Color(255, 255, 255);
    public static final Color SIDEBAR_ACTIVE = new Color(230, 240, 255);

    // Status colors
    public static final Color STATUS_AVAILABLE = new Color(34, 139, 34);
    public static final Color STATUS_BORROWED = new Color(37, 99, 170);
    public static final Color STATUS_RESERVED = new Color(255, 165, 0);
    public static final Color STATUS_OVERDUE = new Color(200, 50, 50);
    public static final Color STATUS_ACTIVE = new Color(34, 139, 34);

    // Stat card colors
    public static final Color CARD_BLUE = new Color(37, 99, 170);
    public static final Color CARD_GREEN = new Color(34, 139, 34);
    public static final Color CARD_ORANGE = new Color(230, 140, 20);
    public static final Color CARD_RED = new Color(200, 50, 50);

    // Fonts
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_STAT_NUMBER = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_STAT_LABEL = new Font("SansSerif", Font.PLAIN, 11);

    public static Color getStatusColor(String status) {
        if (status == null) return TEXT_SECONDARY;
        return switch (status) {
            case "Available", "Active" -> STATUS_AVAILABLE;
            case "Borrowed" -> STATUS_BORROWED;
            case "Reserved" -> STATUS_RESERVED;
            case "Overdue" -> STATUS_OVERDUE;
            case "Returned" -> CARD_GREEN;
            default -> TEXT_SECONDARY;
        };
    }
}
