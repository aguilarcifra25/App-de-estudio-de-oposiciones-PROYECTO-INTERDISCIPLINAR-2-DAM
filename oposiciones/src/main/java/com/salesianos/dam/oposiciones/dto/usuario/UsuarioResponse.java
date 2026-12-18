package com.salesianos.dam.oposiciones.dto.usuario;

import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;

import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        boolean activo,
        Instant fechaAlta
) {
    public static UsuarioResponse fromEntity(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getFechaAlta()
        );
    }
}