package com.salesianos.dam.oposiciones.error;

public abstract class ConflictoException extends RuntimeException {

    protected ConflictoException(String mensaje) {
        super(mensaje);
    }
}