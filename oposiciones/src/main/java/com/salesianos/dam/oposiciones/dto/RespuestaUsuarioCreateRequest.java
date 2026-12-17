package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record RespuestaUsuarioCreateRequest(
        @NotNull(message = "La pregunta es obligatoria") Long preguntaId,
        @NotEmpty(message = "Tienes que marcar al menos una opción") List<Long> opcionesIds) {
}