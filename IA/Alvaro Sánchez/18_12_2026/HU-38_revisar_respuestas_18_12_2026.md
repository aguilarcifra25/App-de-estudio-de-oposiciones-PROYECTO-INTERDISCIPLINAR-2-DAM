# HU-38 · Revisar las respuestas

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 18 de diciembre de 2026

## Contexto y objetivo

Revisar las respuestas en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Crear GET /realizaciones/{id}/respuestas para una realización propia enviada. Devolver DTO con opciones seleccionadas, acierto y puntos. Mostrar en Angular cada pregunta y distinguir respuestas correctas, incorrectas y preguntas en blanco.

## Resultado documentado

Se incorporó la consulta de respuestas y la revisión por pregunta en el detalle del historial.

## Comprobación propuesta

Consultar el historial con dos cuentas, borrar una realización propia y revisar un examen enviado.

## Prompt de diseño formulado

Diseña la revisión de un examen enviado en OpoBase. Muestra la nota, las opciones seleccionadas y los puntos por pregunta. Incluye ejemplos de acierto, fallo y pregunta sin responder, además de un botón para volver al historial.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RespuestaUsuarioDto.java

El DTO devuelve los identificadores seleccionados y el resultado de la corrección cuando está disponible.

Código del proyecto en el commit 716b524.

```java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.model.RespuestaUsuario;

import java.math.BigDecimal;
import java.util.List;

public record RespuestaUsuarioDto(
        Long id,
        Long preguntaId,
        List<Long> opcionesIds,
        Boolean acertada,
        BigDecimal puntos) {

    public static RespuestaUsuarioDto from(RespuestaUsuario r) {
        return new RespuestaUsuarioDto(
                r.getId(),
                r.getPregunta().getId(),
                r.getOpciones().stream().map(Respuesta::getId).toList(),
                r.getAcertada(),
                r.getPuntos());
    }
}
```

### RespuestaUsuarioService.java

Permite consultar los resultados de una realización propia cuando ya se ha enviado.

Código del proyecto en el commit 716b524.

```java
    @Transactional(readOnly = true)
    public List<RespuestaUsuarioDto> listar(
            Long realizacionId,
            Long usuarioId
    ) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Realización no encontrada"
                ));

        if (realizacion.getEstado() != Estado.ENVIADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo puedes revisar un examen enviado"
            );
        }

        return respuestaUsuarioRepository
                .findByRealizacionId(realizacionId)
                .stream()
                .map(RespuestaUsuarioDto::from)
                .toList();
    }
```

### RespuestaUsuarioController.java

Este método conecta la operación listar con la lógica del proyecto.

Código del proyecto en el commit 716b524.

```java
    @GetMapping("/realizaciones/{realizacionId}/respuestas")
    public ResponseEntity<List<RespuestaUsuarioDto>> listar(
            @PathVariable Long realizacionId
    ) {
        List<RespuestaUsuarioDto> respuestas =
                respuestaUsuarioService.listar(
                        realizacionId,
                        usuarioActualId()
                );

        return ResponseEntity.ok(respuestas);
    }
```

### historial-detalle-page.ts

El componente consulta la realización por su identificador y prepara los datos que muestra la revisión.

Código del proyecto en el commit 310823e.

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RespuestaUsuarioService } from '../../../services/respuesta-usuario';
import { RealizacionDetalle } from '../../../interfaces/realizacion';
import { RespuestaUsuario } from '../../../interfaces/respuesta-usuario';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-historial-detalle-page',
  imports: [RouterLink],
  styleUrl: './historial-detalle-page.css',
  templateUrl: './historial-detalle-page.html',
})
export class HistorialDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);
  private readonly respuestaUsuarioService = inject(RespuestaUsuarioService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly respuestas = signal<RespuestaUsuario[]>([]);
  readonly error = signal<string | null>(null);
  readonly cargandoRespuestas = signal(false);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.realizacionService.getById(id).subscribe({
      next: (realizacion) => {
        this.realizacion.set(realizacion);

        if (realizacion.estado === 'ENVIADA') {
          this.cargarRespuestas(realizacion.id);
        }
      },
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }

  cargarRespuestas(id: number): void {
    this.cargandoRespuestas.set(true);

    this.respuestaUsuarioService.getAll(id).subscribe({
      next: (respuestas) => {
        this.respuestas.set(respuestas);
        this.cargandoRespuestas.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.cargandoRespuestas.set(false);
      },
    });
  }

  respuestaDe(preguntaId: number): RespuestaUsuario | undefined {
    return this.respuestas().find(
      (respuesta) => respuesta.preguntaId === preguntaId,
    );
  }

  opcionMarcada(preguntaId: number, opcionId: number): boolean {
    return this.respuestaDe(preguntaId)
      ?.opcionesIds.includes(opcionId) ?? false;
  }
}
```

### historial-detalle-page.html

La plantilla presenta el detalle y, cuando se dispone de las respuestas enviadas, muestra la revisión por pregunta.

Código del proyecto en el commit 310823e.

```html
<div class="container-fluid py-4 px-4 px-lg-5">
  <a
    routerLink="/historial"
    class="btn btn-outline-primary rounded-3 px-4 mb-4"
  >
    ← Volver al historial
  </a>

  @if (error()) {
    <div class="alert alert-danger">{{ error() }}</div>
  }

  @if (realizacion(); as r) {
    <h1 class="h3 fw-bold text-dark mb-1">
      {{ r.test.nombre }}
    </h1>

    <p class="text-secondary small mb-4">
      Estado: {{ r.estado }}

      @if (r.estado === 'ENVIADA') {
        · Nota: {{ r.puntuacionObtenida }} / {{ r.puntuacionMaxima }}
      }
    </p>

    @if (r.estado !== 'ENVIADA') {
      <div class="alert alert-info">
        Este examen todavía no se ha enviado.
      </div>
    } @else if (cargandoRespuestas()) {
      <p class="text-secondary">Cargando respuestas...</p>
    } @else if (!error()) {
      @for (pregunta of r.preguntas; track pregunta.id) {
        <div class="card border rounded-4 shadow-none mb-3">
          <div class="card-body p-4">
            <h2 class="h6 fw-semibold text-dark mb-3">
              {{ pregunta.orden }}. {{ pregunta.enunciado }}
            </h2>

            @for (opcion of pregunta.opciones; track opcion.id) {
              <p class="mb-2">
                @if (opcionMarcada(pregunta.id, opcion.id)) {
                  <strong class="text-primary">Tu opción:</strong>
                }

                {{ opcion.texto }}
              </p>
            }

            @if (respuestaDe(pregunta.id); as respuesta) {
              <p
                class="fw-semibold mt-3 mb-0"
                [class.text-success]="respuesta.acertada"
                [class.text-danger]="!respuesta.acertada"
              >
                {{ respuesta.acertada ? 'Correcta' : 'Incorrecta' }}
                · Puntos: {{ respuesta.puntos }}
              </p>
            } @else {
              <p class="text-secondary mt-3 mb-0">
                Sin responder · 0 puntos
              </p>
            }
          </div>
        </div>
      }
    }
  } @else if (!error()) {
    <p class="text-secondary">Cargando realización...</p>
  }
</div>
```
