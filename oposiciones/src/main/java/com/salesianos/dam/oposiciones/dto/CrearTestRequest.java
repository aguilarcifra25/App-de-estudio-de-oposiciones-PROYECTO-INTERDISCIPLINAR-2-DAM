package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

public record CrearTestRequest(
        @NotBlank(message = "El nombre del test es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "El id del creador es obligatorio")
        Long creadorId,

        Set<Long> etiquetaIds,

        @NotEmpty(message = "El test debe incluir al menos una pregunta")
        @Valid
        List<PreguntaTestRequest> preguntas
) {
}