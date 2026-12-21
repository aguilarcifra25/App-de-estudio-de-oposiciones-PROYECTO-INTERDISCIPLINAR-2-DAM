package com.salesianos.dam.oposiciones.error.usuario;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class RespuestaUsuarioNoEncontradaException
        extends EntidadNoEncontradaException {

    public RespuestaUsuarioNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}