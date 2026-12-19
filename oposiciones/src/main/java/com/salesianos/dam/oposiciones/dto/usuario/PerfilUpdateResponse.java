package com.salesianos.dam.oposiciones.dto.usuario;

public record PerfilUpdateResponse(
        UsuarioResponse usuario,
        String token
) {}
