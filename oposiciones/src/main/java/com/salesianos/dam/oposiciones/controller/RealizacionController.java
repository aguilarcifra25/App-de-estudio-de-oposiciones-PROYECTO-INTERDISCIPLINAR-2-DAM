package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.RealizacionDetalleDto;
import com.salesianos.dam.oposiciones.service.RealizacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RealizacionController {

    private final RealizacionService realizacionService;

    @PostMapping("/tests/{testId}/realizaciones")
    public ResponseEntity<RealizacionDetalleDto> crear(@PathVariable Long testId) {
        RealizacionDetalleDto detalle = realizacionService.crear(testId, usuarioActualId());
        return ResponseEntity.status(HttpStatus.CREATED).body(detalle);
    }

    // PROVISIONAL
    private Long usuarioActualId() {
        return 1L;
    }
}