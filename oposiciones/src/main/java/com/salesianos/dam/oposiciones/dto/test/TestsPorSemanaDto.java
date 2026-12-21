package com.salesianos.dam.oposiciones.dto.test;

public record TestsPorSemanaDto(
        Integer anio,
        Integer semana,
        Long totalTests,
        Double notaMedia
) {}
