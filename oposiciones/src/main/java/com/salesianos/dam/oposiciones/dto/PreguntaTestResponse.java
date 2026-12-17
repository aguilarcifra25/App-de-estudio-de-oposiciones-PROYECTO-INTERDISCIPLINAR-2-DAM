package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.PreguntaTest;

import java.math.BigDecimal;

public record PreguntaTestResponse(
        Long preguntaId,
        String enunciado,
        BigDecimal puntuacion,
        Integer orden
) {
    public static PreguntaTestResponse of(PreguntaTest pt) {
        return new PreguntaTestResponse(
                pt.getPregunta().getId(),
                pt.getPregunta().getEnunciado(),
                pt.getPuntuacion(),
                pt.getOrden()
        );
    }
}
