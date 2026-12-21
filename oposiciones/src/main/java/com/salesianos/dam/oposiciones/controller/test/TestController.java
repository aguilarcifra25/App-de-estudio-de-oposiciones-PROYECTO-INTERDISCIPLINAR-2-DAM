package com.salesianos.dam.oposiciones.controller.test;

import com.salesianos.dam.oposiciones.dto.*;
import com.salesianos.dam.oposiciones.dto.PreguntaTest.PreguntaTestActualizarDto;
import com.salesianos.dam.oposiciones.dto.PreguntaTest.PreguntaTestCreateRequest;
import com.salesianos.dam.oposiciones.dto.PreguntaTest.PreguntaTestResponse;
import com.salesianos.dam.oposiciones.dto.test.*;
import com.salesianos.dam.oposiciones.service.TestService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;
    private final UsuarioService usuarioService;

    @GetMapping
    public PageResponse<TestResumenResponse> listarCatalogo(
            @RequestParam(required = false) Long etiquetaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return testService.listarCatalogo(etiquetaId, usuarioActualId(), pageable);
    }

    @GetMapping("/{id}")
    public TestDetalleResponse obtenerDetalle(@PathVariable Long id) {
        return testService.obtenerDetalle(id, usuarioActualId());
    }

    @PostMapping
    public ResponseEntity<TestResponse> crearTest(@Valid @RequestBody CreateTestRequest request) {
        TestResponse creado = testService.crearTest(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();

        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TestResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TestUpdateRequest request
    ) {
        return ResponseEntity.ok(testService.update(id, request));
    }

    @PostMapping("/{id}/preguntas")
    public ResponseEntity<PreguntaTestResponse> añadirPregunta(
            @PathVariable Long id,
            @Valid @RequestBody PreguntaTestCreateRequest request
    ) {
        PreguntaTestResponse creada = testService.añadirPregunta(id, request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{preguntaTestId}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }

    @GetMapping("/{id}/preguntas")
    public List<PreguntaTestResponse> preguntasDelTest(@PathVariable Long id) {
        return testService.preguntasDelTest(id, usuarioActualId());
    }

    @PutMapping("/{id}/preguntas/{pid}")
    public PreguntaTestResponse actualizarPregunta(
            @PathVariable Long id,
            @PathVariable Long pid,
            @Valid @RequestBody PreguntaTestActualizarDto req
    ) {
        return testService.actualizarPregunta(id, pid, req);
    }

    @DeleteMapping("/{id}/preguntas/{pid}")
    public ResponseEntity<Void> quitarPregunta(
            @PathVariable Long id,
            @PathVariable Long pid
    ) {
        testService.quitarPregunta(id, pid);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        testService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/simulacro")
    public ResponseEntity<TestResponse> crearSimulacro(@Valid @RequestBody SimulacroCrearDto req) {
        TestResponse creado = testService.crearSimulacro(req, usuarioActualId());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/tests/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    private Long usuarioActualId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
        return usuarioService.buscarPorEmail(email).id();
    }
}