# HU-39 · Cambiar una selección

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 16 de diciembre de 2026

## Contexto y objetivo

Cambiar una selección en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Añadir la actualización de una respuesta guardada mediante PUT /realizaciones/{id}/respuestas/{preguntaId}. Comprobar propiedad y estado EN_CURSO, validar las opciones y reutilizar el servicio Angular para guardar los cambios.

## Resultado documentado

Se añadió la actualización en Spring y Angular, con confirmación tras la respuesta de la API.

## Comprobación propuesta

Guardar una selección, modificarla y comprobar el rechazo de opciones ajenas o cambios tras el envío.

## Prompt de diseño formulado

Diseña dos estados de una tarjeta de examen de OpoBase, con el mismo estilo de las pantallas existentes. Muestra una selección guardada y otra modificada mediante casillas. Incluye el botón «Actualizar respuesta». Mantén el diseño sencillo y coherente con la aplicación.

## Nota sobre el registro

Prompt reconstruido y mejorado para documentar la tarea. El resultado resume el trabajo; esta ficha no es una exportación literal de la conversación.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RespuestaUsuarioUpdateRequest.java

El DTO de actualización recibe las opciones. La pregunta se identifica en la URL.

Código del proyecto en el commit 236f16b.

```java
package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RespuestaUsuarioUpdateRequest(
        @NotEmpty(message = "Tienes que marcar al menos una opción")
        List<Long> opcionesIds
) {
}
```

### RespuestaUsuarioService.java

Comprueba el propietario y el estado antes de sustituir las opciones guardadas.

Código del proyecto en el commit 236f16b.

```java
    @Transactional
    public RespuestaUsuarioDto actualizar(
            Long realizacionId,
            Long usuarioId,
            Long preguntaId,
            RespuestaUsuarioUpdateRequest request
    ) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Realización no encontrada"
                ));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La realización ya está enviada"
            );
        }

        RespuestaUsuario respuestaUsuario = respuestaUsuarioRepository
                .findByRealizacionIdAndPreguntaId(realizacionId, preguntaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Respuesta no encontrada"
                ));

        Set<Respuesta> opciones = buscarOpciones(preguntaId, request.opcionesIds());
        respuestaUsuario.setOpciones(opciones);

        return RespuestaUsuarioDto.from(respuestaUsuario);
    }
```

### RespuestaUsuarioController.java

Este método conecta la operación actualizar con la lógica del proyecto.

Código del proyecto en el commit 236f16b.

```java
    @PutMapping("/realizaciones/{realizacionId}/respuestas/{preguntaId}")
    public ResponseEntity<RespuestaUsuarioDto> actualizar(
            @PathVariable Long realizacionId,
            @PathVariable Long preguntaId,
            @Valid @RequestBody RespuestaUsuarioUpdateRequest request
    ) {
        RespuestaUsuarioDto actualizada = respuestaUsuarioService.actualizar(
                realizacionId,
                usuarioActualId(),
                preguntaId,
                request
        );

        return ResponseEntity.ok(actualizada);
    }
```

### examen-page.ts

Usa POST para la primera selección y PUT cuando la pregunta ya tiene una respuesta guardada.

Código del proyecto en el commit 236f16b.

```typescript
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
