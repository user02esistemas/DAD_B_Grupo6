package com.pos.enums;

import java.util.Arrays;
import java.util.List;

/**
 * Métodos de pago aceptados en el sistema POS.
 */
public enum MetodoPago {
    EFECTIVO("efectivo"),
    TARJETA("tarjeta"),
    TRANSFERENCIA("transferencia"),
    YAPE("yape"),
    PLIN("plin");

    private final String valor;

    MetodoPago(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static MetodoPago fromString(String valor) {
        if (valor == null) return null;
        for (MetodoPago m : values()) {
            if (m.valor.equalsIgnoreCase(valor)) {
                return m;
            }
        }
        throw new IllegalArgumentException("MetodoPago no válido: " + valor);
    }

    public static List<String> getTodos() {
        return Arrays.stream(values()).map(MetodoPago::getValor).toList();
    }
}