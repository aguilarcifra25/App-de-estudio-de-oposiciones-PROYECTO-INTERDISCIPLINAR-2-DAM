package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.model.Test;

public record TestResumenDto(Long id, String nombre) {
    public static TestResumenDto from(Test test) {
        return new TestResumenDto(test.getId(), test.getNombre());
    }
}
