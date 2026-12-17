package com.salesianos.dam.oposiciones.error;

public abstract class ReglaNegocioException extends RuntimeException {

    protected ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
