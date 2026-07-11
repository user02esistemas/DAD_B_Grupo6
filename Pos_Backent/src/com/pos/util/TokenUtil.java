package com.pos.util;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilidad para generar tokens (CSRF, remember-me, etc.).
 */
public final class TokenUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private TokenUtil() {
    }

    public static String generarToken(int bytes) {
        byte[] buffer = new byte[bytes];
        RANDOM.nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }
}