# HU-40 · Dejar una pregunta en blanco

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 17 de diciembre de 2026

## Contexto y objetivo

Dejar una pregunta en blanco en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Implementar DELETE /realizaciones/{id}/respuestas/{preguntaId} para una realización propia en curso. Añadir a la tarjeta de Angular la acción Dejar en blanco, limpiar la selección al confirmar la API y mostrar un mensaje.

## Resultado documentado

Se añadió el borrado de la respuesta y la limpieza de la selección en la interfaz.

## Comprobación propuesta

Enviar un examen con aciertos, fallos y preguntas en blanco; comprobar la nota y que no se permita un segundo envío.

## Prompt de diseño formulado

Diseña dos estados de una pregunta de OpoBase. En el primero hay opciones guardadas y un botón «Dejar en blanco». En el segundo no hay opciones marcadas y se muestra una confirmación breve. Conserva la tipografía y las tarjetas existentes.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RespuestaUsuarioService.java

Localiza la respuesta de una realización propia en curso y la elimina.

Código del proyecto en el commit 0c2db72.

```java
    @Transactional
    public void borrar(Long realizacionId, Long usuarioId, Long preguntaId) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Realización no encontrada"));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La realización ya está enviada");
        }

        RespuestaUsuario respuestaUsuario = respuestaUsuarioRepository
                .findByRealizacionIdAndPreguntaId(realizacionId, preguntaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Respuesta no encontrada"));

        realizacion.getRespuestas().remove(respuestaUsuario);
        respuestaUsuarioRepository.delete(respuestaUsuario);
    }
```

### RespuestaUsuarioController.java

Este método conecta la operación borrar con la lógica del proyecto.

Código del proyecto en el commit 0c2db72.

```java
    @DeleteMapping("/realizaciones/{realizacionId}/respuestas/{preguntaId}")
    public ResponseEntity<Void> borrar(
            @PathVariable Long realizacionId,
            @PathVariable Long preguntaId
    ) {
        respuestaUsuarioService.borrar(
                realizacionId,
                usuarioActualId(),
                preguntaId
        );

        return ResponseEntity.noContent().build();
    }
```

### examen-page.ts

Tras confirmar el borrado en la API, limpia las opciones seleccionadas en la pantalla.

Código del proyecto en el commit 0c2db72.

```typescript
  borrarRespuesta(preguntaId: number): void {
    const realizacion = this.realizacion();

    if (!realizacion) {
      this.error.set('No se ha podido cargar el examen.');
      return;
    }

    this.error.set(null);
    this.guardando.set(true);

    this.respuestaUsuarioService
      .delete(realizacion.id, preguntaId)
      .subscribe({
        next: () => {
          this.respuestasGuardadas.update((preguntas) =>
            preguntas.filter((id) => id !== preguntaId),
          );

          this.selecciones.update((selecciones) => {
            const nuevasSelecciones = { ...selecciones };
            delete nuevasSelecciones[preguntaId];
            return nuevasSelecciones;
          });

          this.mensajesExito.update((mensajes) => ({
            ...mensajes,
            [preguntaId]: 'Respuesta eliminada. La pregunta queda en blanco.',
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

Código del proyecto en el commit b482513.

```html
<div class="container-fluid py-4 px-4 px-lg-5">
  @if (error()) {
    <div class="alert alert-danger">{{ error() }}</div>
  }

  @if (realizacion(); as r) {
    <h1 class="h3 fw-bold text-dark mb-1">{{ r.test.nombre }}</h1>

    <p class="text-secondary small mb-4">
      {{ r.preguntas.length }} preguntas ·
      Puntuación máxima: {{ r.puntuacionMaxima }}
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
                [disabled]="r.estado !== 'EN_CURSO'"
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

          @if (r.estado === 'EN_CURSO') {
            <button
              type="button"
              class="btn btn-primary rounded-3 px-4 mt-3"
              [disabled]="guardando()"
              (click)="guardarRespuesta(pregunta.id)"
            >
              {{
                respuestasGuardadas().includes(pregunta.id)
                  ? 'Actualizar respuesta'
                  : 'Guardar respuesta'
              }}
            </button>

            @if (respuestasGuardadas().includes(pregunta.id)) {
              <button
                type="button"
                class="btn btn-outline-secondary rounded-3 px-4 mt-3 ms-2"
                [disabled]="guardando()"
                (click)="borrarRespuesta(pregunta.id)"
              >
                Dejar en blanco
              </button>
            }
          }

          @if (mensajesExito()[pregunta.id]; as mensaje) {
            <p class="text-success small mt-2 mb-0" role="status">
              {{ mensaje }}
            </p>
          }
        </div>
      </div>
    }

    @if (r.estado === 'EN_CURSO') {
      <button
        type="button"
        class="btn btn-primary rounded-3 px-4 mt-3"
        [disabled]="guardando()"
        (click)="enviarExamen()"
      >
        Enviar examen
      </button>
    }

    @if (mensajeEnvio()) {
      <p class="text-success mt-3" role="status">
        {{ mensajeEnvio() }}
      </p>
    }
  } @else if (!error()) {
    <p class="text-secondary">Cargando examen...</p>
  }
</div>
```
