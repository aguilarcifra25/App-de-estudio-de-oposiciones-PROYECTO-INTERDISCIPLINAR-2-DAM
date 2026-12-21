package com.salesianos.dam.oposiciones.dto.pregunta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPreguntaRequest(

        @NotBlank(message = "El enunciado es obligatorio")
        @Size(max = 1000, message = "El enunciado no puede superar los 1000 caracteres")
        String enunciado,

        @Size(max = 2000, message = "La explicación no puede superar los 2000 caracteres")
        String explicacion
) {
}