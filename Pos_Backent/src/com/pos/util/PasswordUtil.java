package com.pos.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilidad para hash y verificación de contraseñas con BCrypt.
 * Compatible con los hashes generados en PHP (cost=10).
 */
public final class PasswordUtil {

    private static final int COST = 10;

    private PasswordUtil() {
    }

    public static String hash(String passwordPlano) {
        if (passwordPlano == null || passwordPlano.isEmpty()) {
            throw new IllegalArgumentException("El password no puede ser nulo o vacío");
        }
        return BCrypt.hashpw(passwordPlano, BCrypt.gensalt(COST));
    }

    public static boolean verificar(String passwordPlano, String hashAlmacenado) {
        if (passwordPlano == null || hashAlmacenado == null || hashAlmacenado.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(passwordPlano, hashAlmacenado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}