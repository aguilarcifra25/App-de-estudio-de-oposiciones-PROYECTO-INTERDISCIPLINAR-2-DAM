package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Realizacion;

import java.math.BigDecimal;
import java.time.Instant;

public record RealizacionDto(
        Long id,
        TestResumenDto test,
        Estado estado,
        Instant fechaInicio,
        Instant fechaEnvio,
        BigDecimal puntuacionObtenida,
        BigDecimal puntuacionMaxima) {

    public static RealizacionDto from(Realizacion r) {
        return new RealizacionDto(
                r.getId(),
                r.getTest() != null
                        ? TestResumenDto.from(r.getTest())
                        : null,
                r.getEstado(),
                r.getFechaInicio(),
                r.getFechaEnvio(),
                r.getPuntuacionObtenida(),
                r.getPuntuacionMaxima()
        );
    }
}
