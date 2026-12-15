package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.service.EtiquetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/etiquetas")
@RequiredArgsConstructor
public class EtiquetaController {

    private final EtiquetaService etiquetaService;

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
}
