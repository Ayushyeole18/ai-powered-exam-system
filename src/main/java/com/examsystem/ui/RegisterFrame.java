package com.examsystem.ui;

import com.examsystem.dao.UserDAO;
import com.examsystem.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Self-service registration screen for new students. Admin accounts are
 * intentionally not creatable here -- seed the first admin via
 * database/schema.sql or PasswordUtil's CLI helper.
 */
public class RegisterFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private final JTextField fullNameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");
    private final LoginFrame parentLogin;

    public RegisterFrame(LoginFrame parentLogin) {
        super("Create Student Account");
        this.parentLogin = parentLogin;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Create your account");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(20));

        root.add(labeled("Full name", fullNameField));
        root.add(Box.createVerticalStrut(12));
        root.add(labeled("Username", usernameField));
        root.add(Box.createVerticalStrut(12));
        root.add(labeled("Email", emailField));
        root.add(Box.createVerticalStrut(12));
        root.add(labeled("Password", passwordField));
        root.add(Box.createVerticalStrut(12));

        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(statusLabel);
        root.add(Box.createVerticalStrut(12));

        JButton registerBtn = UITheme.primaryButton("Register");
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerBtn.addActionListener(e -> register());
        root.add(registerBtn);
        root.add(Box.createVerticalStrut(10));

        JButton backBtn = UITheme.secondaryButton("Back to login");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        backBtn.addActionListener(e -> {
            dispose();
            parentLogin.setVisible(true);
        });
        root.add(backBtn);

        setContentPane(root);
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        p.add(l);
        p.add(field);
        return p;
    }

    private void register() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Full name, username, and password are required.");
            return;
        }
        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters.");
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                statusLabel.setText("That username is already taken.");
                return;
            }
            userDAO.register(username, password, fullName, email, User.Role.STUDENT);
            JOptionPane.showMessageDialog(this, "Account created! You can now log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            parentLogin.setVisible(true);
        } catch (SQLException ex) {
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }
}
