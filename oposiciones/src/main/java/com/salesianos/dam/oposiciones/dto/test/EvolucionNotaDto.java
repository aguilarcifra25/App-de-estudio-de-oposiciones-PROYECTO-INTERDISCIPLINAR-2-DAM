package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.model.Realizacion;

import java.math.BigDecimal;
import java.time.Instant;

public record EvolucionNotaDto(
        String testNombre,
        Instant fechaEnvio,
        BigDecimal puntuacionObtenida,
        BigDecimal puntuacionMaxima
) {
    public static EvolucionNotaDto from(Realizacion r) {
        return new EvolucionNotaDto(
                r.getTest().getNombre(),
                r.getFechaEnvio(),
                r.getPuntuacionObtenida(),
                r.getPuntuacionMaxima()
        );
    }
}