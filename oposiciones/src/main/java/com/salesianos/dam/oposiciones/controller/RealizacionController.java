package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.RealizacionDetalleDto;
import com.salesianos.dam.oposiciones.dto.RealizacionDto;
import com.salesianos.dam.oposiciones.service.RealizacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RealizacionController {

    private final RealizacionService realizacionService;

    @PostMapping("/tests/{testId}/realizaciones")
    public ResponseEntity<RealizacionDetalleDto> crear(
            @PathVariable Long testId
    ) {
        RealizacionDetalleDto detalle =
                realizacionService.crear(testId, usuarioActualId());

        return ResponseEntity.status(HttpStatus.CREATED).body(detalle);
    }

    @PutMapping("/realizaciones/{id}/envio")
    public ResponseEntity<RealizacionDto> enviar(
            @PathVariable Long id
    ) {
        RealizacionDto resultado =
                realizacionService.enviar(id, usuarioActualId());

        return ResponseEntity.ok(resultado);
    }

    @DeleteMapping("/realizaciones/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        realizacionService.borrar(id, usuarioActualId());
        return ResponseEntity.noContent().build();
    }

    // PROVISIONAL
    private Long usuarioActualId() {
        return 1L;
    }
}