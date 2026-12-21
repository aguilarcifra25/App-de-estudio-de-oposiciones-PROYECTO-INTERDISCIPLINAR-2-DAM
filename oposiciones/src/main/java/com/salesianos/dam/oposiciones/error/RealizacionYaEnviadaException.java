package com.salesianos.dam.oposiciones.error;

public class RealizacionYaEnviadaException
        extends ConflictoException {

    public RealizacionYaEnviadaException(String mensaje) {
        super(mensaje);
    }
}