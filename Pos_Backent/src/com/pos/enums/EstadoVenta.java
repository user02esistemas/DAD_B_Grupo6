package com.pos.enums;

/**
 * Estados posibles de una venta.
 */
public enum EstadoVenta {
    PENDIENTE("pendiente"),
    COMPLETADA("completada"),
    ANULADA("anulada");

    private final String valor;

    EstadoVenta(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static EstadoVenta fromString(String valor) {
        if (valor == null) return null;
        for (EstadoVenta e : values()) {
            if (e.valor.equalsIgnoreCase(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException("EstadoVenta no válido: " + valor);
    }
}