package com.salesianos.dam.oposiciones.dto.pregunta;

import com.salesianos.dam.oposiciones.dto.test.OpcionExamenDto;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Respuesta;

import java.math.BigDecimal;
import java.util.List;

public record PreguntaExamenDto(
        Long id,
        String enunciado,
        BigDecimal puntuacion,
        Integer orden,
        List<OpcionExamenDto> opciones) {

    public static PreguntaExamenDto from(PreguntaTest pt) {
        return new PreguntaExamenDto(
                pt.getPregunta().getId(),
                pt.getPregunta().getEnunciado(),
                pt.getPuntuacion(),
                pt.getOrden(),
                pt.getPregunta().getRespuestas().stream()
                        .filter(Respuesta::isActiva)
                        .map(OpcionExamenDto::from)
                        .toList());
    }
}
