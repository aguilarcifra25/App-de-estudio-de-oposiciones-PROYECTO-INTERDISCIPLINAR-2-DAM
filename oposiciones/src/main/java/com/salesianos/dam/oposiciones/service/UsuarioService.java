package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.usuario.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioResponse;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con el email '" + emailNormalizado + "'"
            );
        }

        Usuario nuevoUsuario = Usuario.builder()
                .nombre(request.nombre().trim())
                .email(emailNormalizado)
                .password(passwordEncoder.encode(request.password()))
                .rol(Rol.USER)
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(nuevoUsuario);
        return UsuarioResponse.fromEntity(guardado);
    }
}