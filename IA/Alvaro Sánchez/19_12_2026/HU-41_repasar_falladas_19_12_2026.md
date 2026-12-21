# HU-41 · Repasar preguntas falladas

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 19 de diciembre de 2026

## Contexto y objetivo

Repasar preguntas falladas en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Crear POST /realizaciones/repaso para recuperar preguntas falladas por el usuario en realizaciones enviadas, sin duplicarlas. Devolver un DTO de repaso con opciones y explicación. Crear la pantalla Angular con un botón para mostrar la solución y un estado vacío.

## Resultado documentado

Se añadieron la consulta de preguntas falladas, el endpoint, el servicio y la pantalla de repaso con su ruta.

## Comprobación propuesta

Comprobar el repaso con preguntas falladas y con una cuenta sin fallos.

## Prompt de diseño formulado

Diseña una pantalla de repaso de preguntas falladas en OpoBase. Muestra tarjetas con opciones, un botón «Mostrar solución», la explicación cuando exista y un mensaje si no hay preguntas. Conserva la navegación y el estilo existentes.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RepasoPreguntaDto.java

El DTO de repaso incluye las opciones correctas y la explicación para revisar preguntas ya falladas.

Código del proyecto en el commit 0245558.

```java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Respuesta;

import java.util.List;

public record RepasoPreguntaDto(
        Long id,
        String enunciado,
        String explicacion,
        List<Opcion> opciones
) {
    public record Opcion(
            Long id,
            String texto,
            boolean correcta
    ) {
    }

    public static RepasoPreguntaDto from(Pregunta pregunta) {
        return new RepasoPreguntaDto(
                pregunta.getId(),
                pregunta.getEnunciado(),
                pregunta.getExplicacion(),
                pregunta.getRespuestas().stream()
                        .filter(Respuesta::isActiva)
                        .map(r -> new Opcion(
                                r.getId(),
                                r.getTexto(),
                                r.isCorrecta()
                        ))
                        .toList()
        );
    }
}
```

### RespuestaUsuarioRepository.java

El repositorio reúne las consultas sobre respuestas guardadas. La consulta de falladas filtra por usuario, estado y resultado.

Código del proyecto en el commit 0245558.

```java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.RespuestaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RespuestaUsuarioRepository extends JpaRepository<RespuestaUsuario, Long> {

    boolean existsByRealizacionIdAndPreguntaId(Long realizacionId, Long preguntaId);

    Optional<RespuestaUsuario> findByRealizacionIdAndPreguntaId(
            Long realizacionId,
            Long preguntaId
    );

    List<RespuestaUsuario> findByRealizacionId(Long realizacionId);

    @Query("""
        select distinct r.pregunta
        from RespuestaUsuario r
        where r.realizacion.usuario.id = :usuarioId
          and r.realizacion.estado = :estado
          and r.acertada = false
          and r.pregunta.activa = true
        """)
    List<Pregunta> buscarFalladas(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado
    );

}
```

### RealizacionService.java

Recupera las preguntas falladas por el usuario y las convierte en DTO de repaso.

Código del proyecto en el commit 0245558.

```java
    @Transactional(readOnly = true)
    public List<RepasoPreguntaDto> repasar(Long usuarioId) {
        return respuestaUsuarioRepository
                .buscarFalladas(usuarioId, Estado.ENVIADA)
                .stream()
                .map(RepasoPreguntaDto::from)
                .toList();
    }
```

### RealizacionController.java

Este método conecta la operación repasar con la lógica del proyecto.

Código del proyecto en el commit 0245558.

```java
    @PostMapping("/realizaciones/repaso")
    public ResponseEntity<List<RepasoPreguntaDto>> repasar() {
        return ResponseEntity.ok(
                realizacionService.repasar(usuarioActualId())
        );
    }
```

### repaso.ts

El servicio o la interfaz define la comunicación y los datos del repaso en Angular.

Código del proyecto en el commit 0245558.

```typescript
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PreguntaRepaso } from '../interfaces/repaso';

@Injectable({
  providedIn: 'root',
})
export class RepasoService {
  private readonly http = inject(HttpClient);

  obtener(): Observable<PreguntaRepaso[]> {
    return this.http.post<PreguntaRepaso[]>(
      `${environment.apiUrl}/realizaciones/repaso`,
      {},
    );
  }
}
```

### repaso-page.ts

El componente consulta las preguntas falladas y controla qué soluciones se muestran.

Código del proyecto en el commit 0245558.

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RepasoService } from '../../../services/repaso';
import { PreguntaRepaso } from '../../../interfaces/repaso';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-repaso-page',
  imports: [RouterLink],
  templateUrl: './repaso-page.html',
})
export class RepasoPage implements OnInit {
  private readonly repasoService = inject(RepasoService);

  readonly preguntas = signal<PreguntaRepaso[]>([]);
  readonly solucionesVisibles = signal<number[]>([]);
  readonly error = signal<string | null>(null);
  readonly cargando = signal(true);

  ngOnInit(): void {
    this.repasoService.obtener().subscribe({
      next: (preguntas) => {
        this.preguntas.set(preguntas);
        this.cargando.set(false);
      },
      error: (error: ApiError) => {
        this.error.set(error.mensaje);
        this.cargando.set(false);
      },
    });
  }

  mostrarSolucion(id: number): void {
    this.solucionesVisibles.update((ids) =>
      ids.includes(id)
        ? ids.filter((actual) => actual !== id)
        : [...ids, id],
    );
  }
}
```

### repaso-page.html

La plantilla muestra las preguntas falladas y permite consultar la solución de cada una.

Código del proyecto en el commit 0245558.

```html
<div class="container-fluid py-4 px-4 px-lg-5">
  <a
    routerLink="/realizaciones"
    class="btn btn-outline-primary rounded-3 mb-4"
  >
    ← Volver al panel
  </a>

  <h1 class="h3 fw-bold text-dark mb-1">
    Repasar preguntas falladas
  </h1>

  <p class="text-secondary small mb-4">
    Revisa las preguntas que fallaste en tus exámenes.
  </p>

  @if (error()) {
    <div class="alert alert-danger">{{ error() }}</div>
  } @else if (cargando()) {
    <p class="text-secondary">Cargando preguntas...</p>
  } @else if (preguntas().length === 0) {
    <p class="text-secondary">
      Todavía no tienes preguntas falladas.
    </p>
  } @else {
    @for (pregunta of preguntas(); track pregunta.id) {
      <div class="card border rounded-4 shadow-none mb-3">
        <div class="card-body p-4">
          <h2 class="h6 fw-semibold text-dark mb-3">
            {{ pregunta.enunciado }}
          </h2>

          @for (opcion of pregunta.opciones; track opcion.id) {
            <p
              class="mb-2"
              [class.text-success]="
                solucionesVisibles().includes(pregunta.id) &&
                opcion.correcta
              "
            >
              {{ opcion.texto }}
            </p>
          }

          <button
            type="button"
            class="btn btn-outline-primary rounded-3 mt-3"
            (click)="mostrarSolucion(pregunta.id)"
          >
            {{
              solucionesVisibles().includes(pregunta.id)
                ? 'Ocultar solución'
                : 'Mostrar solución'
            }}
          </button>

          @if (
            solucionesVisibles().includes(pregunta.id) &&
            pregunta.explicacion
          ) {
            <p class="text-secondary mt-3 mb-0">
              {{ pregunta.explicacion }}
            </p>
          }
        </div>
      </div>
    }
  }
</div>
```
