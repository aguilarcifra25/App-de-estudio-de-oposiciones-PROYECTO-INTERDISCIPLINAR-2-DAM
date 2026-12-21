package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.pregunta.ActualizarPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.PageResponse;
import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaResponse;
import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaResumenResponse;
import com.salesianos.dam.oposiciones.service.PreguntaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/preguntas")
@RequiredArgsConstructor
public class PreguntaController {

    private final PreguntaService preguntaService;

    @GetMapping
    public ResponseEntity<PageResponse<PreguntaResumenResponse>> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Boolean activa,
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(preguntaService.listar(texto, activa, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreguntaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(preguntaService.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PreguntaResponse> crear(@Valid @RequestBody CrearPreguntaRequest request,
                                                  @AuthenticationPrincipal UserDetails usuario) {

        PreguntaResponse creada = preguntaService.crear(request, usuario.getUsername());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PreguntaResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody ActualizarPreguntaRequest request) {
        return ResponseEntity.ok(preguntaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        preguntaService.borrar(id);
        return ResponseEntity.noContent().build();
    }
}