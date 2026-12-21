package com.salesianos.dam.oposiciones.error.realizacion;

import com.salesianos.dam.oposiciones.error.ConflictoException;

public class RealizacionYaEnviadaException
        extends ConflictoException {

    public RealizacionYaEnviadaException(String mensaje) {
        super(mensaje);
    }
}