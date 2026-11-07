package com.prepai.util;

import com.prepai.config.AppConfig;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

public class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_BYTES = 16;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int MIN_ITERATIONS = 1;
    private static final int MAX_ITERATIONS = 2000000;

    private final int iterations;
    private final SecureRandom secureRandom;

    public PasswordHasher() {
        this(AppConfig.PBKDF2_ITERATIONS);
    }

    public PasswordHasher(int iterations) {
        if (iterations < MIN_ITERATIONS || iterations > MAX_ITERATIONS) {
            throw new IllegalArgumentException("Iterations must be between " + MIN_ITERATIONS + " and " + MAX_ITERATIONS);
        }
        this.iterations = iterations;
        this.secureRandom = new SecureRandom();
    }

    public String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] hash = computeHash(password.toCharArray(), salt, this.iterations);

        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashBase64 = Base64.getEncoder().encodeToString(hash);
        return "pbkdf2$" + this.iterations + "$" + saltBase64 + "$" + hashBase64;
    }

    public boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        try {
            String[] parts = storedHash.split("\\$");
            if (parts.length != 4) {
                return false;
            }
            if (!"pbkdf2".equals(parts[0])) {
                return false;
            }
            int storedIterations = Integer.parseInt(parts[1]);
            if (storedIterations < MIN_ITERATIONS || storedIterations > MAX_ITERATIONS) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_BYTES || expectedHash.length != (KEY_LENGTH_BITS / 8)) {
                return false;
            }

            byte[] computedHash = computeHash(password.toCharArray(), salt, storedIterations);
            return MessageDigest.isEqual(computedHash, expectedHash);
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] computeHash(char[] passwordChars, byte[] salt, int iter) {
        try {
            PBEKeySpec spec = new PBEKeySpec(passwordChars, salt, iter, KEY_LENGTH_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Crypto error computing PBKDF2 hash", e);
        }
    }
}

