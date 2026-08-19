package com.examsystem.dao;

import com.examsystem.db.DBConnection;
import com.examsystem.model.User;
import com.examsystem.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC data-access object for the {@code users} table. Handles both
 * registration (with salted-hash password creation) and authentication.
 */
public class UserDAO {

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Authenticates a login attempt. Returns the User on success, or
     * empty if the username doesn't exist or the password is wrong.
     * Deliberately gives the same "invalid credentials" outward result
     * for both cases so callers don't leak which one failed.
     */
    public Optional<User> authenticate(String username, String plainPassword) throws SQLException {
        Optional<User> userOpt = findByUsername(username);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        User user = userOpt.get();
        boolean ok = PasswordUtil.verify(plainPassword, user.getSalt(), user.getPasswordHash());
        return ok ? Optional.of(user) : Optional.empty();
    }

    /** Registers a new user, hashing the password with a fresh random salt. */
    public User register(String username, String plainPassword, String fullName,
                          String email, User.Role role) throws SQLException {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(plainPassword, salt);

        String sql = "INSERT INTO users (username, password_hash, salt, full_name, email, role) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, fullName);
            ps.setString(5, email);
            ps.setString(6, role.name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new User(id, username, hash, salt, fullName, email, role);
            }
        }
    }

    public List<User> findAllStudents() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'STUDENT' ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    public boolean usernameExists(String username) throws SQLException {
        return findByUsername(username).isPresent();
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("salt"),
                rs.getString("full_name"),
                rs.getString("email"),
                User.Role.valueOf(rs.getString("role"))
        );
    }
}
