# HU-35 · Enviar y corregir el examen

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 17 de diciembre de 2026

## Contexto y objetivo

Enviar y corregir el examen en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Implementar PUT /realizaciones/{id}/envio. Comparar exactamente las opciones marcadas con las correctas, asignar cero a las preguntas sin responder y guardar nota, fecha y estado ENVIADA. Mostrar la nota al confirmar el envío y evitar un segundo envío.

## Resultado documentado

Se incorporó la corrección del examen y su presentación en la pantalla de Angular.

## Comprobación propuesta

Enviar un examen con aciertos, fallos y preguntas en blanco; comprobar la nota y que no se permita un segundo envío.

## Prompt de diseño formulado

Diseña la pantalla de examen de OpoBase antes y después del envío. Incluye preguntas con casillas, el botón «Enviar examen» y, tras enviarlo, la nota obtenida sobre la puntuación máxima y las opciones desactivadas. Conserva el estilo visual existente.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RealizacionService.java

Compara las opciones marcadas con las correctas, suma los puntos y guarda la fecha y el estado de envío.

Código del proyecto en el commit 1a7937b.

```java
    @Transactional
    public RealizacionDto enviar(Long realizacionId, Long usuarioId) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Realización no encontrada"));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La realización ya está enviada");
        }

        List<PreguntaTest> preguntas = preguntaTestRepository
                .findExamenByTestId(realizacion.getTest().getId())
                .stream()
                .filter(pt -> pt.getPregunta().isActiva())
                .toList();

        BigDecimal puntuacionTotal = BigDecimal.ZERO;

        for (PreguntaTest preguntaTest : preguntas) {
            Long preguntaId = preguntaTest.getPregunta().getId();

            Set<Long> opcionesCorrectas = preguntaTest.getPregunta()
                    .getRespuestas()
                    .stream()
                    .filter(Respuesta::isActiva)
                    .filter(Respuesta::isCorrecta)
                    .map(Respuesta::getId)
                    .collect(Collectors.toSet());

            var respuestaUsuario = respuestaUsuarioRepository
                    .findByRealizacionIdAndPreguntaId(realizacionId, preguntaId);

            Set<Long> opcionesMarcadas = respuestaUsuario
                    .map(respuesta -> respuesta.getOpciones()
                            .stream()
                            .map(Respuesta::getId)
                            .collect(Collectors.toSet()))
                    .orElse(Set.of());

            boolean acertada = opcionesMarcadas.equals(opcionesCorrectas);

            BigDecimal puntos = acertada
                    ? preguntaTest.getPuntuacion()
                    : BigDecimal.ZERO;

            if (respuestaUsuario.isPresent()) {
                respuestaUsuario.get().setAcertada(acertada);
                respuestaUsuario.get().setPuntos(puntos);
            }

            puntuacionTotal = puntuacionTotal.add(puntos);
        }

        realizacion.setPuntuacionObtenida(puntuacionTotal);
        realizacion.setFechaEnvio(Instant.now());
        realizacion.setEstado(Estado.ENVIADA);

        realizacionRepository.save(realizacion);

        return RealizacionDto.from(realizacion);
    }
```

### RealizacionController.java

Este método conecta la operación enviar con la lógica del proyecto.

Código del proyecto en el commit 1a7937b.

```java
    @PutMapping("/realizaciones/{id}/envio")
    public ResponseEntity<RealizacionDto> enviar(
            @PathVariable Long id
    ) {
        RealizacionDto resultado =
                realizacionService.enviar(id, usuarioActualId());

        return ResponseEntity.ok(resultado);
    }
```

### examen-page.ts

Envía la realización y actualiza la pantalla con la puntuación devuelta por Spring.

Código del proyecto en el commit 0c2db72.

```typescript
  enviarExamen(): void {
    const realizacionActual = this.realizacion();

    if (!realizacionActual) {
      this.error.set('No se ha podido cargar el examen.');
      return;
    }

    this.error.set(null);
    this.guardando.set(true);

    this.realizacionService.enviar(realizacionActual.id).subscribe({
      next: (resultado: Realizacion) => {
        this.realizacion.update((actual) =>
          actual ? { ...actual, ...resultado } : null,
        );

        this.mensajeEnvio.set(
          `Examen enviado. Nota: ${resultado.puntuacionObtenida} de ${resultado.puntuacionMaxima}.`,
        );

        this.guardando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.guardando.set(false);
      },
    });
  }
```
