package com.salesianos.dam.oposiciones.dto.usuario;

import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.model.RespuestaUsuario;

import java.math.BigDecimal;
import java.util.List;

public record RespuestaUsuarioDto(
        Long id,
        Long preguntaId,
        List<Long> opcionesIds,
        Boolean acertada,
        BigDecimal puntos) {

    public static RespuestaUsuarioDto from(RespuestaUsuario r) {
        return new RespuestaUsuarioDto(
                r.getId(),
                r.getPregunta() != null
                        ? r.getPregunta().getId()
                        : null,
                r.getOpciones() != null
                        ? r.getOpciones().stream()
                        .map(Respuesta::getId)
                        .toList()
                        : List.of(),
                r.getAcertada(),
                r.getPuntos()
        );
    }
}