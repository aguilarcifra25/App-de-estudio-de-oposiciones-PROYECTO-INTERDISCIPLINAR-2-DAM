package com.salesianos.dam.oposiciones.dto.PreguntaTest;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PreguntaTestCreateRequest(
        @NotNull(message = "El id de la pregunta es obligatorio")
        Long preguntaId,

        @NotNull(message = "La puntuación es obligatoria")
        @DecimalMin(value = "0.0", inclusive = false, message = "La puntuación debe ser mayor que 0")
        @Digits(integer = 3, fraction = 2, message = "La puntuación debe tener como máximo 5 cifras y 2 decimales")
        BigDecimal puntuacion,

        @NotNull(message = "El orden es obligatorio")
        @Min(value = 1, message = "El orden debe ser 1 o más")
        Integer orden
) {
}