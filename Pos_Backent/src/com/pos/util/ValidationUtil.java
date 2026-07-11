package com.pos.util;

import com.pos.exception.ValidationException;
import java.util.regex.Pattern;

/**
 * Validadores comunes (DNI, RUC, email, teléfono).
 */
public final class ValidationUtil {

    private static final Pattern DNI = Pattern.compile("^[0-9]{8}$");
    private static final Pattern RUC = Pattern.compile("^[0-9]{11}$");
    private static final Pattern TELEFONO = Pattern.compile("^9[0-9]{8}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static boolean esDniValido(String s) {
        return s != null && DNI.matcher(s).matches();
    }

    public static boolean esRucValido(String s) {
        return s != null && RUC.matcher(s).matches();
    }

    public static boolean esDocumentoValido(String s) {
        return esDniValido(s) || esRucValido(s);
    }

    public static boolean esTelefonoValido(String s) {
        return s != null && TELEFONO.matcher(s).matches();
    }

    public static boolean esEmailValido(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    public static String requireNonEmpty(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidationException("El campo '" + nombreCampo + "' es obligatorio");
        }
        return valor.trim();
    }

    public static void requireDocumento(String s) {
        if (s != null && !s.isEmpty() && !esDocumentoValido(s)) {
            throw new ValidationException("El documento debe tener 8 dígitos (DNI) o 11 dígitos (RUC)");
        }
    }

    public static void requireTelefono(String s) {
        if (s != null && !s.isEmpty() && !esTelefonoValido(s)) {
            throw new ValidationException("El teléfono debe tener 9 dígitos y empezar con 9");
        }
    }

    public static void requireEmail(String s) {
        if (s == null || s.trim().isEmpty()) {
            throw new ValidationException("El correo electrónico es obligatorio");
        }
        if (!esEmailValido(s)) {
            throw new ValidationException("Ingrese un correo electrónico válido");
        }
    }
}