package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.CreateTestRequest;
import com.salesianos.dam.oposiciones.dto.TestResponse;
import com.salesianos.dam.oposiciones.dto.TestUpdateRequest;
import com.salesianos.dam.oposiciones.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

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
    ){
        return ResponseEntity.ok(testService.update(id, request));
    }
}