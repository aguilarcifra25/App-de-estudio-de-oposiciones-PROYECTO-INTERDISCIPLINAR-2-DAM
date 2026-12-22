package com.salesianos.dam.oposiciones.dto.usuario;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RespuestaUsuarioUpdateRequest(
        @NotEmpty(message = "{respuesta.opciones.notempty}")
        List<Long> opcionesIds
) {
}