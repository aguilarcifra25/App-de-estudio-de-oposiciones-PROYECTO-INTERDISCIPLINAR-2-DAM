package com.salesianos.dam.oposiciones.dto.usuario;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record RespuestaUsuarioCreateRequest(
        @NotNull(message = "{respuesta.pregunta.notnull}")
        Long preguntaId,
        @NotEmpty(message = "{respuesta.opciones.notempty}")
        List<Long> opcionesIds ) {
}