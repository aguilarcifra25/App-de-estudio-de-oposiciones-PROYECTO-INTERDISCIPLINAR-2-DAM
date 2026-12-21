package com.salesianos.dam.oposiciones.dto.pregunta;

import com.salesianos.dam.oposiciones.dto.RespuestaResponse;
import com.salesianos.dam.oposiciones.model.Pregunta;

import java.time.Instant;
import java.util.List;

public record PreguntaResponse(
        Long id,
        String enunciado,
        String explicacion,
        boolean activa,
        Instant fechaCreacion,
        String creadorNombre,
        List<RespuestaResponse> respuestas
) {

    public static PreguntaResponse of(Pregunta pregunta) {
        return new PreguntaResponse(
                pregunta.getId(),
                pregunta.getEnunciado(),
                pregunta.getExplicacion(),
                pregunta.isActiva(),
                pregunta.getFechaCreacion(),
                pregunta.getCreador().getNombre(),
                pregunta.getRespuestas().stream().map(RespuestaResponse::of).toList()
        );
    }
}