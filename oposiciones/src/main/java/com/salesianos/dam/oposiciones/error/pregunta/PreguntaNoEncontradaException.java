package com.salesianos.dam.oposiciones.error.pregunta;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class PreguntaNoEncontradaException extends EntidadNoEncontradaException {

    public PreguntaNoEncontradaException(Long id) {
        super("No existe la pregunta con id " + id);
    }
}