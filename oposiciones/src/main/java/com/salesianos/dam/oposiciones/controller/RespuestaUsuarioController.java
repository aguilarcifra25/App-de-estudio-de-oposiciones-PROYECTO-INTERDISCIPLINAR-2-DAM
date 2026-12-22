package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioDto;
import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.service.RespuestaUsuarioService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RespuestaUsuarioController {

    private final RespuestaUsuarioService respuestaUsuarioService;
    private final UsuarioService usuarioService;

    @PostMapping("/realizaciones/{realizacionId}/respuestas")
    public ResponseEntity<RespuestaUsuarioDto> crear(
            @PathVariable Long realizacionId,
            @Valid @RequestBody RespuestaUsuarioCreateRequest request) {
        RespuestaUsuarioDto creada = respuestaUsuarioService.crear(realizacionId, usuarioActualId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/realizaciones/{realizacionId}/respuestas/{preguntaId}")
    public ResponseEntity<RespuestaUsuarioDto> actualizar(
            @PathVariable Long realizacionId,
            @PathVariable Long preguntaId,
            @Valid @RequestBody RespuestaUsuarioUpdateRequest request
    ) {
        RespuestaUsuarioDto actualizada = respuestaUsuarioService.actualizar(
                realizacionId,
                usuarioActualId(),
                preguntaId,
                request
        );

        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/realizaciones/{realizacionId}/respuestas/{preguntaId}")
    public ResponseEntity<Void> borrar(
            @PathVariable Long realizacionId,
            @PathVariable Long preguntaId
    ) {
        respuestaUsuarioService.borrar(
                realizacionId,
                usuarioActualId(),
                preguntaId
        );

        return ResponseEntity.noContent().build();
    }

    private Long usuarioActualId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return usuarioService.buscarPorEmail(email).id();
    }

    @GetMapping("/realizaciones/{realizacionId}/respuestas")
    public ResponseEntity<List<RespuestaUsuarioDto>> listar(
            @PathVariable Long realizacionId
    ) {
        List<RespuestaUsuarioDto> respuestas =
                respuestaUsuarioService.listar(
                        realizacionId,
                        usuarioActualId()
                );

        return ResponseEntity.ok(respuestas);
    }

}