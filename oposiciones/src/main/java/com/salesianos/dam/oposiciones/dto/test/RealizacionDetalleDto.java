package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaExamenDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Realizacion;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RealizacionDetalleDto(
        Long id,
        TestResumenDto test,
        Estado estado,
        Instant fechaInicio,
        Instant fechaEnvio,
        BigDecimal puntuacionObtenida,
        BigDecimal puntuacionMaxima,
        List<PreguntaExamenDto> preguntas) {

    public static RealizacionDetalleDto from(
            Realizacion r,
            List<PreguntaTest> preguntas
    ) {
        return new RealizacionDetalleDto(
                r.getId(),
                r.getTest() != null
                        ? TestResumenDto.from(r.getTest())
                        : null,
                r.getEstado(),
                r.getFechaInicio(),
                r.getFechaEnvio(),
                r.getPuntuacionObtenida(),
                r.getPuntuacionMaxima(),
                preguntas != null
                        ? preguntas.stream()
                        .map(PreguntaExamenDto::from)
                        .toList()
                        : List.of()
        );
    }
}