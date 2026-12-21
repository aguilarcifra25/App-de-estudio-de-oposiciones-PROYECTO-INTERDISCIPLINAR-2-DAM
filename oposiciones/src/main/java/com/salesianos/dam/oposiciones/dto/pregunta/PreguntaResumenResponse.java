package com.salesianos.dam.oposiciones.dto.pregunta;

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
        String creadorNombre = pregunta.getCreador() != null
                ? pregunta.getCreador().getNombre()
                : "Usuario eliminado";

        return new PreguntaResumenResponse(
                pregunta.getId(),
                pregunta.getEnunciado(),
                pregunta.isActiva(),
                pregunta.getFechaCreacion(),
                creadorNombre,
                pregunta.getNumRespuestas()
        );
    }
}