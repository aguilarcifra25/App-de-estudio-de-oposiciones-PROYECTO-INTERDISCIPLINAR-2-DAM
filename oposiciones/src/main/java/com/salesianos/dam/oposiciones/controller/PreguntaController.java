package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.PreguntaResponse;
import com.salesianos.dam.oposiciones.service.PreguntaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/preguntas")
@RequiredArgsConstructor
public class PreguntaController {

    private static final String USUARIO_DEV = "admin@salesianos.edu";

    private final PreguntaService preguntaService;

    @PostMapping
    public ResponseEntity<PreguntaResponse> crear(@Valid @RequestBody CrearPreguntaRequest request,
                                                  @AuthenticationPrincipal UserDetails usuario) {

        String email = usuario != null ? usuario.getUsername() : USUARIO_DEV;
        PreguntaResponse creada = preguntaService.crear(request, email);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }
}