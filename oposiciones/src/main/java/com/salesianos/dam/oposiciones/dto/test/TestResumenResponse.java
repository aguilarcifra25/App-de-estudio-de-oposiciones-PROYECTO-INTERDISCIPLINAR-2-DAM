package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.Test;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

public record TestResumenResponse(
        Long id,
        String nombre,
        String descripcion,
        boolean activo,
        boolean simulacro,
        Instant fechaCreacion,
        Set<String> etiquetas
) {
    public static TestResumenResponse of(Test test) {
        Set<String> nombresEtiquetas = test.getEtiquetas().stream()
                .map(Etiqueta::getNombre)
                .collect(Collectors.toSet());

        return new TestResumenResponse(
                test.getId(),
                test.getNombre(),
                test.getDescripcion(),
                test.isActivo(),
                test.isSimulacro(),
                test.getFechaCreacion(),
                nombresEtiquetas
        );
    }
}