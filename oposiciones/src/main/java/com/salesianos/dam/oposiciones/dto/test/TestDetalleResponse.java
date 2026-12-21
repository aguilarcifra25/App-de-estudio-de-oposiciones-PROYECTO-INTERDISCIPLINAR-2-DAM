package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.dto.PreguntaTest.PreguntaTestResponse;
import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Test;

import java.util.Comparator;
import java.util.List;

public record TestDetalleResponse(
        Long id,
        String nombre,
        String descripcion,
        boolean simulacro,
        List<String> etiquetas,
        List<PreguntaTestResponse> preguntas
) {
    public static TestDetalleResponse of(Test test) {
        List<String> nombresEtiquetas = test.getEtiquetas().stream()
                .map(Etiqueta::getNombre)
                .sorted()
                .toList();

        List<PreguntaTestResponse> listaPreguntas = test.getPreguntas().stream()
                .sorted(Comparator.comparing(PreguntaTest::getOrden))
                .map(PreguntaTestResponse::of)
                .toList();

        return new TestDetalleResponse(
                test.getId(),
                test.getNombre(),
                test.getDescripcion(),
                test.isSimulacro(),
                nombresEtiquetas,
                listaPreguntas
        );
    }
}
