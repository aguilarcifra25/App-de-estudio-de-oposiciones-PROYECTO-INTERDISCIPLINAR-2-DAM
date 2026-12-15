package com.salesianos.dam.oposiciones.error;

public class RespuestaNoEncontradaException extends EntidadNoEncontradaException {

    public RespuestaNoEncontradaException(Long preguntaId, Long respuestaId) {
        super("No existe la respuesta " + respuestaId + " en la pregunta " + preguntaId);
    }
}