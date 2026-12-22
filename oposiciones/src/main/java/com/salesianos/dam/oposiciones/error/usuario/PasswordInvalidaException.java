package com.salesianos.dam.oposiciones.error.usuario;

import com.salesianos.dam.oposiciones.error.ReglaNegocioException;

public class PasswordInvalidaException extends ReglaNegocioException {
    public PasswordInvalidaException(String message) {
        super(message);
    }
}