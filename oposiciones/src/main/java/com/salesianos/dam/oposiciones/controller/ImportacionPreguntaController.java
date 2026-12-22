package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.importar.ResultadoImportacionResponse;
import com.salesianos.dam.oposiciones.service.ImportacionPreguntaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/preguntas")
@RequiredArgsConstructor
public class ImportacionPreguntaController {

    private final ImportacionPreguntaService importacionPreguntaService;

    @PostMapping(path = "/importacion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResultadoImportacionResponse> importar(
            @RequestParam("fichero") MultipartFile fichero,
            @AuthenticationPrincipal UserDetails usuario) {

        return ResponseEntity.ok(importacionPreguntaService.importar(fichero, usuario.getUsername()));
    }
}