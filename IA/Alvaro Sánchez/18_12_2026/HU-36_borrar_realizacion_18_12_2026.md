# HU-36 · Borrar una realización

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 18 de diciembre de 2026

## Contexto y objetivo

Borrar una realización en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Añadir DELETE /realizaciones/{id} con comprobación del usuario autenticado. Incorporar en el historial un botón Borrar y una confirmación visual, y recargar la página de resultados después del borrado.

## Resultado documentado

Se añadió la operación de borrado y su confirmación en el historial.

## Comprobación propuesta

Consultar el historial con dos cuentas, borrar una realización propia y revisar un examen enviado.

## Prompt de diseño formulado

Diseña la confirmación de borrado de una realización desde el historial de OpoBase. Incluye el nombre del test, una pregunta de confirmación y los botones «Cancelar» y «Borrar». Mantén el estilo de las tarjetas y botones existentes.

## Respuesta 

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RealizacionService.java

Busca la realización del usuario y elimina el registro asociado.

Código del proyecto en el commit 7f28247.

```java
    @Transactional
    public void borrar(Long realizacionId, Long usuarioId) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Realización no encontrada"
                ));

        realizacionRepository.delete(realizacion);
    }
```

### RealizacionController.java

Este método conecta la operación borrar con la lógica del proyecto.

Código del proyecto en el commit 7f28247.

```java
    @DeleteMapping("/realizaciones/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        realizacionService.borrar(id, usuarioActualId());
        return ResponseEntity.noContent().build();
    }
```

### historial-page.ts

Este método conecta la operación abrirConfirmacion con la lógica del proyecto. Este método conecta la operación cerrarConfirmacion con la lógica del proyecto. Este método conecta la operación borrar con la lógica del proyecto.

Código del proyecto en el commit 2b6b162.

```typescript
  abrirConfirmacion(id: number): void {
    this.idSeleccionado.set(id);
    this.errorBorrado.set(null);
    this.confirmacion.nativeElement.showModal();
  }

  cerrarConfirmacion(): void {
    if (!this.borrando()) {
      this.confirmacion.nativeElement.close();
    }
  }

  borrar(): void {
    const id = this.idSeleccionado();

    if (id === null || this.borrando()) return;

    this.borrando.set(true);
    this.errorBorrado.set(null);

    this.realizacionService.delete(id).subscribe({
      next: () => {
        this.borrando.set(false);
        this.confirmacion.nativeElement.close();

        const pagina = this.pagina();

        if (pagina?.content.length === 1 && this.paginaActual() > 0) {
          this.paginaActual.update((numero) => numero - 1);
        }

        this.cargar();
      },
      error: (error: ApiError) => {
        this.errorBorrado.set(error.mensaje);
        this.borrando.set(false);
      },
    });
  }
```

### historial-page.html

La plantilla presenta las realizaciones y sus controles de navegación o borrado según la versión de la historia.

Código del proyecto en el commit 2b6b162.

```html
<div class="container-fluid py-4 px-4 px-lg-5">
  <h1 class="h3 fw-bold text-dark mb-1">Mi historial</h1>

  <p class="text-secondary small mb-4">
    Consulta tus realizaciones y resultados.
  </p>

  @if (error()) {
    <div class="alert alert-danger">{{ error() }}</div>
  }

  @if (cargando()) {
    <p class="text-secondary">Cargando historial...</p>
  } @else if (pagina(); as p) {
    @if (p.content.length === 0) {
      <p class="text-secondary">Todavía no tienes realizaciones.</p>
    }

    @for (realizacion of p.content; track realizacion.id) {
      <div class="card border rounded-4 shadow-none mb-3">
        <div class="card-body p-4">
          <h2 class="h6 fw-semibold text-dark mb-2">
            {{ realizacion.test.nombre }}
          </h2>

          <p class="text-secondary small mb-2">
            Fecha de inicio: {{ realizacion.fechaInicio | date:'short' }}
          </p>

          <p class="mb-3">
            Estado: {{ realizacion.estado }}

            @if (realizacion.estado === 'ENVIADA') {
              · Nota: {{ realizacion.puntuacionObtenida }} /
              {{ realizacion.puntuacionMaxima }}
            }
          </p>

          <a
            class="btn btn-outline-primary rounded-3"
            [routerLink]="['/historial', realizacion.id]"
          >
            Ver detalle
          </a>

          <button
            type="button"
            class="btn btn-outline-danger rounded-3 ms-2"
            (click)="abrirConfirmacion(realizacion.id)"
          >
            Borrar
          </button>
        </div>
      </div>
    }

    @if (p.totalPages > 0) {
      <div class="d-flex align-items-center gap-2 mt-3">
        <button
          type="button"
          class="btn btn-outline-secondary"
          [disabled]="paginaActual() === 0"
          (click)="anterior()"
        >
          Anterior
        </button>

        <span class="text-secondary small">
          Página {{ paginaActual() + 1 }} de {{ p.totalPages }}
        </span>

        <button
          type="button"
          class="btn btn-outline-secondary"
          [disabled]="paginaActual() + 1 >= p.totalPages"
          (click)="siguiente()"
        >
          Siguiente
        </button>
      </div>
    }
  }
</div>

<dialog
  #confirmacion
  class="confirmacion"
  aria-labelledby="titulo-confirmacion"
  (close)="alCerrarConfirmacion()"
  (cancel)="$event.preventDefault(); cerrarConfirmacion()"
>
  <div class="p-4">
    <div class="icono-aviso mb-3">
      !
    </div>

    <h2 id="titulo-confirmacion" class="h5 fw-bold text-dark mb-2">
      Borrar realización
    </h2>

    <p class="text-secondary mb-4">
      ¿Seguro que quieres borrar esta realización?
      Esta acción no se puede deshacer.
    </p>

    @if (errorBorrado()) {
      <div class="alert alert-danger">
        {{ errorBorrado() }}
      </div>
    }

    <div class="d-flex justify-content-end gap-2">
      <button
        type="button"
        class="btn btn-outline-secondary rounded-3"
        [disabled]="borrando()"
        (click)="cerrarConfirmacion()"
        autofocus
      >
        Cancelar
      </button>

      <button
        type="button"
        class="btn btn-danger rounded-3"
        [disabled]="borrando()"
        (click)="borrar()"
      >
        {{ borrando() ? 'Borrando...' : 'Borrar' }}
      </button>
    </div>
  </div>
</dialog>
```
