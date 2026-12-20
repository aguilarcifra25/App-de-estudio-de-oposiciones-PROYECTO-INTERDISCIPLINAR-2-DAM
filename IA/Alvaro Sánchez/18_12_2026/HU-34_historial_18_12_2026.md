# HU-34 · Consultar historial y detalle

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 18 de diciembre de 2026

## Contexto y objetivo

Consultar historial y detalle en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Crear el listado paginado de realizaciones del usuario autenticado y el detalle de una realización propia. Añadir las rutas y pantallas Angular con fechas, estado, puntuación y acceso al detalle.

## Resultado documentado

Se añadieron los endpoints de listado y detalle, y las pantallas y rutas del historial.

## Comprobación propuesta

Consultar el historial con dos cuentas, borrar una realización propia y revisar un examen enviado.

## Prompt de diseño formulado

Diseña el historial de OpoBase con tarjetas que muestren nombre del test, fecha, estado y nota si está enviado. Añade «Ver detalle» y controles de paginación. Diseña también el detalle de una realización con sus fechas y puntuación.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RealizacionService.java

Consulta una página de realizaciones del usuario, ordenada por fecha. Busca la realización por su ID y el del propietario antes de construir el DTO de detalle.

Código del proyecto en el commit 9026d2b.

```java
    @Transactional(readOnly = true)
    public PageResponse<RealizacionDto> listar(
            Long usuarioId,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "fechaInicio")
        );

        Page<RealizacionDto> realizaciones = realizacionRepository
                .findByUsuarioId(usuarioId, pageable)
                .map(RealizacionDto::from);

        return PageResponse.of(realizaciones);
    }

    @Transactional(readOnly = true)
    public RealizacionDetalleDto detalle(Long realizacionId, Long usuarioId) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Realización no encontrada"
                ));

        List<PreguntaTest> preguntas = preguntaTestRepository
                .findExamenByTestId(realizacion.getTest().getId());

        return RealizacionDetalleDto.from(realizacion, preguntas);
    }
```

### RealizacionController.java

Este método conecta la operación listar con la lógica del proyecto. Este método conecta la operación detalle con la lógica del proyecto.

Código del proyecto en el commit 9026d2b.

```java
    @GetMapping("/realizaciones")
    public ResponseEntity<PageResponse<RealizacionDto>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageResponse<RealizacionDto> resultado =
                realizacionService.listar(usuarioActualId(), page, size);

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/realizaciones/{id}")
    public ResponseEntity<RealizacionDetalleDto> detalle(
            @PathVariable Long id
    ) {
        RealizacionDetalleDto resultado =
                realizacionService.detalle(id, usuarioActualId());

        return ResponseEntity.ok(resultado);
    }
```

### historial-page.ts

El componente carga el historial paginado y coordina las acciones sobre la realización seleccionada.

Código del proyecto en el commit cfdb358.

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { Realizacion } from '../../../interfaces/realizacion';
import { PageResponse } from '../../../interfaces/page-response';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-historial-page',
  imports: [DatePipe, RouterLink],
  templateUrl: './historial-page.html',
})
export class HistorialPage implements OnInit {
  private readonly realizacionService = inject(RealizacionService);

  readonly pagina = signal<PageResponse<Realizacion> | null>(null);
  readonly paginaActual = signal(0);
  readonly error = signal<string | null>(null);
  readonly cargando = signal(false);
  readonly size = 10;

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.realizacionService.getAll(this.paginaActual(), this.size).subscribe({
      next: (pagina) => {
        this.pagina.set(pagina);
        this.cargando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.cargando.set(false);
      },
    });
  }

  anterior(): void {
    if (this.paginaActual() > 0) {
      this.paginaActual.update((pagina) => pagina - 1);
      this.cargar();
    }
  }

  siguiente(): void {
    const pagina = this.pagina();

    if (pagina && this.paginaActual() + 1 < pagina.totalPages) {
      this.paginaActual.update((pagina) => pagina + 1);
      this.cargar();
    }
  }
}
```

### historial-page.html

La plantilla presenta las realizaciones y sus controles de navegación o borrado según la versión de la historia.

Código del proyecto en el commit cfdb358.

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
```

### historial-detalle-page.ts

El componente consulta la realización por su identificador y prepara los datos que muestra la revisión.

Código del proyecto en el commit cfdb358.

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { RealizacionService } from '../../../services/realizacion';
import { RealizacionDetalle } from '../../../interfaces/realizacion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-historial-detalle-page',
  imports: [DatePipe, RouterLink],
  templateUrl: './historial-detalle-page.html',
})
export class HistorialDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly realizacionService = inject(RealizacionService);

  readonly realizacion = signal<RealizacionDetalle | null>(null);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.realizacionService.getById(id).subscribe({
      next: (realizacion) => this.realizacion.set(realizacion),
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }
}
```
