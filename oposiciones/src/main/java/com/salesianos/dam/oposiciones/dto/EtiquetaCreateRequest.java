package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EtiquetaCreateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "El nombre no puede superar 40 caracteres")
        String nombre,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                message = "El color debe tener el formato #RRGGBB")
        String color   // opcional: @Pattern acepta null
) {}
