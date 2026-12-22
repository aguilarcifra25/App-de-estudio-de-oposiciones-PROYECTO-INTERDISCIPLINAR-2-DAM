package com.salesianos.dam.oposiciones.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordRequest(
        @NotBlank(message = "{usuario.password.actual.obligatorio}")
        String passwordActual,

        @NotBlank(message = "{usuario.password.nueva.obligatorio}")
        @Size(min = 6, max = 100, message = "{usuario.password.tamano}")
        String passwordNueva
) {
}