package com.salesianos.dam.oposiciones.dto.pregunta;

import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Respuesta;

import java.util.List;

public record RepasoPreguntaDto(
        Long id,
        String enunciado,
        String explicacion,
        List<Opcion> opciones
) {
    public record Opcion(
            Long id,
            String texto,
            boolean correcta
    ) {
    }

    public static RepasoPreguntaDto from(Pregunta pregunta) {
        return new RepasoPreguntaDto(
                pregunta.getId(),
                pregunta.getEnunciado(),
                pregunta.getExplicacion(),
                pregunta.getRespuestas().stream()
                        .filter(Respuesta::isActiva)
                        .map(r -> new Opcion(
                                r.getId(),
                                r.getTexto(),
                                r.isCorrecta()
                        ))
                        .toList()
        );
    }
}