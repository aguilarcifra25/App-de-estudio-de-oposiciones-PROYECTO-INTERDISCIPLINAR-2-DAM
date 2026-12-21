package com.salesianos.dam.oposiciones.error;

public class UsuarioIdNoEncontradoException
        extends EntidadNoEncontradaException {

    public UsuarioIdNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}