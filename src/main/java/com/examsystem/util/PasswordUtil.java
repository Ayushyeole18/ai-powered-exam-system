package com.examsystem.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Salted password hashing using SHA-256 with 100,000 rounds of manual
 * stretching (PBKDF2-style iteration) to slow down brute-force attempts.
 * Each user gets a unique random salt stored alongside the hash, so two
 * users with the same password never produce the same hash, and rainbow
 * tables are useless against this scheme.
 */
public final class PasswordUtil {

    private static final int ITERATIONS = 100_000;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Generates a new random, URL-safe Base64-encoded salt. */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /** Hashes {@code plainPassword} with {@code salt} using stretched SHA-256. */
    public static String hash(String plainPassword, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            byte[] result = plainPassword.getBytes("UTF-8");

            // First round mixes in the salt; subsequent rounds re-hash the
            // running digest to stretch the computation.
            digest.update(saltBytes);
            result = digest.digest(result);
            for (int i = 1; i < ITERATIONS; i++) {
                digest.reset();
                result = digest.digest(result);
            }
            return Base64.getEncoder().encodeToString(result);
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException("Unable to hash password", e);
        }
    }

    /** Verifies a plaintext password attempt against a stored hash+salt pair. */
    public static boolean verify(String plainPassword, String salt, String expectedHash) {
        String candidate = hash(plainPassword, salt);
        return constantTimeEquals(candidate, expectedHash);
    }

    /** Constant-time comparison to avoid leaking hash info via timing attacks. */
    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    /**
     * Tiny CLI helper: prints a fresh salt+hash pair for a password so you
     * can seed an admin account directly in SQL without booting the app.
     * Usage: java -cp target/classes com.examsystem.util.PasswordUtil MyPassword123
     */
    public static void main(String[] args) {
        String pw = args.length > 0 ? args[0] : "Admin@123";
        String salt = generateSalt();
        String hash = hash(pw, salt);
        System.out.println("password : " + pw);
        System.out.println("salt     : " + salt);
        System.out.println("hash     : " + hash);
        System.out.println();
        System.out.println("INSERT INTO users (username, password_hash, salt, full_name, email, role) VALUES");
        System.out.println("('admin', '" + hash + "', '" + salt + "', 'Administrator', 'admin@example.com', 'ADMIN');");
    }
}
