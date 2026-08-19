package com.examsystem.model;

/**
 * Represents a row in the {@code users} table. Immutable value object --
 * DAOs build these from ResultSets and hand them up to the UI layer.
 */
public class User {

    public enum Role { ADMIN, STUDENT }

    private final int userId;
    private final String username;
    private final String passwordHash;
    private final String salt;
    private final String fullName;
    private final String email;
    private final Role role;

    public User(int userId, String username, String passwordHash, String salt,
                String fullName, String email, Role role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }

    public boolean isAdmin() { return role == Role.ADMIN; }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}
