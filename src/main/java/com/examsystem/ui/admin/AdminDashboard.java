package com.examsystem.ui.admin;

import com.examsystem.ui.LoginFrame;
import com.examsystem.ui.UITheme;
import com.examsystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Main window for the Admin portal: exam management, question-bank
 * management, and a results/analytics view, organized as tabs.
 */
public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        super("Admin Portal - " + Session.getCurrentUser().getFullName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);

        root.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY);
        tabs.addTab("Manage Exams", new ManageExamsPanel());
        tabs.addTab("Question Bank", new ManageQuestionsPanel());
        tabs.addTab("Results & Insights", new ViewResultsPanel());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY_DARK);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }
}
