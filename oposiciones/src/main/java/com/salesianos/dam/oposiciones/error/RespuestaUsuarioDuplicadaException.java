package com.salesianos.dam.oposiciones.error;

public class RespuestaUsuarioDuplicadaException
        extends ConflictoException {

    public RespuestaUsuarioDuplicadaException(String mensaje) {
        super(mensaje);
    }
}