package com.greet.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Small utility for hashing passwords with SHA-256.
 *
 * <p>The schema stores password hashes as 64-character lowercase hex strings
 * (see Part B of the implementation plan). This class produces exactly that
 * format so seeded users such as {@code admin}/{@code password123} authenticate
 * correctly.</p>
 *
 * <p><b>Note for production:</b> a plain SHA-256 hash is acceptable for a
 * training project, but real systems should use a salted, slow algorithm such
 * as BCrypt or Argon2.</p>
 */
public final class HashUtil {

    private HashUtil() {
        // utility class: prevent instantiation
    }

    /**
     * Hashes the given plain-text input using SHA-256.
     *
     * @param input the plain-text value (must not be {@code null})
     * @return a 64-character lowercase hexadecimal SHA-256 digest
     */
    public static String sha256(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input to hash must not be null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available on every JVM, so this is fatal.
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
