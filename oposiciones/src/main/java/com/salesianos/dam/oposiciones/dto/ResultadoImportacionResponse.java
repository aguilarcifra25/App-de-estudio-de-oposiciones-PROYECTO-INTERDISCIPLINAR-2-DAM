package com.salesianos.dam.oposiciones.dto;

import java.util.List;

public record ResultadoImportacionResponse(
        int total,
        int importadas,
        int rechazadas,
        List<RechazoImportacion> rechazos
) {
}