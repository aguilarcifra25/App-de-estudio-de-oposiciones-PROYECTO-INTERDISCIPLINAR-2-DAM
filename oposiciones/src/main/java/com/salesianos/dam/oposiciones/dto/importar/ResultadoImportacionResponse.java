package com.salesianos.dam.oposiciones.dto.importar;

import java.util.List;

public record ResultadoImportacionResponse(
        int total,
        int importadas,
        int rechazadas,
        List<RechazoImportacion> rechazos
) {
}