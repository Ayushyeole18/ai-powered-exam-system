package com.examsystem.util;

import com.examsystem.model.User;

/**
 * Tiny single-user session holder for this desktop app -- one JVM
 * instance, one logged-in user at a time.
 */
public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
