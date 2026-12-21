package com.salesianos.dam.oposiciones.error.usuario;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class UsuarioNoEncontradoException extends EntidadNoEncontradaException {

    public UsuarioNoEncontradoException(String email) {
        super("No existe el usuario con email " + email);
    }
}