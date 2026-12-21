package com.salesianos.dam.oposiciones.dto.pregunta;

import com.salesianos.dam.oposiciones.model.Respuesta;

public record RespuestaResponse(
        Long id,
        String texto,
        boolean correcta,
        boolean activa
) {

    public static RespuestaResponse of(Respuesta respuesta) {
        return new RespuestaResponse(
                respuesta.getId(),
                respuesta.getTexto(),
                respuesta.isCorrecta(),
                respuesta.isActiva()
        );
    }
}