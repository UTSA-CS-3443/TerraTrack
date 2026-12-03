package com.terratrack.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for securely hashing and verifying user passwords.
 */
public final class Security {

 // Number of PBKDF2 hashing iterations.
 private static final int ITER = 210000;

 // Prevents instantiation of the utility class.
 private Security() {}

 // Hashes a password using a randomly generated salt.
 public static String hash(String password) {
  byte[] salt = new byte[16];
  new SecureRandom().nextBytes(salt);

  return "pbkdf2:" + ITER + ":"
          + Base64.getEncoder().encodeToString(salt) + ":"
          + Base64.getEncoder().encodeToString(
          derive(password, salt, ITER));
 }

 // Derives a password hash using PBKDF2 with HMAC-SHA256.
 private static byte[] derive(String password, byte[] salt, int iter) {
  PBEKeySpec spec = new PBEKeySpec(
          password.toCharArray(), salt, iter, 256);

  try {
   return SecretKeyFactory
           .getInstance("PBKDF2WithHmacSHA256")
           .generateSecret(spec)
           .getEncoded();
  } catch (Exception e) {
   throw new IllegalStateException(e);
  } finally {
   spec.clearPassword();
  }
 }

 // Verifies a password against its stored encoded hash.
 public static boolean verify(String password, String encoded) {
  try {
   String[] p = encoded.split(":");

   if (p.length != 4 || !p[0].equals("pbkdf2")) {
    return false;
   }

   return MessageDigest.isEqual(
           derive(password,
                   Base64.getDecoder().decode(p[2]),
                   Integer.parseInt(p[1])),
           Base64.getDecoder().decode(p[3]));

  } catch (Exception e) {
   return false;
  }
 }
}