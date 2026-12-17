package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.dto.EtiquetaUpdateRequest;
import com.salesianos.dam.oposiciones.service.EtiquetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/etiquetas")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class EtiquetaController {

    private final EtiquetaService etiquetaService;

    @GetMapping
    public ResponseEntity<List<EtiquetaResponse>> listar(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(etiquetaService.listar(nombre));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EtiquetaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(etiquetaService.buscarPorId(id));
    }

    @PostMapping
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<EtiquetaResponse> crear(@Valid @RequestBody EtiquetaCreateRequest request) {
        EtiquetaResponse creada = etiquetaService.crear(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<EtiquetaResponse> editar(
            @PathVariable Long id,
            @Valid @RequestBody EtiquetaUpdateRequest request) {
        return ResponseEntity.ok(etiquetaService.editar(id, request));
    }

    @DeleteMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        etiquetaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}