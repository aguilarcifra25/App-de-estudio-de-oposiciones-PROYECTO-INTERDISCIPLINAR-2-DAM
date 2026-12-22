package com.salesianos.dam.oposiciones.dto.etiqueta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EtiquetaUpdateRequest(
        @NotBlank(message = "{etiqueta.nombre.obligatorio}")
        @Size(max = 40, message = "{etiqueta.nombre.tamano}")
        String nombre,

        @Pattern(
                regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" +
                        "\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$",
                message = "{etiqueta.color.formato}"
        )
        String color
) {
}