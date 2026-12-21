package com.salesianos.dam.oposiciones.dto.PreguntaTest;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PreguntaTestRequest(
        @NotNull(message = "El id de la pregunta es obligatorio")
        Long preguntaId,

        @NotNull(message = "La puntuación es obligatoria")
        @DecimalMin(value = "0.01", message = "La puntuación debe ser mayor que 0")
        BigDecimal puntuacion,

        @NotNull(message = "El orden es obligatorio")
        @Min(value = 1, message = "El orden debe empezar en 1")
        Integer orden
) {
}
