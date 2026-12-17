package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.RespuestaResponse;
import com.salesianos.dam.oposiciones.service.RespuestaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}