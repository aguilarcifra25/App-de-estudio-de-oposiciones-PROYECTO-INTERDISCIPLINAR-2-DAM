package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioDto;
import com.salesianos.dam.oposiciones.service.RespuestaUsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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

    // PROVISIONAL: cuando esté el login, sustituir por el usuario autenticado
    private Long usuarioActualId() {
        return 1L;
    }
}