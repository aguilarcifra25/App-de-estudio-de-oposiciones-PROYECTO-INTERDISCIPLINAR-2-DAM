package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.CrearTestRequest;
import com.salesianos.dam.oposiciones.dto.PageResponse;
import com.salesianos.dam.oposiciones.dto.TestDetalleResponse;
import com.salesianos.dam.oposiciones.dto.TestResumenResponse;
import com.salesianos.dam.oposiciones.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    @GetMapping
    public PageResponse<TestResumenResponse> listarCatalogo(
            @RequestParam(required = false) Long etiquetaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return testService.listarCatalogo(etiquetaId, pageable);
    }

    @GetMapping("/{id}")
    public TestDetalleResponse obtenerDetalle(@PathVariable Long id) {
        return testService.obtenerDetalle(id);
    }

    @PostMapping
    public ResponseEntity<TestDetalleResponse> crearTest(@Valid @RequestBody CrearTestRequest request) {
        TestDetalleResponse creado = testService.crearTest(request);
        URI location = URI.create("/tests/" + creado.id());
        return ResponseEntity.created(location).body(creado);
    }
}