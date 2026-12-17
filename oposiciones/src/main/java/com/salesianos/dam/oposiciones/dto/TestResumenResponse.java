package com.salesianos.dam.oposiciones.dto;

import java.util.List;

public record TestResumenResponse(
        Long id,
        String nombre,
        String descripcion,
        List<String> etiquetas
) {
}
