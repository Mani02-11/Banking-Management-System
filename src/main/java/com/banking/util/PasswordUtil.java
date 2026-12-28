package com.banking.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;

    private PasswordUtil() {}

    public static String newSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    public static String hashPin(String pin, String saltHex) {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(),
                HexFormat.of().parseHex(saltHex), ITERATIONS, KEY_LENGTH);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return HexFormat.of().formatHex(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to hash PIN", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verifyPin(String pin, String saltHex, String expectedHash) {
        byte[] actual = HexFormat.of().parseHex(hashPin(pin, saltHex));
        byte[] expected = HexFormat.of().parseHex(expectedHash);
        return java.security.MessageDigest.isEqual(actual, expected);
    }
}
