package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Pregunta;

import java.time.Instant;

public record PreguntaResumenResponse(
        Long id,
        String enunciado,
        boolean activa,
        Instant fechaCreacion,
        String creadorNombre,
        int numRespuestas
) {

    public static PreguntaResumenResponse of(Pregunta pregunta) {
        return new PreguntaResumenResponse(
                pregunta.getId(),
                pregunta.getEnunciado(),
                pregunta.isActiva(),
                pregunta.getFechaCreacion(),
                pregunta.getCreador().getNombre(),
                pregunta.getNumRespuestas()
        );
    }
}