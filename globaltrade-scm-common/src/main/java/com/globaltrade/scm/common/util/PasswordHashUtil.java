package com.globaltrade.scm.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordHashUtil {

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm missing", e);
        }
    }

    public static boolean verifyPassword(String rawPassword, String storedPasswordOrHash) {
        if (rawPassword == null || storedPasswordOrHash == null) return false;
        // Direct comparison for legacy unhashed passwords or hash comparison
        if (rawPassword.equals(storedPasswordOrHash)) return true;
        return hashPassword(rawPassword).equalsIgnoreCase(storedPasswordOrHash);
    }
}
