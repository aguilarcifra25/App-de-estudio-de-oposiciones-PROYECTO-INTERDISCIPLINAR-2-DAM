package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaFalladaResponse;
import com.salesianos.dam.oposiciones.service.EstadisticaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticaController {

    private final EstadisticaService estadisticaService;

    @GetMapping("/falladas")
    public ResponseEntity<List<PreguntaFalladaResponse>> preguntasMasFalladas(
            @RequestParam(defaultValue = "10") int limite,
            @AuthenticationPrincipal UserDetails usuario) {

        return ResponseEntity.ok(estadisticaService.preguntasMasFalladas(usuario.getUsername(), limite));
    }
}