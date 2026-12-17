package com.salesianos.dam.oposiciones.error;

public class UsuarioNoEncontradoException extends EntidadNoEncontradaException {

    public UsuarioNoEncontradoException(String email) {
        super("No existe el usuario con email " + email);
    }
}