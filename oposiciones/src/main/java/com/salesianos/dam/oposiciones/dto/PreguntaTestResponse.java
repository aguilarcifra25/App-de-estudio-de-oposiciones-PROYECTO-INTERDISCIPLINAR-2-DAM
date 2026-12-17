package com.salesianos.dam.oposiciones.dto;

import java.math.BigDecimal;

public record PreguntaTestResponse(
        Long preguntaId,
        String enunciado,
        BigDecimal puntuacion,
        Integer orden
) {
}
