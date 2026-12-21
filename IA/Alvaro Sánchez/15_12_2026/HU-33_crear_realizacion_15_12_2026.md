# HU-33 · Crear una realización

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 15 de diciembre de 2026

## Contexto y objetivo

Crear una realización en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Implementar el inicio de una realización a partir de un test activo. Calcular su puntuación máxima, devolver un DTO con preguntas y opciones sin revelar las soluciones y conectar la pantalla de examen en Angular.

## Resultado documentado

Se añadieron el endpoint de inicio, los DTO del examen, la ruta y la pantalla inicial.

## Comprobación propuesta

Iniciar un test y comprobar que el DTO no incluye las soluciones.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RealizacionService.java

Busca el test activo y sus preguntas, suma las puntuaciones y guarda una realización en curso.

Código del proyecto en el commit 57f7987.

```java
    @Transactional
    public RealizacionDetalleDto crear(Long testId, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Test test = testRepository.findById(testId)
                .filter(Test::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test no encontrado"));

        List<PreguntaTest> preguntas = preguntaTestRepository.findExamenByTestId(testId).stream()
                .filter(pt -> pt.getPregunta().isActiva())
                .toList();

        if (preguntas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El test no tiene preguntas");
        }

        BigDecimal puntuacionMaxima = preguntas.stream()
                .map(PreguntaTest::getPuntuacion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Realizacion realizacion = Realizacion.builder()
                .usuario(usuario)
                .test(test)
                .puntuacionMaxima(puntuacionMaxima)
                .build();

        realizacionRepository.saveAndFlush(realizacion);

        return RealizacionDetalleDto.from(realizacion, preguntas);
    }
```

### RealizacionController.java

Este método conecta la operación crear con la lógica del proyecto.

Código del proyecto en el commit 57f7987.

```java
    @PostMapping("/tests/{testId}/realizaciones")
    public ResponseEntity<RealizacionDetalleDto> crear(@PathVariable Long testId) {
        RealizacionDetalleDto detalle = realizacionService.crear(testId, usuarioActualId());
        return ResponseEntity.status(HttpStatus.CREATED).body(detalle);
    }
```

### RealizacionDetalleDto.java

El detalle combina los datos de la realización con las preguntas del examen sin devolver entidades.

Código del proyecto en el commit 57f7987.

```java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Realizacion;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RealizacionDetalleDto(
        Long id,
        TestResumenDto test,
        Estado estado,
        Instant fechaInicio,
        Instant fechaEnvio,
        BigDecimal puntuacionObtenida,
        BigDecimal puntuacionMaxima,
        List<PreguntaExamenDto> preguntas) {

    public static RealizacionDetalleDto from(Realizacion r, List<PreguntaTest> preguntas) {
        return new RealizacionDetalleDto(
                r.getId(),
                TestResumenDto.from(r.getTest()),
                r.getEstado(),
                r.getFechaInicio(),
                r.getFechaEnvio(),
                r.getPuntuacionObtenida(),
                r.getPuntuacionMaxima(),
                preguntas.stream().map(PreguntaExamenDto::from).toList());
    }
}
```

### PreguntaExamenDto.java

El DTO de examen expone el enunciado, el orden, la puntuación y las opciones necesarias para responder.

Código del proyecto en el commit 57f7987.

```java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Respuesta;

import java.math.BigDecimal;
import java.util.List;

public record PreguntaExamenDto(
        Long id,
        String enunciado,
        BigDecimal puntuacion,
        Integer orden,
        List<OpcionExamenDto> opciones) {

    public static PreguntaExamenDto from(PreguntaTest pt) {
        return new PreguntaExamenDto(
                pt.getPregunta().getId(),
                pt.getPregunta().getEnunciado(),
                pt.getPuntuacion(),
                pt.getOrden(),
                pt.getPregunta().getRespuestas().stream()
                        .filter(Respuesta::isActiva)
                        .map(OpcionExamenDto::from)
                        .toList());
    }
}
```

### OpcionExamenDto.java

La opción del examen contiene el identificador y el texto que puede ver el alumno.

Código del proyecto en el commit 57f7987.

```java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Respuesta;

// Lo que ve el usuario durante el examen: NO tiene el campo "correcta"
public record OpcionExamenDto(Long id, String texto) {
    public static OpcionExamenDto from(Respuesta r) {
        return new OpcionExamenDto(r.getId(), r.getTexto());
    }
}
```

### examen-page.ts

El componente mantiene la selección y el estado de la pantalla. Sus métodos llaman a los servicios HTTP y actualizan la vista tras recibir la respuesta.

Código del proyecto en el commit f785582.

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RealizacionDetalle } from '../../../interfaces/realizacion';

@Component({
  selector: 'app-examen-page',
  imports: [],
  templateUrl: './examen-page.html',
})
export class ExamenPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const testId = Number(this.route.snapshot.paramMap.get('testId'));

    this.realizacionService.crear(testId).subscribe({
      next: (r) => this.realizacion.set(r),
      error: () => this.error.set('No se ha podido empezar el test.'),
    });
  }
}
```
