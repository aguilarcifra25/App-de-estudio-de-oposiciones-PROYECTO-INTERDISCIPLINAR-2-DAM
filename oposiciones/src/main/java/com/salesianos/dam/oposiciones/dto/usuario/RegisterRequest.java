package com.salesianos.dam.oposiciones.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "{usuario.nombre.obligatorio}")
        @Size(max = 100, message = "{usuario.nombre.tamano}")
        String nombre,

        @NotBlank(message = "{usuario.email.obligatorio}")
        @Email(message = "{usuario.email.formato}")
        @Size(max = 150, message = "{usuario.email.tamano}")
        String email,

        @NotBlank(message = "{usuario.password.obligatorio}")
        @Size(min = 6, max = 100, message = "{usuario.password.tamano}")
        String password
) {
}