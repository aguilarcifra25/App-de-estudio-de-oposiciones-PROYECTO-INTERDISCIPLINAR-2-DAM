package com.salesianos.dam.oposiciones.error.realizacion;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class RespuestaNoEncontradaException extends EntidadNoEncontradaException {

    public RespuestaNoEncontradaException(Long preguntaId, Long respuestaId) {
        super("No existe la respuesta " + respuestaId + " en la pregunta " + preguntaId);
    }
}