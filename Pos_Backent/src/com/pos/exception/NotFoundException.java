package com.pos.exception;

/**
 * Excepción para recursos no encontrados (HTTP 404).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String mensaje) {
        super(mensaje);
    }
}