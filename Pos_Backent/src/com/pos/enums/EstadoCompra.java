package com.pos.enums;

/**
 * Estados posibles de una compra.
 */
public enum EstadoCompra {
    ACTIVO("activo"),
    ANULADO("anulado");

    private final String valor;

    EstadoCompra(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static EstadoCompra fromString(String valor) {
        if (valor == null) return null;
        for (EstadoCompra e : values()) {
            if (e.valor.equalsIgnoreCase(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException("EstadoCompra no válido: " + valor);
    }
}