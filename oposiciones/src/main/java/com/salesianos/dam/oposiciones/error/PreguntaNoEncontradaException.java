package com.salesianos.dam.oposiciones.error;

public class PreguntaNoEncontradaException extends EntidadNoEncontradaException {

    public PreguntaNoEncontradaException(Long id) {
        super("No existe la pregunta con id " + id);
    }
}