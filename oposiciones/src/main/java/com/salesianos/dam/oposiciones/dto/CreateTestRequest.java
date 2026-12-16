package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record CreateTestRequest(
        @NotBlank(message = "El nombre del test es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        Set<Long> etiquetaIds,

        @Valid
        List<LineaPreguntaRequest> preguntas
) {
    public record LineaPreguntaRequest(
            @NotNull(message = "El id de la pregunta es obligatorio")
            Long preguntaId,

            @NotNull(message = "La puntuación es obligatoria")
            @DecimalMin(value = "0.01", message = "La puntuación debe ser mayor que 0")
            BigDecimal puntuacion,

            @NotNull(message = "El orden es obligatorio")
            @Min(value = 1, message = "El orden debe empezar en 1")
            Integer orden
    ) {}
}