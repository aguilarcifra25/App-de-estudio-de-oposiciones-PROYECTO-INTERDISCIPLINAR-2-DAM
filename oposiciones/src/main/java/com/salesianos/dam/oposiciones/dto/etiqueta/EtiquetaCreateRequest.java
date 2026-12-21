package com.salesianos.dam.oposiciones.dto.etiqueta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EtiquetaCreateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "El nombre no puede superar 40 caracteres")
        String nombre,

        @Pattern(
                regexp = "^rgb\\(\\s*(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\s*,\\s*(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\s*,\\s*(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\s*\\)$",
                message = "El formato debe ser rgb(R, G, B) con valores entre 0 y 255"
        )
        String color   // opcional: @Pattern acepta null
) {}
