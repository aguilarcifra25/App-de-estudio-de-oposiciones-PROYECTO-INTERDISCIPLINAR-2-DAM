package com.salesianos.dam.oposiciones.dto;

public record TestsPorSemanaDto(
        Integer anio,
        Integer semana,
        Long totalTests,
        Double notaMedia
) {}
