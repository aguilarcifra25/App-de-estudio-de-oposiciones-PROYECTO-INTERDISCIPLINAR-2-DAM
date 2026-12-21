package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.test.EvolucionNotaDto;
import com.salesianos.dam.oposiciones.dto.PageResponse;
import com.salesianos.dam.oposiciones.dto.test.RealizacionDetalleDto;
import com.salesianos.dam.oposiciones.dto.test.RealizacionDto;

import com.salesianos.dam.oposiciones.dto.pregunta.RepasoPreguntaDto;

import com.salesianos.dam.oposiciones.model.Estado;

import com.salesianos.dam.oposiciones.service.RealizacionService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class RealizacionController {

    private final RealizacionService realizacionService;
    private final UsuarioService usuarioService;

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

    @GetMapping("/realizaciones")
    public ResponseEntity<PageResponse<RealizacionDto>> listar(

            @RequestParam(required = false)
            Estado estado,

            @RequestParam(required = false)
            Long testId,

            @RequestParam(required = false)
            Instant desde,

            @RequestParam(required = false)
            Instant hasta,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        PageResponse<RealizacionDto> resultado =
                realizacionService.listar(
                        usuarioActualId(),
                        estado,
                        testId,
                        desde,
                        hasta,
                        page,
                        size
                );

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/realizaciones/{id}")
    public ResponseEntity<RealizacionDetalleDto> detalle(
            @PathVariable Long id
    ) {
        RealizacionDetalleDto resultado =
                realizacionService.detalle(id, usuarioActualId());

        return ResponseEntity.ok(resultado);
    }

    @DeleteMapping("/realizaciones/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        realizacionService.borrar(id, usuarioActualId());
        return ResponseEntity.noContent().build();
    }

    private Long usuarioActualId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return usuarioService.buscarPorEmail(email).id();
    }

    @GetMapping("/realizaciones/{id}/repaso")
    public ResponseEntity<List<RepasoPreguntaDto>> repasar(@PathVariable Long id) {
        return ResponseEntity.ok(realizacionService.repasar(id, usuarioActualId()));
    }
  
    @GetMapping("/estadisticas/evolucion")
    public ResponseEntity<List<EvolucionNotaDto>> evolucion() {
        return ResponseEntity.ok(
                realizacionService.evolucion(usuarioActualId())
        );
    }

}