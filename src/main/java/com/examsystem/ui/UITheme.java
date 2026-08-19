package com.examsystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Small shared set of colors/fonts so every screen in the app looks
 * consistent without copy-pasting Swing styling code everywhere.
 */
public final class UITheme {

    public static final Color PRIMARY = new Color(0x2F, 0x54, 0xEB);
    public static final Color PRIMARY_DARK = new Color(0x1E, 0x3A, 0xC9);
    public static final Color DANGER = new Color(0xE5, 0x3E, 0x3E);
    public static final Color SUCCESS = new Color(0x1F, 0xA0, 0x63);
    public static final Color WARNING = new Color(0xE8, 0x8A, 0x1E);
    public static final Color BACKGROUND = new Color(0xF5, 0xF6, 0xFA);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(0xE1, 0xE4, 0xEC);
    public static final Color TEXT_MUTED = new Color(0x6B, 0x72, 0x80);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private UITheme() {
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(Color.WHITE);
        b.setForeground(PRIMARY);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                new EmptyBorder(9, 17, 9, 17)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(DANGER);
        return b;
    }

    public static void applyGlobalDefaults() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to default cross-platform L&F
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("Table.rowHeight", 26);
    }
}
