package com.salesianos.dam.oposiciones.dto.test;

import jakarta.validation.constraints.*;

import java.util.Set;

public record TestUpdateRequest(
        @NotBlank(message = "El nombre del test es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
        String descripcion,

        Set<Long> etiquetaIds
        ) {
}
