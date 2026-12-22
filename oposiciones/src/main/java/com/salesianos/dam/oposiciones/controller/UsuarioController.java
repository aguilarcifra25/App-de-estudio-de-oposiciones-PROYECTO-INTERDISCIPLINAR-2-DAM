package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;
import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateResponse;
import com.salesianos.dam.oposiciones.dto.usuario.CambiarPasswordRequest;
import com.salesianos.dam.oposiciones.dto.usuario.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioResponse;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtAccessTokenService jwtAccessTokenService;

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> getAll(
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(usuarioService.listar(activo));
    }

    @GetMapping("/usuarios/me")
    public ResponseEntity<UsuarioResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.buscarPorEmail(authentication.getName()));
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> create(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.registrar(request));
    }

    @PutMapping("/usuarios/me")
    public ResponseEntity<PerfilUpdateResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody PerfilUpdateRequest request) {
        UsuarioResponse actualizado =
                usuarioService.actualizarPerfil(authentication.getName(), request);
        String role = authentication.getAuthorities().iterator().next().toString();
        String nuevoToken = jwtAccessTokenService.generateAccessToken(actualizado.email(), role);
        return ResponseEntity.ok(new PerfilUpdateResponse(actualizado, nuevoToken));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
    }
    @PatchMapping("/usuarios/me/password")
    public ResponseEntity<Void> cambiarPassword(
            Authentication authentication,
            @Valid @RequestBody CambiarPasswordRequest request) {
        usuarioService.cambiarPassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/me")
    public ResponseEntity<Void> eliminarMiCuenta(Authentication authentication) {
        usuarioService.eliminarMiCuenta(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

}