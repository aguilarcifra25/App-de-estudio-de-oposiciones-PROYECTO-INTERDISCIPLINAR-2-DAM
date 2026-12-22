package com.salesianos.dam.oposiciones.dto.test;

import jakarta.validation.constraints.*;

public record SimulacroCrearDto(
        @NotNull(message = "El id de la etieuqta es obligatorio")
        Long etiquetaId,
        @NotNull(message = "El número de preguntas es obligatorio")
        @Min(value = 1, message = "El número de preguntas debe ser al menos 1")
        @Max(value = 100, message = "El número máximo de preguntas por simulacro es 100")
        Integer numeroPreguntas
) {
}
