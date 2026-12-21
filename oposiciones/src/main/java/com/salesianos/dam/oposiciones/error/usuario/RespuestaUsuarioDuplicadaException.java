package com.salesianos.dam.oposiciones.error.usuario;

import com.salesianos.dam.oposiciones.error.ConflictoException;

public class RespuestaUsuarioDuplicadaException
        extends ConflictoException {

    public RespuestaUsuarioDuplicadaException(String mensaje) {
        super(mensaje);
    }
}