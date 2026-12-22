package com.salesianos.dam.oposiciones.error.usuario;

import com.salesianos.dam.oposiciones.error.ConflictoException;

public class EmailDuplicadoException extends ConflictoException {
    public EmailDuplicadoException(String message) {
        super(message);
    }
}