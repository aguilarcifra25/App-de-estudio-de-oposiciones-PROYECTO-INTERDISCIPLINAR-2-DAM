package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record TestResponse(
        Long id,
        String nombre,
        String descripcion,
        String creadorEmail,
        Set<EtiquetaDto> etiquetas,
        List<PreguntaTestDto> preguntas
) {
    public record EtiquetaDto(Long id, String nombre, String color) {
        public static EtiquetaDto of(Etiqueta e) {
            return new EtiquetaDto(e.getId(), e.getNombre(), e.getColor());
        }
    }

    public record PreguntaTestDto(Long preguntaId, String enunciado, BigDecimal puntuacion, Integer orden) {
        public static PreguntaTestDto of(PreguntaTest pt) {
            return new PreguntaTestDto(
                    pt.getPregunta().getId(),
                    pt.getPregunta().getEnunciado(),
                    pt.getPuntuacion(),
                    pt.getOrden()
            );
        }
    }

    public static TestResponse of(Test test) {
        Set<EtiquetaDto> etiquetasDto = test.getEtiquetas() == null
                ? Set.of()
                : test.getEtiquetas().stream().map(EtiquetaDto::of).collect(Collectors.toSet());

        List<PreguntaTestDto> preguntasDto = test.getPreguntas() == null
                ? List.of()
                : test.getPreguntas().stream()
                .sorted(Comparator.comparing(PreguntaTest::getOrden))
                .map(PreguntaTestDto::of)
                .toList();

        return new TestResponse(
                test.getId(),
                test.getNombre(),
                test.getDescripcion(),
                test.getCreador().getEmail(),
                etiquetasDto,
                preguntasDto
        );
    }
}