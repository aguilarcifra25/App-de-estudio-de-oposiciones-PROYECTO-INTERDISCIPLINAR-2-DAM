package com.salesianos.dam.oposiciones.error.etiquetas;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class EtiquetaNoEncontradaException extends EntidadNoEncontradaException {
    public EtiquetaNoEncontradaException(String message) {
        super(message);
    }
}