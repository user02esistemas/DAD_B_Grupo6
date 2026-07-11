package com.pos.exception;

/**
 * Excepción para errores de validación (HTTP 422).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String mensaje) {
        super(mensaje);
    }
}