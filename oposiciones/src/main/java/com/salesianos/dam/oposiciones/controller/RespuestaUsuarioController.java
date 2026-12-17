package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioDto;
import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.service.RespuestaUsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class RespuestaUsuarioController {

    private final RespuestaUsuarioService respuestaUsuarioService;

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

    // PROVISIONAL: cuando esté el login, sustituir por el usuario autenticado
    private Long usuarioActualId() {
        return 1L;
    }
}