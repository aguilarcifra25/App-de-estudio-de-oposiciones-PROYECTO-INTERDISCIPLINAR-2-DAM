package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;
import com.salesianos.dam.oposiciones.dto.usuario.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioResponse;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioUpdateRequest;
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

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/usuarios/me")
    public ResponseEntity<UsuarioResponse> getUsuarioActivo(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.buscarPorEmail(authentication.getName()));
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> listar(
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(usuarioService.listar(activo));
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PutMapping("/usuarios/me")
    public ResponseEntity<UsuarioResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody PerfilUpdateRequest request) {
        return ResponseEntity.ok(
                usuarioService.actualizarPerfil(authentication.getName(), request)
        );
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
    }
}