package com.examsystem.ui;

import com.examsystem.dao.UserDAO;
import com.examsystem.model.User;
import com.examsystem.ui.admin.AdminDashboard;
import com.examsystem.ui.student.StudentDashboard;
import com.examsystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Application entry screen. Authenticates against the users table and
 * routes to the Admin or Student portal based on the account's role.
 */
public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame() {
        super("AI-Powered Online Examination System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("Online Examination System", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY_DARK);

        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setBorder(new EmptyBorder(4, 0, 30, 0));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(fieldLabel("Username"));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));

        form.add(fieldLabel("Password"));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(10));

        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(16));

        JButton loginBtn = UITheme.primaryButton("Login");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.addActionListener(e -> attemptLogin());
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(10));

        JButton registerBtn = UITheme.secondaryButton("Create a student account");
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerBtn.addActionListener(e -> {
            new RegisterFrame(this).setVisible(true);
            setVisible(false);
        });
        form.add(registerBtn);

        JLabel hint = new JLabel("<html><center>Default admin: <b>admin</b> / <b>Admin@123</b><br>"
                + "(seed via PasswordUtil / schema.sql)</center></html>");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        hint.setBorder(new EmptyBorder(24, 0, 0, 0));

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(hint, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginBtn);
        setContentPane(root);
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 4, 0));
        return l;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            Optional<User> userOpt = userDAO.authenticate(username, password);
            if (userOpt.isEmpty()) {
                statusLabel.setText("Invalid username or password.");
                return;
            }
            User user = userOpt.get();
            Session.login(user);
            dispose();
            if (user.isAdmin()) {
                new AdminDashboard().setVisible(true);
            } else {
                new StudentDashboard().setVisible(true);
            }
        } catch (SQLException ex) {
            statusLabel.setText("Database error -- is MySQL running? (" + ex.getMessage() + ")");
        }
    }

    public static void main(String[] args) {
        UITheme.applyGlobalDefaults();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
