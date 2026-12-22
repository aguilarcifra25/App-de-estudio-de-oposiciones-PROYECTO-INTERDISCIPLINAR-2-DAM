# HU-37 · Guardar una respuesta

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 16 de diciembre de 2026

## Contexto y objetivo

Guardar una respuesta en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Conectar las casillas de cada pregunta en Angular con POST /realizaciones/{id}/respuestas. Validar en Spring que la realización sea propia y esté en curso, que la pregunta pertenezca al test y que las opciones sean válidas. Mostrar confirmación al guardar.

## Resultado documentado

Se conectó la selección de opciones con la API y se añadió un mensaje de confirmación.

## Comprobación propuesta

Guardar una selección, modificarla y comprobar el rechazo de opciones ajenas o cambios tras el envío.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RespuestaUsuarioCreateRequest.java

El DTO valida que se indique una pregunta y al menos una opción.

Código del proyecto en el commit d5930f1.

```java
package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record RespuestaUsuarioCreateRequest(
        @NotNull(message = "La pregunta es obligatoria") Long preguntaId,
        @NotEmpty(message = "Tienes que marcar al menos una opción") List<Long> opcionesIds) {
}
```

### RespuestaUsuarioService.java

Comprueba que la realización siga en curso, que la pregunta pertenezca al test y que no exista ya una respuesta antes de guardar. Comprueba que las opciones existan, estén activas y pertenezcan a la pregunta indicada.

Código del proyecto en el commit d5930f1.

```java
    @Transactional
    public RespuestaUsuarioDto crear(Long realizacionId, Long usuarioId, RespuestaUsuarioCreateRequest request) {
        Realizacion realizacion = realizacionRepository.findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Realización no encontrada"));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La realización ya está enviada");
        }

        PreguntaTest preguntaTest = preguntaTestRepository
                .findByTestIdAndPreguntaId(realizacion.getTest().getId(), request.preguntaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La pregunta no pertenece a este test"));

        if (respuestaUsuarioRepository.existsByRealizacionIdAndPreguntaId(realizacionId, request.preguntaId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has respondido esta pregunta; modifica la respuesta existente");
        }

        Set<Respuesta> opciones = buscarOpciones(request.preguntaId(), request.opcionesIds());

        RespuestaUsuario respuestaUsuario = RespuestaUsuario.builder()
                .pregunta(preguntaTest.getPregunta())
                .opciones(opciones)
                .build();
        realizacion.addRespuestaUsuario(respuestaUsuario);
        respuestaUsuarioRepository.saveAndFlush(respuestaUsuario);

        return RespuestaUsuarioDto.from(respuestaUsuario);
    }

    private Set<Respuesta> buscarOpciones(Long preguntaId, List<Long> ids) {
        Set<Long> idsUnicos = new HashSet<>(ids);
        List<Respuesta> encontradas = respuestaRepository.findAllById(idsUnicos);

        boolean todasValidas = encontradas.size() == idsUnicos.size()
                && encontradas.stream()
                .allMatch(r -> r.isActiva() && r.getPregunta().getId().equals(preguntaId));

        if (!todasValidas) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Alguna opción no existe o no pertenece a la pregunta");
        }
        return new HashSet<>(encontradas);
    }
```

### RespuestaUsuarioController.java

Este método conecta la operación crear con la lógica del proyecto.

Código del proyecto en el commit d5930f1.

```java
    @PostMapping("/realizaciones/{realizacionId}/respuestas")
    public ResponseEntity<RespuestaUsuarioDto> crear(
            @PathVariable Long realizacionId,
            @Valid @RequestBody RespuestaUsuarioCreateRequest request) {
        RespuestaUsuarioDto creada = respuestaUsuarioService.crear(realizacionId, usuarioActualId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
```

### examen-page.ts

Este método conecta la operación estaMarcada con la lógica del proyecto. Este método conecta la operación cambiarSeleccion con la lógica del proyecto. Usa POST para la primera selección y PUT cuando la pregunta ya tiene una respuesta guardada.

Código del proyecto en el commit d5930f1.

```typescript
  estaMarcada(preguntaId: number, opcionId: number): boolean {
    return this.selecciones()[preguntaId]?.includes(opcionId) ?? false;
  }

  cambiarSeleccion(
    preguntaId: number,
    opcionId: number,
    marcada: boolean,
  ): void {
    const opcionesActuales = this.selecciones()[preguntaId] ?? [];

    const nuevasOpciones = marcada
      ? [...opcionesActuales, opcionId]
      : opcionesActuales.filter((id) => id !== opcionId);

    this.selecciones.update((selecciones) => ({
      ...selecciones,
      [preguntaId]: nuevasOpciones,
    }));

    this.error.set(null);
    this.mensajesExito.update((mensajes) => ({
      ...mensajes,
      [preguntaId]: '',
    }));
  }

  guardarRespuesta(preguntaId: number): void {
    const opcionesIds = this.selecciones()[preguntaId] ?? [];

    if (opcionesIds.length === 0) {
      this.error.set('Marca al menos una opción antes de guardar.');
      return;
    }

    const realizacion = this.realizacion();

    if (!realizacion) {
      this.error.set('No se ha podido cargar el examen.');
      return;
    }

    this.error.set(null);
    this.guardando.set(true);

    const yaGuardada = this.respuestasGuardadas().includes(preguntaId);

    const peticion = yaGuardada
      ? this.respuestaUsuarioService.update(realizacion.id, preguntaId, {
          opcionesIds,
        })
      : this.respuestaUsuarioService.create(realizacion.id, {
          preguntaId,
          opcionesIds,
        });

    peticion.subscribe({
      next: () => {
        this.respuestasGuardadas.update((preguntas) =>
          preguntas.includes(preguntaId)
            ? preguntas
            : [...preguntas, preguntaId],
        );

        this.mensajesExito.update((mensajes) => ({
          ...mensajes,
          [preguntaId]: yaGuardada
            ? 'Respuesta actualizada.'
            : 'Respuesta guardada.',
        }));

        this.guardando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.guardando.set(false);
      },
    });
  }
```

### examen-page.html

La plantilla muestra las preguntas y conecta los controles con los métodos del componente. Los botones dependen del estado de la realización.

Código del proyecto en el commit d5930f1.

```html
<div class="container-fluid py-4 px-4 px-lg-5">
  @if (error()) {
    <div class="alert alert-danger">{{ error() }}</div>
  }

  @if (realizacion(); as r) {
    <h1 class="h3 fw-bold text-dark mb-1">{{ r.test.nombre }}</h1>

    <p class="text-secondary small mb-4">
      {{ r.preguntas.length }} preguntas · Puntuación máxima: {{ r.puntuacionMaxima }}
    </p>

    @for (pregunta of r.preguntas; track pregunta.id) {
      <div class="card border rounded-4 shadow-none mb-3">
        <div class="card-body p-4">
          <h2 class="h6 fw-semibold text-dark mb-3">
            {{ pregunta.orden }}. {{ pregunta.enunciado }}
          </h2>

          @for (opcion of pregunta.opciones; track opcion.id) {
            <div class="form-check mb-2">
              <input
                class="form-check-input"
                type="checkbox"
                [id]="'opcion-' + opcion.id"
                [checked]="estaMarcada(pregunta.id, opcion.id)"
                (change)="cambiarSeleccion(
                  pregunta.id,
                  opcion.id,
                  $any($event.target).checked
                )"
              />
              <label
                class="form-check-label"
                [attr.for]="'opcion-' + opcion.id"
              >
                {{ opcion.texto }}
              </label>
            </div>
          }

          <button
            type="button"
            class="btn btn-primary rounded-3 px-4 mt-3"
            [disabled]="guardando()"
            (click)="guardarRespuesta(pregunta.id)"
          >
            Guardar respuesta
          </button>

           @if (mensajesExito()[pregunta.id]; as mensaje) {
             <p class="text-success small mt-2 mb-0" role="status">
               {{ mensaje }}
             </p>
          }
          
        </div>
      </div>
    }
  } @else if (!error()) {
    <p class="text-secondary">Cargando examen...</p>
  }
</div>
```
