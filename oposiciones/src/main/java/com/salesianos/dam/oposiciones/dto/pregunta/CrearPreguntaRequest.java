package com.salesianos.dam.oposiciones.dto.pregunta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CrearPreguntaRequest(

        @NotBlank(message = "El enunciado es obligatorio")
        @Size(max = 1000, message = "El enunciado no puede superar los 1000 caracteres")
        String enunciado,

        @Size(max = 2000, message = "La explicación no puede superar los 2000 caracteres")
        String explicacion,

        @NotNull(message = "Las respuestas son obligatorias")
        @Size(min = 2, message = "Una pregunta debe tener al menos 2 respuestas")
        List<@Valid CrearRespuestaRequest> respuestas
) {
}