package com.salesianos.dam.oposiciones.error.test;

import com.salesianos.dam.oposiciones.error.ConflictoException;

public class TestConflictoException extends ConflictoException {
    public TestConflictoException(String mensaje) {
        super(mensaje);
    }
}