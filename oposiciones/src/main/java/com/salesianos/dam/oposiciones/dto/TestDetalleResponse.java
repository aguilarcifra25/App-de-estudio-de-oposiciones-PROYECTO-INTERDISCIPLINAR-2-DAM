package com.salesianos.dam.oposiciones.dto;

import java.util.List;

public record TestDetalleResponse(
        Long id,
        String nombre,
        String descripcion,
        List<String> etiquetas,
        List<PreguntaTestResponse> preguntas
) {
}
