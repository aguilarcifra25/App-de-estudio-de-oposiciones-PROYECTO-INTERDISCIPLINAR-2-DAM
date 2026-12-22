package com.salesianos.dam.oposiciones.dto.pregunta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarRespuestaRequest(

        @NotBlank(message = "El texto de la respuesta es obligatorio")
        @Size(max = 500, message = "El texto de la respuesta no puede superar los 500 caracteres")
        String texto,

        boolean correcta
) {
}