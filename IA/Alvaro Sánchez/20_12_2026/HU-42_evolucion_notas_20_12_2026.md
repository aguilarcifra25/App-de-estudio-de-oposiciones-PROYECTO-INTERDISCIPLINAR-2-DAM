# HU-42 · Mostrar evolución de notas

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 20 de diciembre de 2026

## Contexto y objetivo

Mostrar evolución de notas en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Crear GET /estadisticas/evolucion con las realizaciones enviadas del usuario ordenadas por fecha. Devolver puntuación obtenida y máxima mediante DTO. Integrar un gráfico de líneas en el panel Angular usando Chart.js y convertir las puntuaciones a una escala de 0 a 10.

## Resultado documentado

Se añadió el endpoint de evolución y se integró el gráfico en el panel de estadísticas.

## Comprobación propuesta

Revisar el gráfico con varias notas y con una cuenta sin realizaciones enviadas.

## Prompt de diseño formulado

Diseña una tarjeta de evolución de notas para el panel de OpoBase. Incluye un gráfico de líneas con fechas y notas sobre 10, y un mensaje cuando no haya datos. Usa la tipografía y los colores de la aplicación.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### EvolucionNotaDto.java

El DTO recoge el nombre del test, la fecha y las puntuaciones necesarias para representar la evolución.

Código del proyecto en el commit 49892ce.

```java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Realizacion;

import java.math.BigDecimal;
import java.time.Instant;

public record EvolucionNotaDto(
        String testNombre,
        Instant fechaEnvio,
        BigDecimal puntuacionObtenida,
        BigDecimal puntuacionMaxima
) {
    public static EvolucionNotaDto from(Realizacion r) {
        return new EvolucionNotaDto(
                r.getTest().getNombre(),
                r.getFechaEnvio(),
                r.getPuntuacionObtenida(),
                r.getPuntuacionMaxima()
        );
    }
}
```

### RealizacionService.java

Consulta las realizaciones enviadas en orden de fecha y convierte sus datos en DTO.

Código del proyecto en el commit 49892ce.

```java
    @Transactional(readOnly = true)
    public List<EvolucionNotaDto> evolucion(Long usuarioId) {
        return realizacionRepository
                .findByUsuarioIdAndEstadoOrderByFechaEnvioAsc(
                        usuarioId,
                        Estado.ENVIADA
                )
                .stream()
                .map(EvolucionNotaDto::from)
                .toList();
    }
```

### RealizacionController.java

Este método conecta la operación evolucion con la lógica del proyecto.

Código del proyecto en el commit 49892ce.

```java
    @GetMapping("/estadisticas/evolucion")
    public ResponseEntity<List<EvolucionNotaDto>> evolucion() {
        return ResponseEntity.ok(
                realizacionService.evolucion(usuarioActualId())
        );
    }
```

### estadisticas-evolucion.ts

El servicio Angular consulta las notas de evolución mediante la API.

Código del proyecto en el commit 49892ce.

```typescript
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { EvolucionNota } from '../interfaces/evolucion-nota';

@Injectable({
  providedIn: 'root',
})
export class EstadisticasEvolucionService {
  private readonly http = inject(HttpClient);

  getEvolucion(): Observable<EvolucionNota[]> {
    return this.http.get<EvolucionNota[]>(
      `${environment.apiUrl}/estadisticas/evolucion`,
    );
  }
}
```

### evolucion-notas.ts

El componente transforma las notas recibidas para dibujar el gráfico de líneas.

Código del proyecto en el commit 49892ce.

```typescript
import { Component, OnInit, inject, signal } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { ChartData, ChartOptions } from 'chart.js';
import { EstadisticasEvolucionService } from '../../../services/estadisticas-evolucion';
import { ApiError } from '../../../interfaces/problem-detail';

@Component({
  selector: 'app-evolucion-notas',
  imports: [BaseChartDirective],
  templateUrl: './evolucion-notas.html',
})
export class EvolucionNotas implements OnInit {
  private readonly service = inject(EstadisticasEvolucionService);

  readonly hayDatos = signal(false);
  readonly error = signal<string | null>(null);

  readonly datos = signal<ChartData<'line'>>({
    labels: [],
    datasets: [],
  });

  readonly opciones: ChartOptions<'line'> = {
    responsive: true,
    scales: {
      y: {
        min: 0,
        max: 10,
      },
    },
  };

  ngOnInit(): void {
    this.service.getEvolucion().subscribe({
      next: (notas) => {
        this.hayDatos.set(notas.length > 0);

        this.datos.set({
          labels: notas.map((nota) =>
            new Date(nota.fechaEnvio).toLocaleDateString('es-ES'),
          ),
          datasets: [
            {
              label: 'Nota sobre 10',
              data: notas.map((nota) =>
                nota.puntuacionMaxima > 0
                  ? Number(
                      (
                        (nota.puntuacionObtenida / nota.puntuacionMaxima) * 10
                      ).toFixed(2),
                    )
                  : 0,
              ),
              borderColor: '#2563eb',
              backgroundColor: '#2563eb',
              tension: 0.2,
            },
          ],
        });
      },
      error: (error: ApiError) => this.error.set(error.mensaje),
    });
  }
}
```

### evolucion-notas.html

La plantilla presenta el gráfico cuando hay datos y un mensaje cuando todavía no hay notas.

Código del proyecto en el commit 49892ce.

```html
@if (error()) {
  <p class="text-danger small">{{ error() }}</p>
} @else if (hayDatos()) {
  <canvas
    baseChart
    [type]="'line'"
    [data]="datos()"
    [options]="opciones"
  ></canvas>
} @else {
  <p class="text-secondary small mb-0">
    Todavía no tienes notas disponibles.
  </p>
}
```
