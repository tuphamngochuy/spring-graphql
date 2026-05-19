package com.huy.graphql.common.security;

import com.huy.graphql.common.error.TechnicalError;
import com.huy.graphql.common.error.TechnicalErrorCode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class SecurityUtils {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int SALT_BYTES = 16;
    private static final String HASH_ALGORITHM = "SHA-256";

    private SecurityUtils() {
    }

    public static String generateSalt() {
        byte[] saltBytes = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            digest.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new TechnicalError(TechnicalErrorCode.HASH_ALGORITHM_MISSING, HASH_ALGORITHM + " not available", e);
        }
    }
}
