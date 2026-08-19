package com.examsystem;

import com.examsystem.ui.LoginFrame;
import com.examsystem.ui.UITheme;

import javax.swing.*;

/**
 * Application entry point. Boots the Swing UI starting at the login
 * screen. See README.md for MySQL setup instructions before running.
 */
public class Main {
    public static void main(String[] args) {
        UITheme.applyGlobalDefaults();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
