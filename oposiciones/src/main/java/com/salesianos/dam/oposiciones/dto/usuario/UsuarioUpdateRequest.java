package com.salesianos.dam.oposiciones.dto.usuario;

import com.salesianos.dam.oposiciones.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @NotBlank(message = "{usuario.nombre.obligatorio}")
        @Size(max = 100, message = "{usuario.nombre.tamano}")
        String nombre,

        @NotBlank(message = "{usuario.email.obligatorio}")
        @Email(message = "{usuario.email.formato}")
        @Size(max = 150, message = "{usuario.email.tamano}")
        String email,

        @NotNull(message = "{usuario.rol.obligatorio}")
        Rol rol,

        @NotNull(message = "{usuario.activo.obligatorio}")
        Boolean activo
) {
}