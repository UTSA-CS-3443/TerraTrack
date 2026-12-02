package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class Security {

    private static final int ITERATIONS = 10000; // Lower iteration count for simpler project performance
    private static final int SALT_LEN = 16;
    private static final int KEY_LEN = 256;

    private Security() {}

    /**
     * Hashes a password with a random salt.
     * Returns: "salt:hash"
     */
    public static String hash(String password) {
        byte[] salt = new byte[SALT_LEN];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derive(password, salt, ITERATIONS);

        return encode(salt) + ":" + encode(hash);
    }

    /**
     * Verifies an incoming password against a stored "salt:hash" string.
     */
    public static boolean verify(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(":");
            if (parts.length != 2) return false;

            byte[] salt = decode(parts[0]);
            byte[] expectedHash = decode(parts[1]);
            byte[] actualHash = derive(password, salt, ITERATIONS);

            return MessageDigest.isEqual(actualHash, expectedHash);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt, int iter) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iter, KEY_LEN);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Hashing error", e);
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] decode(String str) {
        return Base64.getDecoder().decode(str);
    }
}