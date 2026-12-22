package com.salesianos.dam.oposiciones.dto.PreguntaTest;

import com.salesianos.dam.oposiciones.model.PreguntaTest;

import java.math.BigDecimal;

public record PreguntaTestResponse(
        Long id,
        Long preguntaId,
        String enunciado,
        BigDecimal puntuacion,
        Integer orden,
        boolean activa
) {
    public static PreguntaTestResponse of(PreguntaTest pt) {
        return new PreguntaTestResponse(
                pt.getId(),
                pt.getPregunta().getId(),
                pt.getPregunta().getEnunciado(),
                pt.getPuntuacion(),
                pt.getOrden(),
                pt.getPregunta().isActiva()
        );
    }
}