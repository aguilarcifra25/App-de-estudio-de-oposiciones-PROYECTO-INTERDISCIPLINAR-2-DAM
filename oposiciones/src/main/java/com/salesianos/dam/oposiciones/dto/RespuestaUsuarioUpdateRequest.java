package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RespuestaUsuarioUpdateRequest(
        @NotEmpty(message = "Tienes que marcar al menos una opción")
        List<Long> opcionesIds
) {
}