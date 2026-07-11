package com.pos.enums;

/**
 * Estado activo/inactivo genérico para entidades (categorías, productos, etc).
 */
public enum Estado {
    ACTIVO(1),
    INACTIVO(0);

    private final int valor;

    Estado(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    public boolean asBoolean() {
        return valor == 1;
    }

    public static Estado fromBoolean(Boolean b) {
        return Boolean.TRUE.equals(b) ? ACTIVO : INACTIVO;
    }
}