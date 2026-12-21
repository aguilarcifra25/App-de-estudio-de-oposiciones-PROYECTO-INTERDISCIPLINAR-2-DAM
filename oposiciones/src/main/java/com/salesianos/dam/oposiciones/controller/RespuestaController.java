package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.pregunta.ActualizarRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.RespuestaResponse;
import com.salesianos.dam.oposiciones.service.RespuestaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/preguntas/{preguntaId}/respuestas")
@RequiredArgsConstructor
public class RespuestaController {

    private final RespuestaService respuestaService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RespuestaResponse>> listar(@PathVariable Long preguntaId) {
        return ResponseEntity.ok(respuestaService.listar(preguntaId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RespuestaResponse> crear(@PathVariable Long preguntaId,
                                                   @Valid @RequestBody CrearRespuestaRequest request) {

        RespuestaResponse creada = respuestaService.crear(preguntaId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{respuestaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RespuestaResponse> actualizar(@PathVariable Long preguntaId,
                                                        @PathVariable Long respuestaId,
                                                        @Valid @RequestBody ActualizarRespuestaRequest request) {
        return ResponseEntity.ok(respuestaService.actualizar(preguntaId, respuestaId, request));
    }

    @DeleteMapping("/{respuestaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> borrar(@PathVariable Long preguntaId, @PathVariable Long respuestaId) {
        respuestaService.borrar(preguntaId, respuestaId);
        return ResponseEntity.noContent().build();
    }
}