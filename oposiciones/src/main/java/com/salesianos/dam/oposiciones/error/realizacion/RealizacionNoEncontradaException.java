package com.salesianos.dam.oposiciones.error.realizacion;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class RealizacionNoEncontradaException
        extends EntidadNoEncontradaException {

    public RealizacionNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}