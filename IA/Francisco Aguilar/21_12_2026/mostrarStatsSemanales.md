Toma el rol de un experto en Spring Boot y ayudame a hacer el controller y service para tener estadisticas de mis test realizados por semana

¡Perfecto! Basándome en la estructura y convenciones de tu proyecto en Spring Boot (com.salesianos.dam.oposiciones), aquí tienes una propuesta limpia y lista para integrar del DTO, Repository, Service y Controller para obtener las estadísticas de tus tests realizados agrupados por semana.

Como en tu proyecto ya usas Java Records para los DTOs, Lombok (@RequiredArgsConstructor) y la entidad Realizacion asociada a usuario y estado, he mantenido exactamente ese mismo estilo.

1. DTO de respuesta (TestsPorSemanaDto.java)
Crea este record en tu paquete de DTOs (por ejemplo, com.salesianos.dam.oposiciones.dto.estadistica):

Java
package com.salesianos.dam.oposiciones.dto.estadistica;

public record TestsPorSemanaDto(
        Integer anio,
        Integer semana,
        Long totalTests,
        Double notaMedia
) {}
2. Repository (EstadisticasTestRepository.java)
Añade esta consulta JPQL a tu EstadisticasTestRepository.

Nota importante sobre JPQL: Hibernate 6+ soporta EXTRACT(YEAR FROM ...) y EXTRACT(WEEK FROM ...), pero el nombre exacto del campo de fecha en tu entidad Realizacion puede ser fechaFin, fechaRealizacion o fechaCreacion. Cámbialo si se llama distinto en tu modelo.

Java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {

    // ... tu método calcularNotaMediaPorEtiqueta actual ...

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(
                CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer),
                CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer),
                COUNT(r.id),
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)
            )
            FROM Realizacion r
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.fechaFin >= :desde
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin)
            ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC
            """)
    List<TestsPorSemanaDto> obtenerTestsPorSemana(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado,
            @Param("desde") LocalDateTime desde
    );
}
(Si usas Instant en lugar de LocalDateTime en Realizacion, cambia el tipo del parámetro desde a Instant).

3. Service (TestService.java o EstadisticasTestService.java)
En tu servicio (veo en tus logs que inyectas EstadisticasTestRepository dentro de TestService), añade el método que recibe el ID del usuario y el número de semanas que quieres consultar hacia atrás (por ejemplo, las últimas 8 semanas por defecto):

Java
public List<TestsPorSemanaDto> obtenerTestsPorSemana(Long usuarioId, int semanas) {
    LocalDateTime desde = LocalDateTime.now().minusWeeks(semanas);
    // Sustituye Estado.FINALIZADO por el valor exacto de tu enum Estado (ej. COMPLETADO, CORREGIDO...)
    return estadisticasTestRepository.obtenerTestsPorSemana(
            usuarioId,
            Estado.FINALIZADO,
            desde
    );
}
4. Controller (EstadisticasTestController.java)
En tu EstadisticasTestController[cite: 1], expón el endpoint GET:

Java
package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticasTestController {

    private final TestService testService;

    @GetMapping("/tests-por-semana")
    public List<TestsPorSemanaDto> getTestsPorSemana(
            @AuthenticationPrincipal Usuario usuario,
            @RequestParam(defaultValue = "8") int semanas
    ) {
        return testService.obtenerTestsPorSemana(usuario.getId(), semanas);
    }
}
(Si en tu proyecto en lugar de @AuthenticationPrincipal Usuario usuario usas Principal o un Long usuarioId por @PathVariable, solo tienes que ajustar esa línea).

¿Qué te devolverá este endpoint?
Al llamar a GET /estadisticas/tests-por-semana?semanas=8 recibirás un JSON limpio y listo para pintar en gráficas (como Chart.js o Recharts en Angular):

JSON

Tree

Código

[

Copy path

0
:
{

Copy path
anio
:
2026

Copy path
semana
:
49

Copy path
totalTests
:
5

Copy path
notaMedia
:
7.4

Copy path

1
:
{

Copy path
anio
:
2026

Copy path
semana
:
50

Copy path
totalTests
:
8

Copy path
notaMedia
:
8.15

Copy path
Si me confirmas cómo se llama exactamente el campo de fecha y el valor del enum Estado en tu entidad Realizacion, te lo ajusto al milímetro.

Otro compañero ya habia creado esta clase package com.salesianos.dam.oposiciones.repo;



import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;

import com.salesianos.dam.oposiciones.model.Estado;

import com.salesianos.dam.oposiciones.model.Test;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;



import java.util.List;



public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {



@Query("""

SELECT new com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto(

e.id,

e.nombre,

AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0),

COUNT(r.id)

)

FROM Realizacion r

JOIN r.test t

JOIN t.etiquetas e

WHERE r.usuario.id = :usuarioId

AND r.estado = :estado

AND r.puntuacionMaxima > 0

AND r.puntuacionObtenida IS NOT NULL

GROUP BY e.id, e.nombre

ORDER BY e.nombre ASC

""")

List<EtiquetaNotaMediaDto> calcularNotaMediaPorEtiqueta(

@Param("usuarioId") Long usuarioId,

@Param("estado") Estado estado

);

}

¡Genial! Como tu compañero ya tiene creado EstadisticasTestRepository con la consulta de nota media por etiqueta (calcularNotaMediaPorEtiqueta), lo mejor es reutilizar ese mismo repositorio y añadir ahí tu nueva consulta para las estadísticas por semana, evitando duplicar repositorios.

Además, como ya vimos en los logs del proyecto, EstadisticasTestRepository se está inyectando en TestService y este en EstadisticasTestController. Aquí tienes exactamente qué añadir en cada archivo para integrarlo sin romper nada de lo de tu compañero:

1. DTO de respuesta (TestsPorSemanaDto.java)
Créalo en el mismo paquete de DTOs de estadísticas (por ejemplo, com.salesianos.dam.oposiciones.dto.estadistica):

Java
package com.salesianos.dam.oposiciones.dto.estadistica;

public record TestsPorSemanaDto(
        Integer anio,
        Integer semana,
        Long totalTests,
        Double notaMedia
) {}
2. Añadir la consulta en EstadisticasTestRepository.java
Deja intacto el método calcularNotaMediaPorEtiqueta de tu compañero y añade obtenerTestsPorSemana justo debajo:

Java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto(
                e.id,
                e.nombre,
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0),
                COUNT(r.id)
            )
            FROM Realizacion r
            JOIN r.test t
            JOIN t.etiquetas e
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY e.id, e.nombre
            ORDER BY e.nombre ASC
            """)
    List<EtiquetaNotaMediaDto> calcularNotaMediaPorEtiqueta(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado
    );

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(
                CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer),
                CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer),
                COUNT(r.id),
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)
            )
            FROM Realizacion r
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.fechaFin >= :desde
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin)
            ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC
            """)
    List<TestsPorSemanaDto> obtenerTestsPorSemana(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado,
            @Param("desde") LocalDateTime desde
    );
}
Dos detalles a revisar con tu entidad Realizacion:

Asegúrate de que el campo de fecha se llame fechaFin (y sea LocalDateTime). Si se llama distinto, cámbialo en la query.

En Hibernate 7 (que es el que usa tu proyecto en Spring Boot 4), si la validación del CAST(... AS double) da algún problema al arrancar, cámbialo a Double con mayúscula (CAST(r.puntuacionObtenida AS Double)).

3. Añadir el método en TestService.java
Como TestService ya tiene inyectado estadisticasTestRepository, solo tienes que añadir este método:

Java
@Transactional(readOnly = true)
public List<TestsPorSemanaDto> obtenerTestsPorSemana(Long usuarioId, int semanas) {
    LocalDateTime desde = LocalDateTime.now().minusWeeks(semanas);
    // Usa el valor exacto de tu enum Estado (ej. Estado.FINALIZADO, Estado.COMPLETADO...)
    return estadisticasTestRepository.obtenerTestsPorSemana(
            usuarioId,
            Estado.FINALIZADO,
            desde
    );
}
4. Añadir el endpoint en EstadisticasTestController.java
Añade el @GetMapping en el EstadisticasTestController existente:

Java
@GetMapping("/tests-por-semana")
public ResponseEntity<List<TestsPorSemanaDto>> getTestsPorSemana(
        @AuthenticationPrincipal Usuario usuario,
        @RequestParam(defaultValue = "8") int semanas
) {
    return ResponseEntity.ok(testService.obtenerTestsPorSemana(usuario.getId(), semanas));
}
Con esto ya tienes ambos tipos de estadísticas conviviendo de forma ordenada en la misma clase EstadisticasTestRepository, TestService y EstadisticasTestController. Si quieres que lo adapte al nombre exacto de tu campo de fecha o del enum Estado, pásame tu clase Realizacion y lo dejamos exacto.

Ahora toma el rol de un experto en Angular y aplica en el apartado de actividad semanal de mi perfil la consulta de spring

¡Vamos con ello! Analizando tu arquitectura en Angular, veo que ya tienes UsuarioPerfilPage con la pestaña ESTADISTICAS que renderiza el componente PanelEstadisticasPage (../../realizaciones/panel-estadisticas-page/panel-estadisticas-page), y sigues un patrón muy limpio de componentes standalone, inject(), Signals y environment.apiUrl.

Para integrar la consulta GET /estadisticas/tests-por-semana?semanas=8 de Spring Boot en el apartado de actividad semanal de tu perfil, aquí tienes las 4 piezas listas para copiar y pegar:

1. Interfaz (src/app/interfaces/estadistica.ts)
Alineada al milímetro con el record TestsPorSemanaDto de tu backend:

TypeScript
/**
 * DTO de respuesta de GET /estadisticas/tests-por-semana
 */
export interface TestsPorSemana {
  anio: number;
  semana: number;
  totalTests: number;
  notaMedia: number;
}
2. Servicio (src/app/services/estadisticas.service.ts)
Reutilizando environment.apiUrl y HttpParams, igual que en tus otros servicios:

TypeScript
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TestsPorSemana } from '../interfaces/estadistica';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class EstadisticasService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/estadisticas`;

  /**
   * Obtiene los tests realizados agrupados por semana.
   * @param semanas Número de semanas hacia atrás (por defecto 8).
   */
  getTestsPorSemana(semanas = 8): Observable<TestsPorSemana[]> {
    const params = new HttpParams().set('semanas', semanas);
    return this.http.get<TestsPorSemana[]>(`${this.apiUrl}/tests-por-semana`, { params });
  }
}
3. Lógica en PanelEstadisticasPage (panel-estadisticas-page.ts)
Como este componente es el que se muestra dentro de la pestaña de estadísticas en UsuarioPerfilPage, añadimos la carga reactiva con Signals, el selector de rango (4, 8 o 12 semanas) y los cálculos derivados con computed() para pintar una gráfica de barras CSS sin depender de librerías externas:

TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EstadisticasService } from '../../../services/estadisticas.service';
import { TestsPorSemana } from '../../../interfaces/estadistica';

@Component({
  selector: 'app-panel-estadisticas-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './panel-estadisticas-page.html',
  styleUrl: './panel-estadisticas-page.css',
})
export class PanelEstadisticasPage implements OnInit {
  private readonly estadisticasService = inject(EstadisticasService);

  // Estado reactivo de la actividad semanal
  readonly semanasSeleccionadas = signal<number>(8);
  readonly actividadSemanal = signal<TestsPorSemana[]>([]);
  readonly cargandoActividad = signal<boolean>(false);
  readonly errorActividad = signal<string | null>(null);

  // Máximo de tests en una semana para escalar la altura de las barras
  readonly maxTestsSemana = computed(() => {
    const lista = this.actividadSemanal();
    if (lista.length === 0) return 1;
    return Math.max(...lista.map((item) => item.totalTests), 1);
  });

  // Total acumulado en el periodo seleccionado
  readonly totalTestsPeriodo = computed(() =>
    this.actividadSemanal().reduce((acc, item) => acc + item.totalTests, 0)
  );

  // Nota media ponderada del periodo
  readonly notaMediaPeriodo = computed(() => {
    const lista = this.actividadSemanal();
    const total = this.totalTestsPeriodo();
    if (lista.length === 0 || total === 0) return 0;

    const sumaPonderada = lista.reduce(
      (acc, item) => acc + item.notaMedia * item.totalTests,
      0
    );
    return sumaPonderada / total;
  });

  ngOnInit(): void {
    this.cargarActividadSemanal();
  }

  cargarActividadSemanal(): void {
    this.cargandoActividad.set(true);
    this.errorActividad.set(null);

    this.estadisticasService
      .getTestsPorSemana(this.semanasSeleccionadas())
      .subscribe({
        next: (datos) => {
          this.actividadSemanal.set(datos);
          this.cargandoActividad.set(false);
        },
        error: (err) => {
          console.error('Error al cargar actividad semanal:', err);
          this.errorActividad.set('No se pudo cargar la actividad semanal.');
          this.cargandoActividad.set(false);
        },
      });
  }

  cambiarRangoSemanas(semanas: number): void {
    if (this.semanasSeleccionadas() === semanas) return;
    this.semanasSeleccionadas.set(semanas);
    this.cargarActividadSemanal();
  }

  calcularAlturaBarra(totalTests: number): number {
    return Math.max((totalTests / this.maxTestsSemana()) * 100, 6);
  }
}
4. Plantilla HTML (panel-estadisticas-page.html)
Aquí tienes el bloque de Actividad semanal con clases de Bootstrap y la nueva sintaxis de control de flujo de Angular (@if, @for):

HTML
<section class="card border-0 shadow-sm mt-4">
  <div class="card-body">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
      <div>
        <h5 class="card-title mb-0 fw-semibold">Actividad semanal</h5>
        <small class="text-muted">
          Tests completados y nota media en las últimas {{ semanasSeleccionadas() }} semanas
        </small>
      </div>

      <!-- Selector de rango -->
      <div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">
        @for (rango of [4, 8, 12]; track rango) {
          <button
            type="button"
            class="btn"
            [class.btn-primary]="semanasSeleccionadas() === rango"
            [class.btn-outline-primary]="semanasSeleccionadas() !== rango"
            (click)="cambiarRangoSemanas(rango)"
          >
            {{ rango }} sem.
          </button>
        }
      </div>
    </div>

    <!-- Estados de carga y error -->
    @if (cargandoActividad()) {
      <div class="text-center py-4 text-muted">
        <div class="spinner-border spinner-border-sm me-2" role="status"></div>
        Cargando actividad semanal...
      </div>
    } @else if (errorActividad()) {
      <div class="alert alert-danger mb-0" role="alert">
        {{ errorActividad() }}
      </div>
    } @else if (actividadSemanal().length === 0) {
      <div class="text-center py-4 text-muted">
        Aún no hay tests completados en este periodo.
      </div>
    } @else {
      <!-- Resumen rápido -->
      <div class="d-flex gap-4 mb-4 small">
        <div>
          <span class="text-muted d-block">Total tests</span>
          <strong class="fs-5">{{ totalTestsPeriodo() }}</strong>
        </div>
        <div>
          <span class="text-muted d-block">Nota media</span>
          <strong class="fs-5">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>
        </div>
      </div>

      <!-- Gráfica de barras -->
      <div class="d-flex align-items-end justify-content-around gap-2" style="height: 180px;">
        @for (item of actividadSemanal(); track item.anio + '-' + item.semana) {
          <div class="d-flex flex-column align-items-center h-100 flex-grow-1" style="max-width: 72px;">
            <small class="text-muted mb-1">{{ item.totalTests }}</small>
            <div class="w-100 flex-grow-1 d-flex align-items-end">
              <div
                class="w-100 rounded-top bg-primary"
                [style.height.%]="calcularAlturaBarra(item.totalTests)"
                [title]="'Semana ' + item.semana + '/' + item.anio + ' — ' + item.totalTests + ' tests · Nota media: ' + (item.notaMedia | number: '1.1-2')"
              ></div>
            </div>
            <small class="text-muted mt-2">S{{ item.semana }}</small>
          </div>
        }
      </div>
    }
  </div>
</section>
Tip: Tu jwtInterceptor adjuntará automáticamente el token Bearer en la llamada a /estadisticas/tests-por-semana, así que Spring Boot recibirá al usuario autenticado directamente en @AuthenticationPrincipal Usuario usuario sin que tengas que pasar ningún usuarioId desde Angular.

Si ya tienes un componente aparte para la actividad semanal o usas una librería de gráficas (como Chart.js / ng2-charts o ECharts), dímelo y te adapto este mismo código en un momento.

creo que las otras cosas de estadisticas estan directamente en el .ts del perfil

¡Buen ojo! En el usuario-perfil-page.ts que tienes en el cuaderno, PanelEstadisticasPage estaba incluido como componente hijo en imports, pero si las otras estadísticas (o el apartado de actividad semanal) las estás llevando directamente en usuario-perfil-page.ts, puedes integrar la consulta de Spring Boot allí mismo sin necesidad de tocar otro componente.

Aquí tienes tu usuario-perfil-page.ts completo y listo para reemplazar, manteniendo todo lo que ya tenías (editar perfil, actualización de JWT y cambio de contraseña) y añadiendo la carga de la actividad semanal:

usuario-perfil-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { EstadisticasService } from '../../../services/estadisticas.service';
import { Usuario } from '../../../interfaces/usuario';
import { TestsPorSemana } from '../../../interfaces/estadistica';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { CambiarPassword } from '../cambiar-password/cambiar-password';

@Component({
  selector: 'app-usuario-perfil-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, PanelEstadisticasPage, CambiarPassword],
  templateUrl: './usuario-perfil-page.html',
})
export class UsuarioPerfilPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);
  private readonly estadisticasService = inject(EstadisticasService);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  // Estado de la actividad semanal (Spring Boot: GET /estadisticas/tests-por-semana)
  readonly semanasSeleccionadas = signal<number>(8);
  readonly actividadSemanal = signal<TestsPorSemana[]>([]);
  readonly cargandoActividad = signal<boolean>(false);
  readonly errorActividad = signal<string | null>(null);

  readonly maxTestsSemana = computed(() => {
    const lista = this.actividadSemanal();
    if (lista.length === 0) return 1;
    return Math.max(...lista.map((item) => item.totalTests), 1);
  });

  readonly totalTestsPeriodo = computed(() =>
    this.actividadSemanal().reduce((acc, item) => acc + item.totalTests, 0)
  );

  readonly notaMediaPeriodo = computed(() => {
    const lista = this.actividadSemanal();
    const total = this.totalTestsPeriodo();
    if (lista.length === 0 || total === 0) return 0;

    const sumaPonderada = lista.reduce(
      (acc, item) => acc + item.notaMedia * item.totalTests,
      0
    );
    return sumaPonderada / total;
  });

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuario.set(u),
      error: (err) => console.error('Error al cargar el perfil:', err),
    });

    this.cargarActividadSemanal();
  }

  // --- Actividad semanal ---
  cargarActividadSemanal(): void {
    this.cargandoActividad.set(true);
    this.errorActividad.set(null);

    this.estadisticasService
      .getTestsPorSemana(this.semanasSeleccionadas())
      .subscribe({
        next: (datos) => {
          this.actividadSemanal.set(datos);
          this.cargandoActividad.set(false);
        },
        error: (err) => {
          console.error('Error al cargar actividad semanal:', err);
          this.errorActividad.set('No se pudo cargar la actividad semanal.');
          this.cargandoActividad.set(false);
        },
      });
  }

  cambiarRangoSemanas(semanas: number): void {
    if (this.semanasSeleccionadas() === semanas) return;
    this.semanasSeleccionadas.set(semanas);
    this.cargarActividadSemanal();
  }

  calcularAlturaBarra(totalTests: number): number {
    return Math.max((totalTests / this.maxTestsSemana()) * 100, 6);
  }

  // --- Edición de perfil y contraseña ---
  abrirModalEditar(): void {
    const actual = this.usuario();
    if (!actual) return;

    this.perfilForm.reset({
      nombre: actual.nombre,
      email: actual.email,
    });
    this.errorPerfil.set(null);
    this.exitoPerfil.set(null);
    this.mostrarModalEditar.set(true);
  }

  cerrarModalEditar(): void {
    this.mostrarModalEditar.set(false);
    this.errorPerfil.set(null);
  }

  guardarPerfil(): void {
    if (this.perfilForm.invalid) {
      this.perfilForm.markAllAsTouched();
      return;
    }

    this.guardandoPerfil.set(true);
    this.errorPerfil.set(null);
    this.exitoPerfil.set(null);

    const payload = this.perfilForm.getRawValue();

    this.usuarioService.updateMe(payload).subscribe({
      next: (res) => {
        if (res.token) {
          if (localStorage.getItem('jwt_token')) {
            localStorage.setItem('jwt_token', res.token);
          } else {
            sessionStorage.setItem('jwt_token', res.token);
          }
        }
        this.usuario.set(res.usuario);
        this.guardandoPerfil.set(false);
        this.exitoPerfil.set('Tus datos se han actualizado correctamente.');
        this.cerrarModalEditar();
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoPerfil.set(false);
        if (err.status === 409) {
          this.errorPerfil.set(
            err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.'
          );
        } else {
          this.errorPerfil.set('No se pudieron actualizar tus datos. Inténtalo de nuevo.');
        }
      },
    });
  }

  abrirModalPassword(): void {
    this.mostrarModalPassword.set(true);
  }

  cerrarModalPassword(): void {
    this.mostrarModalPassword.set(false);
  }
}
En usuario-perfil-page.html
Dentro del bloque @if (pestanaActiva() === 'ESTADISTICAS'), solo tienes que pegar el HTML de la tarjeta de Actividad semanal que te pasé en el mensaje anterior justo debajo (o en lugar) de <app-panel-estadisticas-page />.

Si además quieres que te revise cómo encaja con el resto de tus estadísticas en el perfil, pégame tu usuario-perfil-page.html y lo dejamos exacto.

dame el .html

Aquí tienes tu usuario-perfil-page.html completo, manteniendo la estructura de cabecera, pestañas y tarjeta de Mis datos con los modales de edición de perfil y cambio de contraseña, y añadiendo el bloque de Actividad semanal conectado al usuario-perfil-page.ts del paso anterior:

HTML
<div class="container py-4">
  <!-- Cabecera del perfil -->
  <div class="d-flex align-items-center gap-3 mb-4">
    <div
      class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"
      style="width: 52px; height: 52px;"
    >
      {{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}
    </div>
    <div>
      <h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>
      <p class="text-secondary small mb-0">{{ usuario()?.email }}</p>
    </div>
  </div>

  <!-- Navegación por pestañas -->
  <ul class="nav nav-tabs mb-4">
    <li class="nav-item">
      <button
        type="button"
        class="nav-link"
        [class.active]="pestanaActiva() === 'ESTADISTICAS'"
        (click)="pestanaActiva.set('ESTADISTICAS')"
      >
        Estadísticas
      </button>
    </li>
    <li class="nav-item">
      <button
        type="button"
        class="nav-link"
        [class.active]="pestanaActiva() === 'DATOS'"
        (click)="pestanaActiva.set('DATOS')"
      >
        Mis datos
      </button>
    </li>
  </ul>

  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />

    <!-- Actividad semanal (GET /estadisticas/tests-por-semana) -->
    <section class="card border-0 shadow-sm rounded-3 mt-4">
      <div class="card-body p-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
          <div>
            <h2 class="h5 fw-semibold text-dark mb-0">Actividad semanal</h2>
            <small class="text-secondary">
              Tests completados y nota media en las últimas {{ semanasSeleccionadas() }} semanas
            </small>
          </div>

          <div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">
            @for (rango of [4, 8, 12]; track rango) {
              <button
                type="button"
                class="btn"
                [class.btn-primary]="semanasSeleccionadas() === rango"
                [class.btn-outline-primary]="semanasSeleccionadas() !== rango"
                (click)="cambiarRangoSemanas(rango)"
              >
                {{ rango }} sem.
              </button>
            }
          </div>
        </div>

        @if (cargandoActividad()) {
          <div class="text-center py-4 text-secondary small">
            <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
            Cargando actividad semanal...
          </div>
        } @else if (errorActividad()) {
          <div class="alert alert-danger mb-0 small" role="alert">
            {{ errorActividad() }}
          </div>
        } @else if (actividadSemanal().length === 0) {
          <div class="text-center py-4 text-secondary small">
            Aún no hay tests completados en este periodo.
          </div>
        } @else {
          <!-- Resumen rápido del periodo -->
          <div class="d-flex gap-4 mb-4 small">
            <div>
              <span class="text-secondary d-block">Total tests</span>
              <strong class="fs-5 text-dark">{{ totalTestsPeriodo() }}</strong>
            </div>
            <div>
              <span class="text-secondary d-block">Nota media</span>
              <strong class="fs-5 text-dark">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>
            </div>
          </div>

          <!-- Gráfica de barras -->
          <div class="d-flex align-items-end justify-content-around gap-2" style="height: 180px;">
            @for (item of actividadSemanal(); track item.anio + '-' + item.semana) {
              <div
                class="d-flex flex-column align-items-center h-100 flex-grow-1"
                style="max-width: 72px;"
              >
                <small class="text-secondary mb-1">{{ item.totalTests }}</small>
                <div class="w-100 flex-grow-1 d-flex align-items-end">
                  <div
                    class="w-100 rounded-top bg-primary"
                    [style.height.%]="calcularAlturaBarra(item.totalTests)"
                    [title]="
                      'Semana ' +
                      item.semana +
                      '/' +
                      item.anio +
                      ' — ' +
                      item.totalTests +
                      ' tests · Nota media: ' +
                      (item.notaMedia | number: '1.1-2')
                    "
                  ></div>
                </div>
                <small class="text-secondary mt-2">S{{ item.semana }}</small>
              </div>
            }
          </div>
        }
      </div>
    </section>
  } @else {
    <!-- Pestaña Mis datos -->
    <div class="card border-0 shadow-sm rounded-3">
      <div class="card-body p-4">
        @if (exitoPerfil()) {
          <div class="alert alert-success py-2 small mb-3" role="alert">
            {{ exitoPerfil() }}
          </div>
        }

        <div class="row g-3 align-items-center">
          <div class="col-md-4">
            <label class="text-secondary small d-block">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-4">
            <label class="text-secondary small d-block">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
          <div class="col-md-4">
            <label class="text-secondary small d-block">Contraseña</label>
            <div class="fw-semibold text-dark">{{ passwordEnmascarada() }}</div>
          </div>
        </div>

        <div class="d-flex flex-wrap gap-2 mt-4">
          <button
            type="button"
            class="btn btn-primary btn-sm rounded-3 px-3"
            (click)="abrirModalEditar()"
          >
            Editar datos
          </button>
          <button
            type="button"
            class="btn btn-outline-secondary btn-sm rounded-3 px-3"
            (click)="abrirModalPassword()"
          >
            Cambiar contraseña
          </button>
        </div>
      </div>
    </div>
  }
</div>

<!-- Modal para editar perfil -->
@if (mostrarModalEditar()) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <h2 class="modal-title h5 fw-bold">Editar mis datos</h2>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            (click)="cerrarModalEditar()"
          ></button>
        </div>

        <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
          <div class="modal-body">
            @if (errorPerfil()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorPerfil() }}
              </div>
            }

            <div class="mb-3">
              <label for="perfilNombre" class="form-label small fw-medium">Nombre</label>
              <input
                id="perfilNombre"
                type="text"
                class="form-control rounded-3"
                formControlName="nombre"
              />
            </div>

            <div class="mb-2">
              <label for="perfilEmail" class="form-label small fw-medium">Correo electrónico</label>
              <input
                id="perfilEmail"
                type="email"
                class="form-control rounded-3"
                formControlName="email"
              />
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-light rounded-3"
              (click)="cerrarModalEditar()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary rounded-3"
              [disabled]="guardandoPerfil()"
            >
              @if (guardandoPerfil()) {
                <span class="spinner-border spinner-border-sm me-1" role="status"></span>
              }
              Guardar cambios
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

<!-- Modal para cambiar contraseña -->
@if (mostrarModalPassword()) {
  <app-cambiar-password (cerrar)="cerrarModalPassword()" />
}
(Nota: si el @Output() de cierre en tu componente <app-cambiar-password /> se llama distinto a (cerrar), ajústalo al nombre que uses en su .ts.)

Cannot resolve method 'evolucion' in 'RealizacionService'

Ese error (Cannot resolve method 'evolucion' in 'RealizacionService') significa que en tu controller (por ejemplo, RealizacionController o EstadisticasTestController) estás llamando a realizacionService.evolucion(...), pero ese método todavía no está definido en tu clase RealizacionService.

Para solucionarlo, tienes dos opciones según dónde quieras mantener la lógica:

Opción 1: Añadir el método evolucion(...) en RealizacionService (si tu controller llama a realizacionService.evolucion(...))
Añade el método en com.salesianos.dam.oposiciones.service.RealizacionService (asegúrate de tener inyectado estadisticasTestRepository en esa clase):

Java
@Transactional(readOnly = true)
public List<TestsPorSemanaDto> evolucion(Long usuarioId, int semanas) {
    LocalDateTime desde = LocalDateTime.now().minusWeeks(semanas);
    // Usa el valor exacto de tu enum Estado (ej. Estado.FINALIZADO, Estado.COMPLETADO...)
    return estadisticasTestRepository.obtenerTestsPorSemana(
            usuarioId,
            Estado.FINALIZADO,
            desde
    );
}
Opción 2: Llamar a testService.obtenerTestsPorSemana(...) desde el controller
En tu proyecto ya tienes estadisticasTestRepository inyectado dentro de TestService. Si no quieres inyectar estadisticasTestRepository también en RealizacionService, cambia la llamada en tu controller para usar testService:

Java
return ResponseEntity.ok(
    testService.obtenerTestsPorSemana(usuario.getId(), semanas)
);
Si tu controller le pasa parámetros distintos a evolucion(...) (por ejemplo, un String email o un Long id), pégame esa línea del controller y te lo dejo exacto.

eso es nuevo o estaba

evolucion(...) es nuevo (no existía antes en tu RealizacionService), o al menos no coincide con el método que te propuse crear.

En los pasos anteriores de este chat, la consulta de tests por semana que definimos se llamaba:

obtenerTestsPorSemana(...) en TestService y en EstadisticasTestRepository.

No creamos ningún método llamado evolucion en RealizacionService, así que probablemente viene de un código anterior de tu proyecto (o de otro compañero) que ya intentaba llamar a realizacionService.evolucion(...) desde algún controlador.

Si me pegas la línea exacta del controller donde te sale ese error, te digo al momento si te conviene:

Crear evolucion(...) en RealizacionService.

O cambiar esa llamada para que use directamente testService.obtenerTestsPorSemana(...).

package com.salesianos.dam.oposiciones.controller;



import com.salesianos.dam.oposiciones.dto.EvolucionNotaDto;

import com.salesianos.dam.oposiciones.dto.PageResponse;

import com.salesianos.dam.oposiciones.dto.RealizacionDetalleDto;

import com.salesianos.dam.oposiciones.dto.RealizacionDto;

import com.salesianos.dam.oposiciones.dto.RepasoPreguntaDto;

import com.salesianos.dam.oposiciones.service.RealizacionService;

import com.salesianos.dam.oposiciones.service.UsuarioService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.bind.annotation.*;



import java.util.List;



@RestController

@RequiredArgsConstructor

public class RealizacionController {



private final RealizacionService realizacionService;

private final UsuarioService usuarioService;



@PostMapping("/tests/{testId}/realizaciones")

public ResponseEntity<RealizacionDetalleDto> crear(

@PathVariable Long testId

) {

RealizacionDetalleDto detalle =

realizacionService.crear(testId, usuarioActualId());



return ResponseEntity.status(HttpStatus.CREATED).body(detalle);

}



@PutMapping("/realizaciones/{id}/envio")

public ResponseEntity<RealizacionDto> enviar(

@PathVariable Long id

) {

RealizacionDto resultado =

realizacionService.enviar(id, usuarioActualId());



return ResponseEntity.ok(resultado);

}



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



@DeleteMapping("/realizaciones/{id}")

public ResponseEntity<Void> borrar(@PathVariable Long id) {

realizacionService.borrar(id, usuarioActualId());

return ResponseEntity.noContent().build();

}



private Long usuarioActualId() {

String email = SecurityContextHolder.getContext()

.getAuthentication()

.getName();



return usuarioService.buscarPorEmail(email).id();

}



@GetMapping("/realizaciones/{id}/repaso")

public ResponseEntity<List<RepasoPreguntaDto>> repasar(@PathVariable Long id) {

return ResponseEntity.ok(realizacionService.repasar(id, usuarioActualId()));

}


@GetMapping("/estadisticas/evolucion")

public ResponseEntity<List<EvolucionNotaDto>> evolucion() {

return ResponseEntity.ok(

realizacionService.evolucion(usuarioActualId())

);

}



}

¡Ahora está clarísimo! En tu RealizacionController ya existe un endpoint que probablemente añadió otro compañero (o de un commit/rama anterior):

Java
@GetMapping("/estadisticas/evolucion")
public ResponseEntity<List<EvolucionNotaDto>> evolucion() {
    return ResponseEntity.ok(
            realizacionService.evolucion(usuarioActualId())
    );
}
El error Cannot resolve method 'evolucion' in 'RealizacionService' salta simplemente porque en RealizacionController se llama a realizacionService.evolucion(usuarioActualId()), pero ese método falta en RealizacionService.java.

Tienes dos caminos, según si necesitas mantener ese endpoint:

1. Si no lo necesitas o fue un resto de prueba / merge
Puedes borrar ese método @GetMapping("/estadisticas/evolucion") (y su import EvolucionNotaDto) de RealizacionController y quedarte solo con tu endpoint @GetMapping("/estadisticas/tests-por-semana") que ya funciona en EstadisticasTestController.

2. Si sí quieres que compile y funcione ese endpoint
Solo tienes que añadir el método evolucion(Long usuarioId) dentro de tu RealizacionService (por ejemplo, devolviendo la evolución de notas o una lista vacía temporalmente si aún no lo tenéis terminado):

Java
@Transactional(readOnly = true)
public List<EvolucionNotaDto> evolucion(Long usuarioId) {
    // Aquí iría la consulta al repositorio que devuelva List<EvolucionNotaDto>
    return List.of();
}
(Si quieres que te haga la query real para evolucion, pásame tu clase EvolucionNotaDto y el nombre del repositorio de Realizacion y te lo dejo hecho).

Además, en tu RealizacionController tienes el método helper usuarioActualId(), que puedes reutilizar exactamente igual si quieres añadir algún otro endpoint de estadísticas ahí.

"C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe" -XX:TieredStopAtLevel=1 -Dspring.output.ansi.enabled=always "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA\lib\idea_rt.jar=64649" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-h2console\4.2.0\spring-boot-h2console-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot\4.2.0\spring-boot-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-core\7.1.0\spring-core-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\commons-logging\commons-logging\1.4.0\commons-logging-1.4.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jspecify\jspecify\1.0.1\jspecify-1.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-context\7.1.0\spring-context-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-expression\7.1.0\spring-expression-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-observation\1.18.0\micrometer-observation-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-commons\1.18.0\micrometer-commons-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\4.2.0\spring-boot-starter-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter\4.2.0\spring-boot-starter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-logging\4.2.0\spring-boot-starter-logging-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-classic\1.6.6\logback-classic-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-core\1.6.6\logback-core-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.26.1\log4j-to-slf4j-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-api\2.26.1\log4j-api-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\jul-to-slf4j\2.0.20\jul-to-slf4j-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\4.2.0\spring-boot-autoconfigure-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\annotation\jakarta.annotation-api\3.0.0\jakarta.annotation-api-3.0.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\yaml\snakeyaml\2.7\snakeyaml-2.7.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\4.2.0\spring-boot-starter-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\zaxxer\HikariCP\7.1.0\HikariCP-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\slf4j-api\2.0.20\slf4j-api-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-jpa\4.2.0\spring-boot-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-commons\4.2.0\spring-boot-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-persistence\4.2.0\spring-boot-persistence-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-commons\4.2.0\spring-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-hibernate\4.2.0\spring-boot-hibernate-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jpa\4.2.0\spring-boot-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.2.0\jakarta.persistence-api-3.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\orm\hibernate-core\7.4.15.Final\hibernate-core-7.4.15.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\models\hibernate-models\1.1.2\hibernate-models-1.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.9\jaxb-runtime-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.9\jaxb-core-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\txw2\4.0.9\txw2-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-orm\7.1.0\spring-orm-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-jpa\4.2.0\spring-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-tx\7.1.0\spring-tx-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aspects\7.1.0\spring-aspects-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\aspectj\aspectjweaver\1.9.27\aspectjweaver-1.9.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jdbc\4.2.0\spring-boot-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-sql\4.2.0\spring-boot-sql-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-transaction\4.2.0\spring-boot-transaction-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-jdbc\7.1.0\spring-jdbc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-security\4.2.0\spring-boot-starter-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-security\4.2.0\spring-boot-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-config\7.2.0\spring-security-config-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-core\7.2.0\spring-security-core-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-crypto\7.2.0\spring-security-crypto-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-web\7.2.0\spring-security-web-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aop\7.1.0\spring-aop-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-beans\7.1.0\spring-beans-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-validation\4.2.0\spring-boot-starter-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-validation\4.2.0\spring-boot-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\11.0.27\tomcat-embed-el-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\validator\hibernate-validator\9.1.6.Final\hibernate-validator-9.1.6.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\validation\jakarta.validation-api\3.1.1\jakarta.validation-api-3.1.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jboss\logging\jboss-logging\3.6.3.Final\jboss-logging-3.6.3.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\classmate\1.8.0\classmate-1.8.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-webmvc\4.2.0\spring-boot-starter-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jackson\4.2.0\spring-boot-starter-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jackson\4.2.0\spring-boot-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-databind\3.1.8\jackson-databind-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-core\3.1.8\jackson-core-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\4.2.0\spring-boot-starter-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat-runtime\4.2.0\spring-boot-starter-tomcat-runtime-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\11.0.27\tomcat-embed-core-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\11.0.27\tomcat-embed-websocket-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-tomcat\4.2.0\spring-boot-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-http-converter\4.2.0\spring-boot-http-converter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-web\7.1.0\spring-web-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-webmvc\4.2.0\spring-boot-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-servlet\4.2.0\spring-boot-servlet-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-webmvc\7.1.0\spring-webmvc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\postgresql\postgresql\42.7.14\postgresql-42.7.14.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\checkerframework\checker-qual\3.55.1\checker-qual-3.55.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\projectlombok\lombok\1.18.48\lombok-1.18.48.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.5\jakarta.xml.bind-api-4.0.5.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\net\bytebuddy\byte-buddy\1.18.17\byte-buddy-1.18.17.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-web-server\4.2.0\spring-boot-web-server-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-api\0.13.0\jjwt-api-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-impl\0.13.0\jjwt-impl-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-jackson\0.13.0\jjwt-jackson-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.21.8\jackson-databind-2.21.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.21\jackson-annotations-2.21.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.21.8\jackson-core-2.21.8.jar com.salesianos.dam.oposiciones.OposicionesApplication



. ____ _ __ _ _

/\\ / ___'_ __ _ _(_)_ __ __ _ \ \ \ \

( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \

\\/ ___)| |_)| | | | | || (_| | ) ) ) )

' |____| .__|_| |_|_| |_\__, | / / / /

=========|_|==============|___/=/_/_/_/



:: Spring Boot :: (v4.2.0)



2026-12-21T12:20:31.038+01:00 INFO 13720 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Starting OposicionesApplication using Java 25.0.4.1 with PID 13720 (C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes started by aguilar.cifra25_tria in C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones)

2026-12-21T12:20:31.041+01:00 INFO 13720 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : The following 1 profile is active: "dev"

2026-12-21T12:20:31.931+01:00 INFO 13720 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.

2026-12-21T12:20:32.040+01:00 INFO 13720 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 98 ms. Found 9 JPA repository interfaces.

2026-12-21T12:20:32.616+01:00 INFO 13720 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat initialized with port 8080 (http)

2026-12-21T12:20:32.630+01:00 INFO 13720 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Starting service [Tomcat]

2026-12-21T12:20:32.631+01:00 INFO 13720 --- [oposiciones] [ main] o.apache.catalina.core.StandardEngine : Starting Servlet engine: [Apache Tomcat/11.0.27]

2026-12-21T12:20:32.691+01:00 INFO 13720 --- [oposiciones] [ main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1596 ms

2026-12-21T12:20:32.898+01:00 INFO 13720 --- [oposiciones] [ main] c.s.d.o.s.jwt.JwtAccessTokenService : Duración: 14400

2026-12-21T12:20:33.037+01:00 INFO 13720 --- [oposiciones] [ main] org.hibernate.orm.jpa : HHH008540: Processing PersistenceUnitInfo [name: default]

2026-12-21T12:20:33.093+01:00 INFO 13720 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000001: Hibernate ORM core version 7.4.15.Final

2026-12-21T12:20:33.553+01:00 INFO 13720 --- [oposiciones] [ main] o.s.o.j.p.SpringPersistenceUnitInfo : No LoadTimeWeaver setup: ignoring JPA class transformer

2026-12-21T12:20:33.592+01:00 INFO 13720 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Starting...

2026-12-21T12:20:33.776+01:00 INFO 13720 --- [oposiciones] [ main] com.zaxxer.hikari.pool.HikariPool : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:oposiciones user=SA

2026-12-21T12:20:33.778+01:00 INFO 13720 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Start completed.

2026-12-21T12:20:33.833+01:00 INFO 13720 --- [oposiciones] [ main] org.hibernate.orm.connections.pooling : HHH10001005: Database info:

Database JDBC URL [jdbc:h2:mem:oposiciones]

Database driver: H2 JDBC Driver

Database dialect: H2Dialect

Database version: 2.5.252

Default catalog/schema: OPOSICIONES/PUBLIC

Autocommit mode: undefined/unknown

Isolation level: READ_COMMITTED [default READ_COMMITTED]

JDBC fetch size: 100

Pool: DataSourceConnectionProvider

Minimum pool size: undefined/unknown

Maximum pool size: undefined/unknown

2026-12-21T12:20:35.125+01:00 INFO 13720 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)

2026-12-21T12:20:35.197+01:00 INFO 13720 --- [oposiciones] [ main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'

2026-12-21T12:20:35.249+01:00 INFO 13720 --- [oposiciones] [ main] o.s.d.j.r.query.QueryEnhancerFactories : Hibernate is in classpath; If applicable, HQL parser will be used.

2026-12-21T12:20:35.426+01:00 WARN 13720 --- [oposiciones] [ main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning

2026-12-21T12:20:36.518+01:00 WARN 13720 --- [oposiciones] [ main] ConfigServletWebServerApplicationContext : Exception encountered during context initialization - cancelling refresh attempt: org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'estadisticasTestController' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\controller\EstadisticasTestController.class]: Unsatisfied dependency expressed through constructor parameter 0: Error creating bean with name 'testService' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\service\TestService.class]: Unsatisfied dependency expressed through constructor parameter 5: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer), CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer), COUNT(r.id), AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin) ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC'

2026-12-21T12:20:36.518+01:00 INFO 13720 --- [oposiciones] [ main] j.LocalContainerEntityManagerFactoryBean : Closing JPA EntityManagerFactory for persistence unit 'default'

2026-12-21T12:20:36.528+01:00 INFO 13720 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Shutdown initiated...

2026-12-21T12:20:36.529+01:00 INFO 13720 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Shutdown completed.

2026-12-21T12:20:36.531+01:00 INFO 13720 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Stopping service [Tomcat]

2026-12-21T12:20:36.540+01:00 INFO 13720 --- [oposiciones] [ main] .s.b.a.l.ConditionEvaluationReportLogger :



Error starting ApplicationContext. To display the condition evaluation report re-run your application with 'debug' enabled.

2026-12-21T12:20:36.551+01:00 ERROR 13720 --- [oposiciones] [ main] o.s.boot.SpringApplication : Application run failed



org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'estadisticasTestController' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\controller\EstadisticasTestController.class]: Unsatisfied dependency expressed through constructor parameter 0: Error creating bean with name 'testService' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\service\TestService.class]: Unsatisfied dependency expressed through constructor parameter 5: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer), CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer), COUNT(r.id), AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin) ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC'

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:804) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.autowireConstructor(ConstructorResolver.java:240) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.autowireConstructor(AbstractAutowireCapableBeanFactory.java:1378) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBeanInstance(AbstractAutowireCapableBeanFactory.java:1217) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:563) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:198) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.instantiateSingleton(DefaultListableBeanFactory.java:1222) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.preInstantiateSingleton(DefaultListableBeanFactory.java:1188) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.preInstantiateSingletons(DefaultListableBeanFactory.java:1118) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:995) ~[spring-context-7.1.0.jar:7.1.0]

at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:622) ~[spring-context-7.1.0.jar:7.1.0]

at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]

at com.salesianos.dam.oposiciones.OposicionesApplication.main(OposicionesApplication.java:10) ~[classes/:na]

Caused by: org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'testService' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\service\TestService.class]: Unsatisfied dependency expressed through constructor parameter 5: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer), CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer), COUNT(r.id), AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin) ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC'

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:804) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.autowireConstructor(ConstructorResolver.java:240) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.autowireConstructor(AbstractAutowireCapableBeanFactory.java:1378) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBeanInstance(AbstractAutowireCapableBeanFactory.java:1217) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:563) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveBean(DefaultListableBeanFactory.java:1229) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.doResolveDependency(DefaultListableBeanFactory.java:1710) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveDependency(DefaultListableBeanFactory.java:1657) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.resolveAutowiredArgument(ConstructorResolver.java:912) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:791) ~[spring-beans-7.1.0.jar:7.1.0]

... 21 common frames omitted

Caused by: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer), CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer), COUNT(r.id), AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin) ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC'

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1828) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:601) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveBean(DefaultListableBeanFactory.java:1229) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.doResolveDependency(DefaultListableBeanFactory.java:1710) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveDependency(DefaultListableBeanFactory.java:1657) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.resolveAutowiredArgument(ConstructorResolver.java:912) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:791) ~[spring-beans-7.1.0.jar:7.1.0]

... 35 common frames omitted

Caused by: org.springframework.data.repository.query.QueryCreationException: Cannot create query for method [EstadisticasTestRepository.obtenerTestsPorSemana(java.lang.Long,com.salesianos.dam.oposiciones.model.Estado,java.time.LocalDateTime)]; Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer), CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer), COUNT(r.id), AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin) ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC'

at org.springframework.data.repository.query.QueryCreationException.create(QueryCreationException.java:139) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.query.QueryCreationException.create(QueryCreationException.java:124) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.SimpleJpaQuery.validateQuery(SimpleJpaQuery.java:91) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.SimpleJpaQuery.validate(SimpleJpaQuery.java:69) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.SimpleJpaQuery.<init>(SimpleJpaQuery.java:58) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryLookupStrategy$DeclaredQueryLookupStrategy.createStringQuery(JpaQueryLookupStrategy.java:241) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryLookupSt

El error está en la validación de la consulta JPQL obtenerTestsPorSemana dentro de EstadisticasTestRepository:

Plaintext
Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer), CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer), COUNT(r.id), AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin) ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC'
En Spring Boot 4 / Hibernate 7, la validación de JPQL es mucho más estricta. Esta consulta suele fallar por tres motivos concretos:

Los nombres de tipo en CAST(...): en Hibernate 7 conviene usar Integer y Double (con mayúscula inicial) o, mejor aún, simplificar la media como AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima).

Las expresiones de EXTRACT(...) en GROUP BY y ORDER BY: Hibernate 7 / H2 puede rechazar GROUP BY EXTRACT(...) si no coincide exactamente con las expresiones del SELECT, o si r.fechaFin no se llama así en tu entidad Realizacion (por ejemplo, si el campo se llama fechaAlta, fechaFinalizacion o fechaEnvio).

Incompatibilidad de EXTRACT(WEEK FROM ...) con ORDER BY o con el tipo del campo: usar FUNCTION('YEAR', ...) / YEAR(...) y WEEK(...) o los alias de columna en GROUP BY suele evitar el fallo, y en el peor caso, una native query o una proyección de interfaz (interface) siempre funciona con H2.

Solución recomendada (JPQL limpia para Hibernate 7)
Reemplaza obtenerTestsPorSemana en EstadisticasTestRepository.java por esta versión (revisa que r.fechaFin exista exactamente con ese nombre en tu clase Realizacion):

Java
@Query("""
        SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(
            YEAR(r.fechaFin),
            WEEK(r.fechaFin),
            COUNT(r.id),
            AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)
        )
        FROM Realizacion r
        WHERE r.usuario.id = :usuarioId
          AND r.estado = :estado
          AND r.fechaFin >= :desde
          AND r.puntuacionMaxima > 0
          AND r.puntuacionObtenida IS NOT NULL
        GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin)
        ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC
        """)
List<TestsPorSemanaDto> obtenerTestsPorSemana(
        @Param("usuarioId") Long usuarioId,
        @Param("estado") Estado estado,
        @Param("desde") LocalDateTime desde
);
Si sigue fallando por el tipo del campo de fecha
Si en Realizacion el campo de fecha es Instant en lugar de LocalDateTime, cambia el tipo del parámetro desde a Instant (y en TestService usa Instant.now().minus(semanas * 7L, ChronoUnit.DAYS)).

Si r.puntuacionObtenida o r.puntuacionMaxima son BigDecimal y Hibernate se queja de los tipos en AVG(...), envuélvelos con Double en mayúscula:

Java
AVG((CAST(r.puntuacionObtenida AS Double) * 10.0) / CAST(r.puntuacionMaxima AS Double))
Si vuelve a salir el error, dime el Caused by: que aparece más abajo en la consola (después de JpaQueryLookupStrategy) y te digo al segundo cuál de los campos o funciones está rechazando Hibernate.

"C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe" -XX:TieredStopAtLevel=1 -Dspring.output.ansi.enabled=always "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA\lib\idea_rt.jar=60375" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-h2console\4.2.0\spring-boot-h2console-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot\4.2.0\spring-boot-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-core\7.1.0\spring-core-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\commons-logging\commons-logging\1.4.0\commons-logging-1.4.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jspecify\jspecify\1.0.1\jspecify-1.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-context\7.1.0\spring-context-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-expression\7.1.0\spring-expression-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-observation\1.18.0\micrometer-observation-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-commons\1.18.0\micrometer-commons-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\4.2.0\spring-boot-starter-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter\4.2.0\spring-boot-starter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-logging\4.2.0\spring-boot-starter-logging-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-classic\1.6.6\logback-classic-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-core\1.6.6\logback-core-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.26.1\log4j-to-slf4j-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-api\2.26.1\log4j-api-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\jul-to-slf4j\2.0.20\jul-to-slf4j-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\4.2.0\spring-boot-autoconfigure-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\annotation\jakarta.annotation-api\3.0.0\jakarta.annotation-api-3.0.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\yaml\snakeyaml\2.7\snakeyaml-2.7.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\4.2.0\spring-boot-starter-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\zaxxer\HikariCP\7.1.0\HikariCP-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\slf4j-api\2.0.20\slf4j-api-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-jpa\4.2.0\spring-boot-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-commons\4.2.0\spring-boot-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-persistence\4.2.0\spring-boot-persistence-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-commons\4.2.0\spring-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-hibernate\4.2.0\spring-boot-hibernate-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jpa\4.2.0\spring-boot-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.2.0\jakarta.persistence-api-3.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\orm\hibernate-core\7.4.15.Final\hibernate-core-7.4.15.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\models\hibernate-models\1.1.2\hibernate-models-1.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.9\jaxb-runtime-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.9\jaxb-core-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\txw2\4.0.9\txw2-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-orm\7.1.0\spring-orm-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-jpa\4.2.0\spring-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-tx\7.1.0\spring-tx-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aspects\7.1.0\spring-aspects-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\aspectj\aspectjweaver\1.9.27\aspectjweaver-1.9.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jdbc\4.2.0\spring-boot-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-sql\4.2.0\spring-boot-sql-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-transaction\4.2.0\spring-boot-transaction-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-jdbc\7.1.0\spring-jdbc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-security\4.2.0\spring-boot-starter-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-security\4.2.0\spring-boot-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-config\7.2.0\spring-security-config-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-core\7.2.0\spring-security-core-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-crypto\7.2.0\spring-security-crypto-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-web\7.2.0\spring-security-web-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aop\7.1.0\spring-aop-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-beans\7.1.0\spring-beans-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-validation\4.2.0\spring-boot-starter-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-validation\4.2.0\spring-boot-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\11.0.27\tomcat-embed-el-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\validator\hibernate-validator\9.1.6.Final\hibernate-validator-9.1.6.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\validation\jakarta.validation-api\3.1.1\jakarta.validation-api-3.1.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jboss\logging\jboss-logging\3.6.3.Final\jboss-logging-3.6.3.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\classmate\1.8.0\classmate-1.8.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-webmvc\4.2.0\spring-boot-starter-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jackson\4.2.0\spring-boot-starter-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jackson\4.2.0\spring-boot-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-databind\3.1.8\jackson-databind-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-core\3.1.8\jackson-core-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\4.2.0\spring-boot-starter-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat-runtime\4.2.0\spring-boot-starter-tomcat-runtime-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\11.0.27\tomcat-embed-core-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\11.0.27\tomcat-embed-websocket-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-tomcat\4.2.0\spring-boot-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-http-converter\4.2.0\spring-boot-http-converter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-web\7.1.0\spring-web-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-webmvc\4.2.0\spring-boot-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-servlet\4.2.0\spring-boot-servlet-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-webmvc\7.1.0\spring-webmvc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\postgresql\postgresql\42.7.14\postgresql-42.7.14.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\checkerframework\checker-qual\3.55.1\checker-qual-3.55.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\projectlombok\lombok\1.18.48\lombok-1.18.48.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.5\jakarta.xml.bind-api-4.0.5.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\net\bytebuddy\byte-buddy\1.18.17\byte-buddy-1.18.17.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-web-server\4.2.0\spring-boot-web-server-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-api\0.13.0\jjwt-api-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-impl\0.13.0\jjwt-impl-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-jackson\0.13.0\jjwt-jackson-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.21.8\jackson-databind-2.21.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.21\jackson-annotations-2.21.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.21.8\jackson-core-2.21.8.jar com.salesianos.dam.oposiciones.OposicionesApplication



. ____ _ __ _ _

/\\ / ___'_ __ _ _(_)_ __ __ _ \ \ \ \

( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \

\\/ ___)| |_)| | | | | || (_| | ) ) ) )

' |____| .__|_| |_|_| |_\__, | / / / /

=========|_|==============|___/=/_/_/_/



:: Spring Boot :: (v4.2.0)



2026-12-21T12:21:51.131+01:00 INFO 13764 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Starting OposicionesApplication using Java 25.0.4.1 with PID 13764 (C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes started by aguilar.cifra25_tria in C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones)

2026-12-21T12:21:51.134+01:00 INFO 13764 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : The following 1 profile is active: "dev"

2026-12-21T12:21:51.998+01:00 INFO 13764 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.

2026-12-21T12:21:52.091+01:00 INFO 13764 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 84 ms. Found 9 JPA repository interfaces.

2026-12-21T12:21:52.598+01:00 INFO 13764 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat initialized with port 8080 (http)

2026-12-21T12:21:52.611+01:00 INFO 13764 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Starting service [Tomcat]

2026-12-21T12:21:52.611+01:00 INFO 13764 --- [oposiciones] [ main] o.apache.catalina.core.StandardEngine : Starting Servlet engine: [Apache Tomcat/11.0.27]

2026-12-21T12:21:52.666+01:00 INFO 13764 --- [oposiciones] [ main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1475 ms

2026-12-21T12:21:52.863+01:00 INFO 13764 --- [oposiciones] [ main] c.s.d.o.s.jwt.JwtAccessTokenService : Duración: 14400

2026-12-21T12:21:52.984+01:00 INFO 13764 --- [oposiciones] [ main] org.hibernate.orm.jpa : HHH008540: Processing PersistenceUnitInfo [name: default]

2026-12-21T12:21:53.031+01:00 INFO 13764 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000001: Hibernate ORM core version 7.4.15.Final

2026-12-21T12:21:53.447+01:00 INFO 13764 --- [oposiciones] [ main] o.s.o.j.p.SpringPersistenceUnitInfo : No LoadTimeWeaver setup: ignoring JPA class transformer

2026-12-21T12:21:53.477+01:00 INFO 13764 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Starting...

2026-12-21T12:21:53.642+01:00 INFO 13764 --- [oposiciones] [ main] com.zaxxer.hikari.pool.HikariPool : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:oposiciones user=SA

2026-12-21T12:21:53.644+01:00 INFO 13764 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Start completed.

2026-12-21T12:21:53.711+01:00 INFO 13764 --- [oposiciones] [ main] org.hibernate.orm.connections.pooling : HHH10001005: Database info:

Database JDBC URL [jdbc:h2:mem:oposiciones]

Database driver: H2 JDBC Driver

Database dialect: H2Dialect

Database version: 2.5.252

Default catalog/schema: OPOSICIONES/PUBLIC

Autocommit mode: undefined/unknown

Isolation level: READ_COMMITTED [default READ_COMMITTED]

JDBC fetch size: 100

Pool: DataSourceConnectionProvider

Minimum pool size: undefined/unknown

Maximum pool size: undefined/unknown

2026-12-21T12:21:54.923+01:00 INFO 13764 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)

2026-12-21T12:21:54.992+01:00 INFO 13764 --- [oposiciones] [ main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'

2026-12-21T12:21:55.043+01:00 INFO 13764 --- [oposiciones] [ main] o.s.d.j.r.query.QueryEnhancerFactories : Hibernate is in classpath; If applicable, HQL parser will be used.

2026-12-21T12:21:55.217+01:00 WARN 13764 --- [oposiciones] [ main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning

2026-12-21T12:21:56.326+01:00 WARN 13764 --- [oposiciones] [ main] ConfigServletWebServerApplicationContext : Exception encountered during context initialization - cancelling refresh attempt: org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'estadisticasTestController' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\controller\EstadisticasTestController.class]: Unsatisfied dependency expressed through constructor parameter 0: Error creating bean with name 'testService' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\service\TestService.class]: Unsatisfied dependency expressed through constructor parameter 5: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(YEAR(r.fechaFin), WEEK(r.fechaFin), COUNT(r.id), AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin) ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC'

2026-12-21T12:21:56.326+01:00 INFO 13764 --- [oposiciones] [ main] j.LocalContainerEntityManagerFactoryBean : Closing JPA EntityManagerFactory for persistence unit 'default'

2026-12-21T12:21:56.335+01:00 INFO 13764 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Shutdown initiated...

2026-12-21T12:21:56.337+01:00 INFO 13764 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Shutdown completed.

2026-12-21T12:21:56.339+01:00 INFO 13764 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Stopping service [Tomcat]

2026-12-21T12:21:56.347+01:00 INFO 13764 --- [oposiciones] [ main] .s.b.a.l.ConditionEvaluationReportLogger :



Error starting ApplicationContext. To display the condition evaluation report re-run your application with 'debug' enabled.

2026-12-21T12:21:56.360+01:00 ERROR 13764 --- [oposiciones] [ main] o.s.boot.SpringApplication : Application run failed



org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'estadisticasTestController' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\controller\EstadisticasTestController.class]: Unsatisfied dependency expressed through constructor parameter 0: Error creating bean with name 'testService' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\service\TestService.class]: Unsatisfied dependency expressed through constructor parameter 5: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(YEAR(r.fechaFin), WEEK(r.fechaFin), COUNT(r.id), AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin) ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC'

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:804) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.autowireConstructor(ConstructorResolver.java:240) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.autowireConstructor(AbstractAutowireCapableBeanFactory.java:1378) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBeanInstance(AbstractAutowireCapableBeanFactory.java:1217) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:563) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:198) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.instantiateSingleton(DefaultListableBeanFactory.java:1222) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.preInstantiateSingleton(DefaultListableBeanFactory.java:1188) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.preInstantiateSingletons(DefaultListableBeanFactory.java:1118) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.context.support.AbstractApplicationContext.finishBeanFactoryInitialization(AbstractApplicationContext.java:995) ~[spring-context-7.1.0.jar:7.1.0]

at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:622) ~[spring-context-7.1.0.jar:7.1.0]

at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]

at com.salesianos.dam.oposiciones.OposicionesApplication.main(OposicionesApplication.java:10) ~[classes/:na]

Caused by: org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'testService' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\service\TestService.class]: Unsatisfied dependency expressed through constructor parameter 5: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(YEAR(r.fechaFin), WEEK(r.fechaFin), COUNT(r.id), AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin) ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC'

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:804) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.autowireConstructor(ConstructorResolver.java:240) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.autowireConstructor(AbstractAutowireCapableBeanFactory.java:1378) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBeanInstance(AbstractAutowireCapableBeanFactory.java:1217) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:563) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveBean(DefaultListableBeanFactory.java:1229) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.doResolveDependency(DefaultListableBeanFactory.java:1710) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveDependency(DefaultListableBeanFactory.java:1657) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.resolveAutowiredArgument(ConstructorResolver.java:912) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:791) ~[spring-beans-7.1.0.jar:7.1.0]

... 21 common frames omitted

Caused by: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'estadisticasTestRepository' defined in com.salesianos.dam.oposiciones.repo.EstadisticasTestRepository defined in @EnableJpaRepositories declared on DataJpaRepositoriesRegistrar.EnableJpaRepositoriesConfiguration: Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(YEAR(r.fechaFin), WEEK(r.fechaFin), COUNT(r.id), AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin) ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC'

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.initializeBean(AbstractAutowireCapableBeanFactory.java:1828) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:601) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveBean(DefaultListableBeanFactory.java:1229) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.doResolveDependency(DefaultListableBeanFactory.java:1710) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveDependency(DefaultListableBeanFactory.java:1657) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.resolveAutowiredArgument(ConstructorResolver.java:912) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:791) ~[spring-beans-7.1.0.jar:7.1.0]

... 35 common frames omitted

Caused by: org.springframework.data.repository.query.QueryCreationException: Cannot create query for method [EstadisticasTestRepository.obtenerTestsPorSemana(java.lang.Long,com.salesianos.dam.oposiciones.model.Estado,java.time.LocalDateTime)]; Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(YEAR(r.fechaFin), WEEK(r.fechaFin), COUNT(r.id), AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin) ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC'

at org.springframework.data.repository.query.QueryCreationException.create(QueryCreationException.java:139) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.query.QueryCreationException.create(QueryCreationException.java:124) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.SimpleJpaQuery.validateQuery(SimpleJpaQuery.java:91) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.SimpleJpaQuery.validate(SimpleJpaQuery.java:69) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.SimpleJpaQuery.<init>(SimpleJpaQuery.java:58) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryLookupStrategy$DeclaredQueryLookupStrategy.createStringQuery(JpaQueryLookupStrategy.java:241) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryLookupStrategy$DeclaredQueryLookupStrategy.resolveQuery(JpaQueryLookupStrategy.java:161) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryLookupStrategy$CreateIfNotFoundQueryLookupStrategy.resolveQuery(JpaQueryLookupStrategy.java:298) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryLookupStrategy$AbstractQueryLookupStrategy.resolveQuery(JpaQueryLookupStrategy.java:94) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.QueryExecutorMethodInterceptor.lookupQuery(QueryExecutorMethodInterceptor.java:114) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.Quer

El error sigue en la validación de la consulta JPQL obtenerTestsPorSemana dentro de EstadisticasTestRepository:

Plaintext
Query validation failed for 'SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(YEAR(r.fechaFin), WEEK(r.fechaFin), COUNT(r.id), AVG((r.puntuacionObtenida * 10.0) / r.puntuacionMaxima)) FROM Realizacion r WHERE r.usuario.id = :usuarioId AND r.estado = :estado AND r.fechaFin >= :desde AND r.puntuacionMaxima > 0 AND r.puntuacionObtenida IS NOT NULL GROUP BY YEAR(r.fechaFin), WEEK(r.fechaFin) ORDER BY YEAR(r.fechaFin) ASC, WEEK(r.fechaFin) ASC'
La forma más rápida y fiable de que no falle nunca en Hibernate 7 + H2 (y además te permita ver el SQL exacto) es evitar new TestsPorSemanaDto(...) con YEAR/WEEK en JPQL y usar una consulta nativa (nativeQuery = true) devolviendo una interfaz de proyección o agrupando en Java.

Opción más limpia y a prueba de fallos: Proyección nativa en H2
En EstadisticasTestRepository.java, cambia el método obtenerTestsPorSemana por esto (revisa que el nombre de la tabla realizacion y las columnas fecha_fin, usuario_id, puntuacion_obtenida, puntuacion_maxima coincidan con tu esquema H2):

Java
@Query(value = """
        SELECT
            EXTRACT(YEAR FROM r.fecha_fin) AS anio,
            EXTRACT(WEEK FROM r.fecha_fin) AS semana,
            COUNT(r.id) AS totalTests,
            AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia
        FROM realizacion r
        WHERE r.usuario_id = :usuarioId
          AND r.estado = :estado
          AND r.fecha_fin >= :desde
          AND r.puntuacion_maxima > 0
          AND r.puntuacion_obtenida IS NOT NULL
        GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)
        ORDER BY anio ASC, semana ASC
        """, nativeQuery = true)
List<TestsPorSemanaDto> obtenerTestsPorSemana(
        @Param("usuarioId") Long usuarioId,
        @Param("estado") String estado,
        @Param("desde") LocalDateTime desde
);
Y en TestService.java, al ser nativa, pásale Estado.FINALIZADO.name() (como String):

Java
@Transactional(readOnly = true)
public List<TestsPorSemanaDto> obtenerTestsPorSemana(Long usuarioId, int semanas) {
    LocalDateTime desde = LocalDateTime.now().minusWeeks(semanas);
    return estadisticasTestRepository.obtenerTestsPorSemana(
            usuarioId,
            Estado.FINALIZADO.name(),
            desde
    );
}
¿Por qué estaba fallando la JPQL?
En la consulta JPQL anterior, el problema casi seguro es uno de estos dos:

r.fechaFin no existe con ese nombre en la entidad Realizacion (por ejemplo, si se llama fechaFinalizacion, fechaEnvio o updatedAt).

La función WEEK(...) en HQL / Hibernate 7 no está registrada como función estándar en JPQL (a diferencia de YEAR, MONTH, DAY), mientras que en SQL nativo H2 sí soporta EXTRACT(WEEK FROM ...).

Si aun con esto te sale un error al arrancar, pega la línea exacta de tu entidad Realizacion.java donde están los campos de fecha, y también el Caused by: que sale al final del log (debajo de QueryExecutorMethodInterceptor), y te lo dejo arreglado en un solo paso.

2026-12-21T12:23:25.473+01:00 ERROR 12276 --- [oposiciones] [io-8080-exec-10] o.a.c.c.C.[.[.[/].[dispatcherServlet] : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception [Request processing failed: java.lang.NullPointerException: Cannot invoke "com.salesianos.dam.oposiciones.model.Usuario.getId()" because "usuario" is null] with root cause



java.lang.NullPointerException: Cannot invoke "com.salesianos.dam.oposiciones.model.Usuario.getId()" because "usuario" is null

at com.salesianos.dam.oposiciones.controller.EstadisticasTestController.getTestsPorSemana(EstadisticasTestController.java:33) ~[classes/:na]

at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]

at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]

at org.springframework.web.method.support.InvocableHandlerMethod.doInvoke(InvocableHandlerMethod.java:252) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.method.support.InvocableHandlerMethod.invokeForRequest(InvocableHandlerMethod.java:184) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.ServletInvocableHandlerMethod.invokeAndHandle(ServletInvocableHandlerMethod.java:117) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.invokeHandlerMethod(RequestMappingHandlerAdapter.java:938) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.handleInternal(RequestMappingHandlerAdapter.java:857) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.AbstractHandlerMethodAdapter.handle(AbstractHandlerMethodAdapter.java:86) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.DispatcherServlet.doDispatch(DispatcherServlet.java:963) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.DispatcherServlet.doService(DispatcherServlet.java:866) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.FrameworkServlet.processRequest(FrameworkServlet.java:1001) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.FrameworkServlet.doGet(FrameworkServlet.java:890) ~[spring-webmvc-7.1.0.jar:7.1.0]

at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:622) ~[tomcat-embed-core-11.0.27.jar:6.1]

at org.springframework.web.servlet.FrameworkServlet.service(FrameworkServlet.java:872) ~[spring-webmvc-7.1.0.jar:7.1.0]

at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:710) ~[tomcat-embed-core-11.0.27.jar:6.1]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:132) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.websocket.server.WsFilter.doFilter(WsFilter.java:59) ~[tomcat-embed-websocket-11.0.27.jar:11.0.27]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:110) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.CompositeFilter$VirtualFilterChain.doFilter(CompositeFilter.java:131) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy.lambda$doFilterInternal$2(FilterChainProxy.java:235) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:378) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.access.intercept.AuthorizationFilter.doFilter(AuthorizationFilter.java:101) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.access.ExceptionTranslationFilter.doFilter(ExceptionTranslationFilter.java:126) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.access.ExceptionTranslationFilter.doFilter(ExceptionTranslationFilter.java:120) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.session.SessionManagementFilter.doFilter(SessionManagementFilter.java:132) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.session.SessionManagementFilter.doFilter(SessionManagementFilter.java:86) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.authentication.AnonymousAuthenticationFilter.doFilter(AnonymousAuthenticationFilter.java:101) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.servletapi.SecurityContextHolderAwareRequestFilter.doFilter(SecurityContextHolderAwareRequestFilter.java:181) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.savedrequest.RequestCacheAwareFilter.doFilter(RequestCacheAwareFilter.java:63) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:75) ~[classes/:na]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.CorsFilter.doFilterInternal(CorsFilter.java:91) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.header.HeaderWriterFilter.doHeadersAfter(HeaderWriterFilter.java:91) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.header.HeaderWriterFilter.doFilterInternal(HeaderWriterFilter.java:76) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.context.SecurityContextHolderFilter.doFilter(SecurityContextHolderFilter.java:82) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.context.SecurityContextHolderFilter.doFilter(SecurityContextHolderFilter.java:69) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.context.request.async.WebAsyncManagerIntegrationFilter.doFilterInternal(WebAsyncManagerIntegrationFilter.java:62) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.session.DisableEncodeUrlFilter.doFilterInternal(DisableEncodeUrlFilter.java:42) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy.doFilterInternal(FilterChainProxy.java:237) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy.doFilter(FilterChainProxy.java:195) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.CompositeFilter$VirtualFilterChain.doFilter(CompositeFilter.java:136) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.ServletRequestPathFilter.doFilter(ServletRequestPathFilter.java:52) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.CompositeFilter$VirtualFilterChain.doFilter(CompositeFilter.java:136) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.CompositeFilter.doFilter(CompositeFilter.java:74) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.config.annotation.web.configuration.WebSecurityConfiguration$CompositeFilterChainProxy.doFilter(WebSecurityConfiguration.java:317) ~[spring-security-config-7.2.0.jar:7.2.0]

at org.springframework.web.filter.DelegatingFilterProxy.invokeDelegate(DelegatingFilterProxy.java:355) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.DelegatingFilterProxy.doFilter(DelegatingFilterProxy.java:272) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.RequestContextFilter.doFilterInternal(RequestContextFilter.java:100) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.FormContentFilter.doFilterInternal(FormContentFilter.java:93) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.CharacterEncodingFilter.doFilterInternal(CharacterEncodingFilter.java:199) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardWrapperValve.invoke(StandardWrapperValve.java:164) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardContextValve.invoke(StandardContextValve.java:77) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.authenticator.AuthenticatorBase.invoke(AuthenticatorBase.java:540) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardHostValve.invoke(StandardHostValve.java:115) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.valves.ErrorReportValve.invoke(ErrorReportValve.java:86) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardEngineValve.invoke(StandardEngineValve.java:71) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.connector.CoyoteAdapter.service(CoyoteAdapter.java:347) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.coyote.http11.Http11Processor.service(Http11Processor.java:411) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.coyote.AbstractProcessorLight.process(AbstractProcessorLight.java:71) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.coyote.AbstractProtocol$ConnectionHandler.process(AbstractProtocol.java:1308) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.net.NioEndpoint$SocketProcessor.doRun(NioEndpoint.java:2202) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.net.SocketProcessorBase.run(SocketProcessorBase.java:74) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.threads.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:947) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.threads.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:481) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.threads.TaskThread$WrappingRunnable.run(TaskThread.java:74) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at java.base/java.lang.Thread.run(Thread.java:1474) ~[na:na]



2026-12-21T12:23:28.409+01:00 ERROR 12276 --- [oposiciones] [nio-8080-exec-4] o.a.c.c.C.[.[.[/].[dispatcherServlet] : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception [Request processing failed: java.lang.NullPointerException: Cannot invoke "com.salesianos.dam.oposiciones.model.Usuario.getId()" because "usuario" is null] with root cause



java.lang.NullPointerException: Cannot invoke "com.salesianos.dam.oposiciones.model.Usuario.getId()" because "usuario" is null

at com.salesianos.dam.oposiciones.controller.EstadisticasTestController.getTestsPorSemana(EstadisticasTestController.java:33) ~[classes/:na]

at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]

at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]

at org.springframework.web.method.support.InvocableHandlerMethod.doInvoke(InvocableHandlerMethod.java:252) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.method.support.InvocableHandlerMethod.invokeForRequest(InvocableHandlerMethod.java:184) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.ServletInvocableHandlerMethod.invokeAndHandle(ServletInvocableHandlerMethod.java:117) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.invokeHandlerMethod(RequestMappingHandlerAdapter.java:938) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.handleInternal(RequestMappingHandlerAdapter.java:857) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.AbstractHandlerMethodAdapter.handle(AbstractHandlerMethodAdapter.java:86) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.DispatcherServlet.doDispatch(DispatcherServlet.java:963) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.DispatcherServlet.doService(DispatcherServlet.java:866) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.FrameworkServlet.processRequest(FrameworkServlet.java:1001) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.FrameworkServlet.doGet(FrameworkServlet.java:890) ~[spring-webmvc-7.1.0.jar:7.1.0]

at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:622) ~[tomcat-embed-core-11.0.27.jar:6.1]

at org.springframework.web.servlet.FrameworkServlet.service(FrameworkServlet.java:872) ~[spring-webmvc-7.1.0.jar:7.1.0]

at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:710) ~[tomcat-embed-core-11.0.27.jar:6.1]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:132) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.websocket.server.WsFilter.doFilter(WsFilter.java:59) ~[tomcat-embed-websocket-11.0.27.jar:11.0.27]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:110) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.CompositeFilter$VirtualFilterChain.doFilter(CompositeFilter.java:131) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy.lambda$doFilterInternal$2(FilterChainProxy.java:235) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:378) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.access.intercept.AuthorizationFilter.doFilter(AuthorizationFilter.java:101) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.access.ExceptionTranslationFilter.doFilter(ExceptionTranslationFilter.java:126) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.access.ExceptionTranslationFilter.doFilter(ExceptionTranslationFilter.java:120) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.session.SessionManagementFilter.doFilter(SessionManagementFilter.java:132) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.session.SessionManagementFilter.doFilter(SessionManagementFilter.java:86) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.authentication.AnonymousAuthenticationFilter.doFilter(AnonymousAuthenticationFilter.java:101) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.servletapi.SecurityContextHolderAwareRequestFilter.doFilter(SecurityContextHolderAwareRequestFilter.java:181) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.savedrequest.RequestCacheAwareFilter.doFilter(RequestCacheAwareFilter.java:63) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:75) ~[classes/:na]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.CorsFilter.doFilterInternal(CorsFilter.java:91) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.header.HeaderWriterFilter.doHeadersAfter(HeaderWriterFilter.java:91) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.header.HeaderWriterFilter.doFilterInternal(HeaderWriterFilter.java:76) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.context.SecurityContextHolderFilter.doFilter(SecurityContextHolderFilter.java:82) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.context.SecurityContextHolderFilter.doFilter(SecurityContextHolderFilter.java:69) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.context.request.async.WebAsyncManagerIntegrationFilter.doFilterInternal(WebAsyncManagerIntegrationFilter.java:62) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.session.DisableEncodeUrlFilter.doFilterInternal(DisableEncodeUrlFilter.java:42) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy.doFilterInternal(FilterChainProxy.java:237) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.security.web.FilterChainProxy.doFilter(FilterChainProxy.java:195) ~[spring-security-web-7.2.0.jar:7.2.0]

at org.springframework.web.filter.CompositeFilter$VirtualFilterChain.doFilter(CompositeFilter.java:136) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.ServletRequestPathFilter.doFilter(ServletRequestPathFilter.java:52) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.CompositeFilter$VirtualFilterChain.doFilter(CompositeFilter.java:136) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.CompositeFilter.doFilter(CompositeFilter.java:74) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.security.config.annotation.web.configuration.WebSecurityConfiguration$CompositeFilterChainProxy.doFilter(WebSecurityConfiguration.java:317) ~[spring-security-config-7.2.0.jar:7.2.0]

at org.springframework.web.filter.DelegatingFilterProxy.invokeDelegate(DelegatingFilterProxy.java:355) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.DelegatingFilterProxy.doFilter(DelegatingFilterProxy.java:272) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.RequestContextFilter.doFilterInternal(RequestContextFilter.java:100) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.FormContentFilter.doFilterInternal(FormContentFilter.java:93) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.web.filter.CharacterEncodingFilter.doFilterInternal(CharacterEncodingFilter.java:199) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:116) ~[spring-web-7.1.0.jar:7.1.0]

at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:111) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardWrapperValve.invoke(StandardWrapperValve.java:164) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardContextValve.invoke(StandardContextValve.java:77) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.authenticator.AuthenticatorBase.invoke(AuthenticatorBase.java:540) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardHostValve.invoke(StandardHostValve.java:115) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.valves.ErrorReportValve.invoke(ErrorReportValve.java:86) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardEngineValve.invoke(StandardEngineValve.java:71) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.connector.CoyoteAdapter.service(CoyoteAdapter.java:347) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.coyote.http11.Http11Processor.service(Http11Processor.java:411) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.coyote.AbstractProcessorLight.process(AbstractProcessorLight.java:71) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.coyote.AbstractProtocol$ConnectionHandler.process(AbstractProtocol.java:1308) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.net.NioEndpoint$SocketProcessor.doRun(NioEndpoint.java:2202) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.net.SocketProcessorBase.run(SocketProcessorBase.java:74) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.threads.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:947) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.threads.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:481) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.tomcat.util.threads.TaskThread$WrappingRunnable.run(TaskThread.java:74) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at java.base/java.lang.Thread.run(Thread.java:1474) ~[na:na]

El error ahora es clarísimo:

Plaintext
java.lang.NullPointerException: Cannot invoke "com.salesianos.dam.oposiciones.model.Usuario.getId()" because "usuario" is null
	at com.salesianos.dam.oposiciones.controller.EstadisticasTestController.getTestsPorSemana(EstadisticasTestController.java:33)
¿Por qué usuario es null?
En tu JwtAuthenticationFilter, el principal que se guarda en el SecurityContextHolder es un org.springframework.security.core.userdetails.User (de Spring Security), no tu entidad com.salesianos.dam.oposiciones.model.Usuario.

Por eso, cuando en EstadisticasTestController usas @AuthenticationPrincipal Usuario usuario, Spring no puede convertir un User a tu entidad Usuario y te inyecta null.

Solución (igual que en UsuarioController y RealizacionController)
En tu proyecto ya obtienes el usuario autenticado usando Authentication authentication (o SecurityContextHolder) y buscando por su email con usuarioService.buscarPorEmail(...).

Cambia getTestsPorSemana en EstadisticasTestController.java para que siga exactamente el mismo patrón que el resto de tus controladores:

Java
package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.service.TestService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticasTestController {

    private final TestService testService;
    private final UsuarioService usuarioService;

    @GetMapping("/tests-por-semana")
    public ResponseEntity<List<TestsPorSemanaDto>> getTestsPorSemana(
            Authentication authentication,
            @RequestParam(defaultValue = "8") int semanas
    ) {
        Long usuarioId = usuarioService.buscarPorEmail(authentication.getName()).id();
        return ResponseEntity.ok(testService.obtenerTestsPorSemana(usuarioId, semanas));
    }
}
Reinicia Spring Boot y vuelve a probar la petición desde Angular; con eso ya no volverá a ser null y te devolverá el JSON con tus estadísticas semanales.

"C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe" -XX:TieredStopAtLevel=1 -Dspring.output.ansi.enabled=always "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA\lib\idea_rt.jar=51921" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-h2console\4.2.0\spring-boot-h2console-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot\4.2.0\spring-boot-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-core\7.1.0\spring-core-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\commons-logging\commons-logging\1.4.0\commons-logging-1.4.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jspecify\jspecify\1.0.1\jspecify-1.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-context\7.1.0\spring-context-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-expression\7.1.0\spring-expression-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-observation\1.18.0\micrometer-observation-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-commons\1.18.0\micrometer-commons-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\4.2.0\spring-boot-starter-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter\4.2.0\spring-boot-starter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-logging\4.2.0\spring-boot-starter-logging-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-classic\1.6.6\logback-classic-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-core\1.6.6\logback-core-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.26.1\log4j-to-slf4j-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-api\2.26.1\log4j-api-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\jul-to-slf4j\2.0.20\jul-to-slf4j-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\4.2.0\spring-boot-autoconfigure-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\annotation\jakarta.annotation-api\3.0.0\jakarta.annotation-api-3.0.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\yaml\snakeyaml\2.7\snakeyaml-2.7.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\4.2.0\spring-boot-starter-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\zaxxer\HikariCP\7.1.0\HikariCP-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\slf4j-api\2.0.20\slf4j-api-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-jpa\4.2.0\spring-boot-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-commons\4.2.0\spring-boot-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-persistence\4.2.0\spring-boot-persistence-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-commons\4.2.0\spring-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-hibernate\4.2.0\spring-boot-hibernate-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jpa\4.2.0\spring-boot-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.2.0\jakarta.persistence-api-3.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\orm\hibernate-core\7.4.15.Final\hibernate-core-7.4.15.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\models\hibernate-models\1.1.2\hibernate-models-1.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.9\jaxb-runtime-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.9\jaxb-core-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\txw2\4.0.9\txw2-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-orm\7.1.0\spring-orm-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-jpa\4.2.0\spring-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-tx\7.1.0\spring-tx-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aspects\7.1.0\spring-aspects-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\aspectj\aspectjweaver\1.9.27\aspectjweaver-1.9.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jdbc\4.2.0\spring-boot-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-sql\4.2.0\spring-boot-sql-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-transaction\4.2.0\spring-boot-transaction-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-jdbc\7.1.0\spring-jdbc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-security\4.2.0\spring-boot-starter-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-security\4.2.0\spring-boot-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-config\7.2.0\spring-security-config-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-core\7.2.0\spring-security-core-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-crypto\7.2.0\spring-security-crypto-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-web\7.2.0\spring-security-web-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aop\7.1.0\spring-aop-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-beans\7.1.0\spring-beans-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-validation\4.2.0\spring-boot-starter-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-validation\4.2.0\spring-boot-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\11.0.27\tomcat-embed-el-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\validator\hibernate-validator\9.1.6.Final\hibernate-validator-9.1.6.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\validation\jakarta.validation-api\3.1.1\jakarta.validation-api-3.1.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jboss\logging\jboss-logging\3.6.3.Final\jboss-logging-3.6.3.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\classmate\1.8.0\classmate-1.8.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-webmvc\4.2.0\spring-boot-starter-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jackson\4.2.0\spring-boot-starter-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jackson\4.2.0\spring-boot-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-databind\3.1.8\jackson-databind-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-core\3.1.8\jackson-core-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\4.2.0\spring-boot-starter-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat-runtime\4.2.0\spring-boot-starter-tomcat-runtime-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\11.0.27\tomcat-embed-core-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\11.0.27\tomcat-embed-websocket-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-tomcat\4.2.0\spring-boot-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-http-converter\4.2.0\spring-boot-http-converter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-web\7.1.0\spring-web-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-webmvc\4.2.0\spring-boot-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-servlet\4.2.0\spring-boot-servlet-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-webmvc\7.1.0\spring-webmvc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\postgresql\postgresql\42.7.14\postgresql-42.7.14.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\checkerframework\checker-qual\3.55.1\checker-qual-3.55.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\projectlombok\lombok\1.18.48\lombok-1.18.48.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.5\jakarta.xml.bind-api-4.0.5.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\net\bytebuddy\byte-buddy\1.18.17\byte-buddy-1.18.17.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-web-server\4.2.0\spring-boot-web-server-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-api\0.13.0\jjwt-api-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-impl\0.13.0\jjwt-impl-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-jackson\0.13.0\jjwt-jackson-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.21.8\jackson-databind-2.21.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.21\jackson-annotations-2.21.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.21.8\jackson-core-2.21.8.jar com.salesianos.dam.oposiciones.OposicionesApplication



. ____ _ __ _ _

/\\ / ___'_ __ _ _(_)_ __ __ _ \ \ \ \

( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \

\\/ ___)| |_)| | | | | || (_| | ) ) ) )

' |____| .__|_| |_|_| |_\__, | / / / /

=========|_|==============|___/=/_/_/_/



:: Spring Boot :: (v4.2.0)



2026-12-21T12:25:13.482+01:00 INFO 12260 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Starting OposicionesApplication using Java 25.0.4.1 with PID 12260 (C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes started by aguilar.cifra25_tria in C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones)

2026-12-21T12:25:13.485+01:00 INFO 12260 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : The following 1 profile is active: "dev"

2026-12-21T12:25:14.361+01:00 INFO 12260 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.

2026-12-21T12:25:14.452+01:00 INFO 12260 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 82 ms. Found 9 JPA repository interfaces.

2026-12-21T12:25:14.967+01:00 INFO 12260 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat initialized with port 8080 (http)

2026-12-21T12:25:14.981+01:00 INFO 12260 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Starting service [Tomcat]

2026-12-21T12:25:14.981+01:00 INFO 12260 --- [oposiciones] [ main] o.apache.catalina.core.StandardEngine : Starting Servlet engine: [Apache Tomcat/11.0.27]

2026-12-21T12:25:15.036+01:00 INFO 12260 --- [oposiciones] [ main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1497 ms

2026-12-21T12:25:15.230+01:00 INFO 12260 --- [oposiciones] [ main] c.s.d.o.s.jwt.JwtAccessTokenService : Duración: 14400

2026-12-21T12:25:15.365+01:00 INFO 12260 --- [oposiciones] [ main] org.hibernate.orm.jpa : HHH008540: Processing PersistenceUnitInfo [name: default]

2026-12-21T12:25:15.413+01:00 INFO 12260 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000001: Hibernate ORM core version 7.4.15.Final

2026-12-21T12:25:15.832+01:00 INFO 12260 --- [oposiciones] [ main] o.s.o.j.p.SpringPersistenceUnitInfo : No LoadTimeWeaver setup: ignoring JPA class transformer

2026-12-21T12:25:15.862+01:00 INFO 12260 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Starting...

2026-12-21T12:25:16.025+01:00 INFO 12260 --- [oposiciones] [ main] com.zaxxer.hikari.pool.HikariPool : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:oposiciones user=SA

2026-12-21T12:25:16.027+01:00 INFO 12260 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Start completed.

2026-12-21T12:25:16.094+01:00 INFO 12260 --- [oposiciones] [ main] org.hibernate.orm.connections.pooling : HHH10001005: Database info:

Database JDBC URL [jdbc:h2:mem:oposiciones]

Database driver: H2 JDBC Driver

Database dialect: H2Dialect

Database version: 2.5.252

Default catalog/schema: OPOSICIONES/PUBLIC

Autocommit mode: undefined/unknown

Isolation level: READ_COMMITTED [default READ_COMMITTED]

JDBC fetch size: 100

Pool: DataSourceConnectionProvider

Minimum pool size: undefined/unknown

Maximum pool size: undefined/unknown

2026-12-21T12:25:17.408+01:00 INFO 12260 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)

2026-12-21T12:25:17.493+01:00 INFO 12260 --- [oposiciones] [ main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'

2026-12-21T12:25:17.547+01:00 INFO 12260 --- [oposiciones] [ main] o.s.d.j.r.query.QueryEnhancerFactories : Hibernate is in classpath; If applicable, HQL parser will be used.

2026-12-21T12:25:17.731+01:00 WARN 12260 --- [oposiciones] [ main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning

2026-12-21T12:25:18.982+01:00 INFO 12260 --- [oposiciones] [ main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService

2026-12-21T12:25:19.414+01:00 INFO 12260 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat started on port 8080 (http) with context path '/'

2026-12-21T12:25:19.418+01:00 INFO 12260 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Started OposicionesApplication in 6.344 seconds (process running for 6.829)

>>> PERFIL ACTIVO: dev

2026-12-21T12:25:33.308+01:00 INFO 12260 --- [oposiciones] [nio-8080-exec-1] o.a.c.c.C.[Tomcat].[localhost].[/] : Initializing Spring DispatcherServlet 'dispatcherServlet'

2026-12-21T12:25:33.308+01:00 INFO 12260 --- [oposiciones] [nio-8080-exec-1] o.s.web.servlet.DispatcherServlet : Initializing Servlet 'dispatcherServlet'

2026-12-21T12:25:33.309+01:00 INFO 12260 --- [oposiciones] [nio-8080-exec-1] o.s.web.servlet.DispatcherServlet : Completed initialization in 1 ms

2026-12-21T12:25:33.478+01:00 WARN 12260 --- [oposiciones] [nio-8080-exec-8] org.hibernate.orm.jdbc.error : HHH000247: ErrorCode: 42122, SQLState: 42S22

2026-12-21T12:25:33.478+01:00 WARN 12260 --- [oposiciones] [nio-8080-exec-8] org.hibernate.orm.jdbc.error : Columna "R.FECHA_FIN" no encontrada

Column "R.FECHA_FIN" not found; SQL statement:

SELECT

EXTRACT(YEAR FROM r.fecha_fin) AS anio,

EXTRACT(WEEK FROM r.fecha_fin) AS semana,

COUNT(r.id) AS totalTests,

AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_fin >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)

ORDER BY anio ASC, semana ASC [42122-252]

2026-12-21T12:25:33.486+01:00 ERROR 12260 --- [oposiciones] [nio-8080-exec-8] o.a.c.c.C.[.[.[/].[dispatcherServlet] : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception [Request processing failed: org.springframework.dao.InvalidDataAccessResourceUsageException: Could not prepare statement [Columna "R.FECHA_FIN" no encontrada

Column "R.FECHA_FIN" not found; SQL statement:

SELECT

EXTRACT(YEAR FROM r.fecha_fin) AS anio,

EXTRACT(WEEK FROM r.fecha_fin) AS semana,

COUNT(r.id) AS totalTests,

AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_fin >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)

ORDER BY anio ASC, semana ASC [42122-252]] [SELECT

EXTRACT(YEAR FROM r.fecha_fin) AS anio,

EXTRACT(WEEK FROM r.fecha_fin) AS semana,

COUNT(r.id) AS totalTests,

AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_fin >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)

ORDER BY anio ASC, semana ASC

]; SQL [SELECT

EXTRACT(YEAR FROM r.fecha_fin) AS anio,

EXTRACT(WEEK FROM r.fecha_fin) AS semana,

COUNT(r.id) AS totalTests,

AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_fin >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)

ORDER BY anio ASC, semana ASC

]] with root cause



org.h2.jdbc.JdbcSQLSyntaxErrorException: Columna "R.FECHA_FIN" no encontrada

Column "R.FECHA_FIN" not found; SQL statement:

SELECT

EXTRACT(YEAR FROM r.fecha_fin) AS anio,

EXTRACT(WEEK FROM r.fecha_fin) AS semana,

COUNT(r.id) AS totalTests,

AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_fin >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)

ORDER BY anio ASC, semana ASC [42122-252]

at org.h2.message.DbException.getJdbcSQLException(DbException.java:514) ~[h2-2.5.252.jar:2.5.252]

at org.h2.message.DbException.getJdbcSQLException(DbException.java:489) ~[h2-2.5.252.jar:2.5.252]

at org.h2.message.DbException.get(DbException.java:223) ~[h2-2.5.252.jar:2.5.252]

at org.h2.message.DbException.get(DbException.java:199) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.ExpressionColumn.getColumnException(ExpressionColumn.java:244) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.ExpressionColumn.optimizeOther(ExpressionColumn.java:226) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.ExpressionColumn.optimize(ExpressionColumn.java:213) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.function.DateTimeFunction.optimize(DateTimeFunction.java:996) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.Alias.optimize(Alias.java:52) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Select.lambda$prepareExpressions$2(Select.java:1209) ~[h2-2.5.252.jar:2.5.252]

at java.base/java.util.ArrayList.replaceAllRange(ArrayList.java:1803) ~[na:na]

at java.base/java.util.ArrayList.replaceAll(ArrayList.java:1793) ~[na:na]

at org.h2.command.query.Select.prepareExpressions(Select.java:1209) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Query.prepare(Query.java:236) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.Parser.prepareCommand(Parser.java:492) ~[h2-2.5.252.jar:2.5.252]

at org.h2.engine.SessionLocal.prepareLocal(SessionLocal.java:648) ~[h2-2.5.252.jar:2.5.252]

at org.h2.engine.SessionLocal.prepareCommand(SessionLocal.java:564) ~[h2-2.5.252.jar:2.5.252]

at org.h2.jdbc.JdbcConnection.prepareCommand(JdbcConnection.java:1161) ~[h2-2.5.252.jar:2.5.252]

at org.h2.jdbc.JdbcPreparedStatement.<init>(JdbcPreparedStatement.java:93) ~[h2-2.5.252.jar:2.5.252]

at org.h2.jdbc.JdbcConnection.prepareStatement(JdbcConnection.java:687) ~[h2-2.5.252.jar:2.5.252]

at com.zaxxer.hikari.pool.ProxyConnection.prepareStatement(ProxyConnection.java:342) ~[HikariCP-7.1.0.jar:na]

at com.zaxxer.hikari.pool.HikariProxyConnection.prepareStatement(HikariProxyConnection.java) ~[HikariCP-7.1.0.jar:na]

at org.hibernate.engine.jdbc.internal.StatementPreparerImpl$4.doPrepare(StatementPreparerImpl.java:155) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.engine.jdbc.internal.StatementPreparerImpl$StatementPreparationTemplate.prepareStatement(StatementPreparerImpl.java:183) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.engine.jdbc.internal.StatementPreparerImpl.prepareQueryStatement(StatementPreparerImpl.java:157) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.StandardStatementCreator.createStatement(StandardStatementCreator.java:46) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.DeferredResultSetAccess.executeQuery(DeferredResultSetAccess.java:255) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.DeferredResultSetAccess.getResultSet(DeferredResultSetAccess.java:188) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.AbstractResultSetAccess.getResultSetMetaData(AbstractResultSetAccess.java:52) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.AbstractResultSetAccess.getColumnCount(AbstractResultSetAccess.java:66) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.results.internal.ResultSetMappingImpl.resolve(ResultSetMappingImpl.java:183) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.resolveJdbcValues(JdbcSelectExecutorStandardImpl.java:409) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.resolveJdbcValuesSource(JdbcSelectExecutorStandardImpl.java:349) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.doExecuteQuery(JdbcSelectExecutorStandardImpl.java:143) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.executeQuery(JdbcSelectExecutorStandardImpl.java:100) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.executeQuery(JdbcSelectExecutor.java:63) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:137) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:114) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:104) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.sql.internal.NativeSelectQueryPlanImpl.performList(NativeSelectQueryPlanImpl.java:138) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.sql.internal.NativeQueryImpl.doList(NativeQueryImpl.java:756) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.spi.AbstractSelectionQuery.list(AbstractSelectionQuery.java:153) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.Query.getResultList(Query.java:121) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.springframework.data.jpa.repository.query.JpaQueryExecution$CollectionExecution.doExecute(JpaQueryExecution.java:138) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryExecution.execute(JpaQueryExecution.java:97) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.AbstractJpaQuery.doExecute(AbstractJpaQuery.java:166) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.AbstractJpaQuery.execute(AbstractJpaQuery.java:156) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.RepositoryMethodInvoker.doInvoke(RepositoryMethodInvoker.java:169) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.RepositoryMethodInvoker.invoke(RepositoryMethodInvoker.java:158) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.QueryExecutorMethodInterceptor.doInvoke(QueryExecutorMethodInterceptor.java:167) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.QueryExecutorMethodInterceptor.invoke(QueryExecutorMethodInterceptor.java:146) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.data.projection.DefaultMethodInvokingMethodInterceptor.invoke(DefaultMethodInvokingMethodInterceptor.java:69) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor$1.proceedWithInvocation(TransactionInterceptor.java:133) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionAspectSupport.invokeWithinTransaction(TransactionAspectSupport.java:371) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor.invoke(TransactionInterceptor.java:130) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.dao.support.PersistenceExceptionTranslationInterceptor.invoke(PersistenceExceptionTranslationInterceptor.java:135) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.data.jpa.repository.support.CrudMethodMetadataPostProcessor$CrudMethodMetadataPopulatingMethodInterceptor.invoke(CrudMethodMetadataPostProcessor.java:137) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:219) ~[spring-aop-7.1.0.jar:7.1.0]

at jdk.proxy2/jdk.proxy2.$Proxy161.obtenerTestsPorSemana(Unknown Source) ~[na:na]

at com.salesianos.dam.oposiciones.service.TestService.obtenerTestsPorSemana(TestService.java:277) ~[classes/:na]

at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]

at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]

at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:359) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:190) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:158) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor$1.proceedWithInvocation(TransactionInterceptor.java:133) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionAspectSupport.invokeWithinTransaction(TransactionAspectSupport.java:371) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor.invoke(TransactionInterceptor.java:130) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.CglibAopProxy$DynamicAdvisedInterceptor.intercept(CglibAopProxy.java:738) ~[spring-aop-7.1.0.jar:7.1.0]

at com.salesianos.dam.oposiciones.service.TestService$$SpringCGLIB$$0.obtenerTestsPorSemana(<generated>) ~[classes/:na]

at com.salesianos.dam.oposiciones.controller.EstadisticasTestController.getTestsPorSemana(EstadisticasTestController.java:37) ~[classes/:na]

at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]

at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]

at org.springframework.web.method.support.InvocableHandlerMethod.doInvoke(InvocableHandlerMethod.java:252) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.method.support.InvocableHandlerMethod.invokeForRequest(InvocableHandlerMethod.java:184) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.ServletInvocableHandlerMethod.invokeAndHandle(ServletInvocableHandlerMethod.java:117) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.invokeHandlerMethod(RequestMappingHandlerAdapter.java:938) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.handleInternal(RequestMappingHandlerAdapter.java:857) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.AbstractHandlerMethodAdapte

¡Ya está casi listo! El NullPointerException del usuario ya se solucionó y la aplicación arrancó correctamente.

Ahora el único error que sale al hacer la petición es este:

Plaintext
org.h2.jdbc.JdbcSQLSyntaxErrorException: Columna "R.FECHA_FIN" no encontrada
Column "R.FECHA_FIN" not found; SQL statement:
...
WHERE r.usuario_id = ?
  AND r.estado = ?
  AND r.fecha_fin >= ?
¿Qué pasa?
En tu tabla realizacion de H2 la columna de fecha no se llama fecha_fin. (En tu proyecto, en otras entidades, se usa fechaAlta, así que en realizacion probablemente se llame fecha_alta, fecha_envio, fecha_finalizacion o fecha_realizacion).

Cómo verlo en 10 segundos y arreglarlo:
Abre tu archivo Realizacion.java y mira cómo se llama exactamente el campo de fecha que usas al enviar/finalizar el test (por ejemplo: fechaEnvio, fechaFinalizacion, fechaAlta o createdAt).

Sustituye fecha_fin en la query de EstadisticasTestRepository.java por el nombre de esa columna en snake_case (o el que tenga en @Column(name = "...")).

Por ejemplo, si en Realizacion.java se llama fechaEnvio, la consulta quedaría:

Java
@Query(value = """
        SELECT
            EXTRACT(YEAR FROM r.fecha_envio) AS anio,
            EXTRACT(WEEK FROM r.fecha_envio) AS semana,
            COUNT(r.id) AS totalTests,
            AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia
        FROM realizacion r
        WHERE r.usuario_id = :usuarioId
          AND r.estado = :estado
          AND r.fecha_envio >= :desde
          AND r.puntuacion_maxima > 0
          AND r.puntuacion_obtenida IS NOT NULL
        GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)
        ORDER BY anio ASC, semana ASC
        """, nativeQuery = true)
List<TestsPorSemanaDto> obtenerTestsPorSemana(
        @Param("usuarioId") Long usuarioId,
        @Param("estado") String estado,
        @Param("desde") LocalDateTime desde
);
(Si prefieres no buscarlo en el código, también puedes entrar en la consola de H2 en http://localhost:8080/h2-console, desplegar la tabla REALIZACION y ver el nombre exacto de la columna).

Si me pegas los campos de tu clase Realizacion.java, te devuelvo la consulta exacta para copiar y pegar.

package com.salesianos.dam.oposiciones.repo;



import com.salesianos.dam.oposiciones.dto.TestsPorSemanaDto;

import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;

import com.salesianos.dam.oposiciones.model.Estado;

import com.salesianos.dam.oposiciones.model.Test;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;



import java.time.LocalDateTime;

import java.util.List;



public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {



@Query("""

SELECT new com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto(

e.id,

e.nombre,

AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0),

COUNT(r.id)

)

FROM Realizacion r

JOIN r.test t

JOIN t.etiquetas e

WHERE r.usuario.id = :usuarioId

AND r.estado = :estado

AND r.puntuacionMaxima > 0

AND r.puntuacionObtenida IS NOT NULL

GROUP BY e.id, e.nombre

ORDER BY e.nombre ASC

""")

List<EtiquetaNotaMediaDto> calcularNotaMediaPorEtiqueta(

@Param("usuarioId") Long usuarioId,

@Param("estado") Estado estado

);



@Query(value = """

SELECT

EXTRACT(YEAR FROM r.fecha_fin) AS anio,

EXTRACT(WEEK FROM r.fecha_fin) AS semana,

COUNT(r.id) AS totalTests,

AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = :usuarioId

AND r.estado = :estado

AND r.fechaEnvio >= :desde

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_fin), EXTRACT(WEEK FROM r.fecha_fin)

ORDER BY anio ASC, semana ASC

""", nativeQuery = true)

List<TestsPorSemanaDto> obtenerTestsPorSemana(

@Param("usuarioId") Long usuarioId,

@Param("estado") String estado,

@Param("desde") LocalDateTime desde

);

}

En la consulta obtenerTestsPorSemana tienes dos pequeños errores en los nombres de las columnas (como es nativeQuery = true, debes usar los nombres exactos de la base de datos en snake_case, no en camelCase de Java):

En el SELECT y el GROUP BY seguía poniendo r.fecha_fin.

En el WHERE pusiste r.fechaEnvio (en camelCase), cuando en SQL nativo la columna se llamará r.fecha_envio.

Aquí tienes tu EstadisticasTestRepository.java ya corregido y listo para copiar y pegar:

Java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.dto.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto(
                e.id,
                e.nombre,
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0),
                COUNT(r.id)
            )
            FROM Realizacion r
            JOIN r.test t
            JOIN t.etiquetas e
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY e.id, e.nombre
            ORDER BY e.nombre ASC
            """)
    List<EtiquetaNotaMediaDto> calcularNotaMediaPorEtiqueta(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado
    );

    @Query(value = """
        SELECT
            EXTRACT(YEAR FROM r.fecha_envio) AS anio,
            EXTRACT(WEEK FROM r.fecha_envio) AS semana,
            COUNT(r.id) AS totalTests,
            AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia
        FROM realizacion r
        WHERE r.usuario_id = :usuarioId
          AND r.estado = :estado
          AND r.fecha_envio >= :desde
          AND r.puntuacion_maxima > 0
          AND r.puntuacion_obtenida IS NOT NULL
        GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)
        ORDER BY anio ASC, semana ASC
Has parado esta respuesta
package com.salesianos.dam.oposiciones.model;



import jakarta.persistence.*;

import jakarta.validation.constraints.NotNull;

import lombok.*;

import org.hibernate.annotations.CreationTimestamp;



import java.math.BigDecimal;

import java.time.Instant;

import java.util.HashSet;

import java.util.Set;



@Getter

@Setter

@ToString

@NoArgsConstructor

@AllArgsConstructor

@Builder

@Entity

public class Realizacion {



@Id

@GeneratedValue

private Long id;



@NotNull(message = "El usuario de la realización es obligatorio")

@ManyToOne(fetch = FetchType.LAZY, optional = false)

@JoinColumn(name = "usuario_id", nullable = false)

@ToString.Exclude

private Usuario usuario;



@NotNull(message = "El test de la realización es obligatorio")

@ManyToOne(fetch = FetchType.LAZY, optional = false)

@JoinColumn(name = "test_id", nullable = false)

@ToString.Exclude

private Test test;



@Builder.Default

@Enumerated(EnumType.STRING)

@Column(nullable = false, length = 20)

private Estado estado = Estado.EN_CURSO;



@CreationTimestamp

@Column(nullable = false, updatable = false)

private Instant fechaInicio;



private Instant fechaEnvio;



@Column(precision = 7, scale = 2)

private BigDecimal puntuacionObtenida;



@Column(nullable = false, precision = 7, scale = 2)

private BigDecimal puntuacionMaxima;



@Builder.Default

@OneToMany(mappedBy = "realizacion", cascade = CascadeType.ALL, orphanRemoval = true)

@ToString.Exclude

private Set<RespuestaUsuario> respuestas = new HashSet<>();



public void addRespuestaUsuario(RespuestaUsuario respuestaUsuario) {

respuestas.add(respuestaUsuario);

respuestaUsuario.setRealizacion(this);

}



public void removeRespuestaUsuario(RespuestaUsuario respuestaUsuario) {

respuestas.remove(respuestaUsuario);

respuestaUsuario.setRealizacion(null);

}



@Override

public final boolean equals(Object o) {

if (this == o) return true;

if (!(o instanceof Realizacion other)) return false;

return id != null && id.equals(other.getId());

}



@Override

public final int hashCode() {

return Realizacion.class.hashCode();

}

}

¡Perfecto! Con tu clase Realizacion ya vemos el detalle clave: el campo de fecha se llama fechaEnvio (columna fecha_envio en SQL nativo) y es de tipo java.time.Instant, no LocalDateTime.

Aquí tienes los dos archivos ajustados al milímetro para que funcione a la primera en Spring Boot 4 + Hibernate 7 + H2:

1. EstadisticasTestRepository.java
Cambia el tipo del parámetro desde a Instant y usa r.fecha_envio en toda la consulta nativa:

Java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.dto.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto(
                e.id,
                e.nombre,
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0),
                COUNT(r.id)
            )
            FROM Realizacion r
            JOIN r.test t
            JOIN t.etiquetas e
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY e.id, e.nombre
            ORDER BY e.nombre ASC
            """)
    List<EtiquetaNotaMediaDto> calcularNotaMediaPorEtiqueta(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado
    );

    @Query(value = """
        SELECT
            EXTRACT(YEAR FROM r.fecha_envio) AS anio,
            EXTRACT(WEEK FROM r.fecha_envio) AS semana,
            COUNT(r.id) AS totalTests,
            AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS notaMedia
        FROM realizacion r
        WHERE r.usuario_id = :usuarioId
          AND r.estado = :estado
          AND r.fecha_envio >= :desde
          AND r.puntuacion_maxima > 0
          AND r.puntuacion_obtenida IS NOT NULL
        GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)
        ORDER BY anio ASC, semana ASC
        """, nativeQuery = true)
    List<TestsPorSemanaDto> obtenerTestsPorSemana(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") String estado,
            @Param("desde") Instant desde
    );
}
2. TestService.java
Actualiza el cálculo de desde para usar Instant con ChronoUnit.DAYS:

Java
@Transactional(readOnly = true)
public List<TestsPorSemanaDto> obtenerTestsPorSemana(Long usuarioId, int semanas) {
    Instant desde = Instant.now().minus(semanas * 7L, ChronoUnit.DAYS);
    return estadisticasTestRepository.obtenerTestsPorSemana(
            usuarioId,
            Estado.FINALIZADO.name(),
            desde
    );
}
(No olvides el import java.time.Instant; y java.time.temporal.ChronoUnit;).

Con esto, la columna en H2 (fecha_envio), el tipo Java (Instant) y la consulta SQL nativa quedan 100% alineados con tu entidad Realizacion.

Request URL

http://localhost:8080/estadisticas/tests-por-semana?semanas=8

Request method

GET

Status code

400 Bad Request

Remote address

[::1]:8080

Referrer policy

strict-origin-when-cross-origin

Un 400 Bad Request en GET http://localhost:8080/estadisticas/tests-por-semana?semanas=8 casi siempre se debe a una de estas tres cosas en Spring Boot:

Error al ejecutar la consulta nativa o mapear el resultado a TestsPorSemanaDto si tu GlobalExceptionHandler captura excepciones de validación/negocio o IllegalArgumentException como 400.

Valor de Estado incorrecto: si en tu enum Estado no existe FINALIZADO (o si tienes ENVIADO, CORREGIDO, etc.), o si hay un fallo de conversión de tipos en el record TestsPorSemanaDto (EXTRACT(...) en H2 devuelve Integer o Long y AVG(...) devuelve Double, pero en SQL nativo a veces Hibernate no encuentra el constructor exacto del record).

Conflicto de rutas o parámetros (por ejemplo, si otro @GetMapping("/estadisticas/{algo}") está capturando "tests-por-semana" e intentando convertirlo a un Long id, lo que siempre da un 400 Bad Request).

Cómo ver el motivo exacto en 5 segundos
Revisa la respuesta (Response) de esa petición en la pestaña Network de Chrome/Edge (DevTools) o la consola de IntelliJ. Ahí te dirá el mensaje exacto del 400.

Mientras tanto, la solución más rápida y segura para el mapeo de H2 → TestsPorSemanaDto:
En Spring Data JPA, las native queries no siempre mapean bien a un record por nombre de alias si el tipo numérico de H2 difiere (BIGINT vs INTEGER o NUMERIC vs DOUBLE). Si el 400 viene de un ConverterNotFoundException o error de constructor, usa una interfaz de proyección o CAST:

Java
@Query(value = """
    SELECT
        CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,
        CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,
        COUNT(r.id) AS totalTests,
        CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia
    FROM realizacion r
    WHERE r.usuario_id = :usuarioId
      AND r.estado = :estado
      AND r.fecha_envio >= :desde
      AND r.puntuacion_maxima > 0
      AND r.puntuacion_obtenida IS NOT NULL
    GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)
    ORDER BY anio ASC, semana ASC
    """, nativeQuery = true)
List<TestsPorSemanaDto> obtenerTestsPorSemana(
        @Param("usuarioId") Long usuarioId,
        @Param("estado") String estado,
        @Param("desde") Instant desde
);
Pega el JSON de la pestaña Response (o el error de la consola de Spring Boot) y te digo al momento cuál es la línea exacta que está devolviendo el 400.

Ahora necesito que no este al final de la página, si no en su bloque más arriba <div class="container py-4">

<!-- Cabecera del perfil -->

<div class="d-flex align-items-center gap-3 mb-4">

<div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"

style="width: 52px; height: 52px;">

{{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}

</div>

<div>

<h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>

<p class="text-secondary small mb-0">{{ usuario()?.email }}</p>

</div>

</div>



<!-- Navegación por pestañas -->

<ul class="nav nav-tabs mb-4">

<li class="nav-item">

<button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"

(click)="pestanaActiva.set('ESTADISTICAS')">

Estadísticas

</button>

</li>

<li class="nav-item">

<button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"

(click)="pestanaActiva.set('DATOS')">

Mis datos

</button>

</li>

</ul>



@if (pestanaActiva() === 'ESTADISTICAS') {

<app-panel-estadisticas-page />



<!-- Actividad semanal (GET /estadisticas/tests-por-semana) -->

<section class="card border-0 shadow-sm rounded-3 mt-4">

<div class="card-body p-4">

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">

<div>

<h2 class="h5 fw-semibold text-dark mb-0">Actividad semanal</h2>

<small class="text-secondary">

Tests completados y nota media en las últimas {{ semanasSeleccionadas() }} semanas

</small>

</div>



<div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">

@for (rango of [4, 8, 12]; track rango) {

<button type="button" class="btn" [class.btn-primary]="semanasSeleccionadas() === rango"

[class.btn-outline-primary]="semanasSeleccionadas() !== rango"

(click)="cambiarRangoSemanas(rango)">

{{ rango }} sem.

</button>

}

</div>

</div>



@if (cargandoActividad()) {

<div class="text-center py-4 text-secondary small">

<div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>

Cargando actividad semanal...

</div>

} @else if (errorActividad()) {

<div class="alert alert-danger mb-0 small" role="alert">

{{ errorActividad() }}

</div>

} @else if (actividadSemanal().length === 0) {

<div class="text-center py-4 text-secondary small">

Aún no hay tests completados en este periodo.

</div>

} @else {

<!-- Resumen rápido del periodo -->

<div class="d-flex gap-4 mb-4 small">

<div>

<span class="text-secondary d-block">Total tests</span>

<strong class="fs-5 text-dark">{{ totalTestsPeriodo() }}</strong>

</div>

<div>

<span class="text-secondary d-block">Nota media</span>

<strong class="fs-5 text-dark">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>

</div>

</div>



<!-- Gráfica de barras -->

<div class="d-flex align-items-end justify-content-around gap-2" style="height: 180px;">

@for (item of actividadSemanal(); track item.anio + '-' + item.semana) {

<div class="d-flex flex-column align-items-center h-100 flex-grow-1" style="max-width: 72px;">

<small class="text-secondary mb-1">{{ item.totalTests }}</small>

<div class="w-100 flex-grow-1 d-flex align-items-end">

<div class="w-100 rounded-top bg-primary"

[style.height.%]="calcularAlturaBarra(item.totalTests)" [title]="

'Semana ' +

item.semana +

'/' +

item.anio +

' — ' +

item.totalTests +

' tests · Nota media: ' +

(item.notaMedia | number: '1.1-2')

"></div>

</div>

<small class="text-secondary mt-2">S{{ item.semana }}</small>

</div>

}

</div>

}

</div>

</section>

} @else {

<!-- Pestaña Mis datos -->

<div class="card border-0 shadow-sm rounded-3">

<div class="card-body p-4">

@if (exitoPerfil()) {

<div class="alert alert-success py-2 small mb-3" role="alert">

{{ exitoPerfil() }}

</div>

}



<div class="row g-3 align-items-center">

<div class="col-md-4">

<label class="text-secondary small d-block">Nombre</label>

<div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>

</div>

<div class="col-md-4">

<label class="text-secondary small d-block">Correo electrónico</label>

<div class="fw-semibold text-dark">{{ usuario()?.email }}</div>

</div>

<div class="col-md-4">

<label class="text-secondary small d-block">Contraseña</label>

<div class="fw-semibold text-dark">{{ passwordEnmascarada() }}</div>

</div>

</div>



<div class="d-flex flex-wrap gap-2 mt-4">

<button type="button" class="btn btn-primary btn-sm rounded-3 px-3" (click)="abrirModalEditar()">

Editar datos

</button>

<button type="button" class="btn btn-outline-secondary btn-sm rounded-3 px-3"

(click)="abrirModalPassword()">

Cambiar contraseña

</button>

</div>

</div>

</div>

}

</div>



<!-- Modal para editar perfil -->

@if (mostrarModalEditar()) {

<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">

<div class="modal-dialog modal-dialog-centered">

<div class="modal-content rounded-4 border-0 shadow">

<div class="modal-header border-bottom-0 pb-0">

<h2 class="modal-title h5 fw-bold">Editar mis datos</h2>

<button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModalEditar()"></button>

</div>



<form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">

<div class="modal-body">

@if (errorPerfil()) {

<div class="alert alert-danger py-2 small" role="alert">

{{ errorPerfil() }}

</div>

}



<div class="mb-3">

<label for="perfilNombre" class="form-label small fw-medium">Nombre</label>

<input id="perfilNombre" type="text" class="form-control rounded-3" formControlName="nombre" />

</div>



<div class="mb-2">

<label for="perfilEmail" class="form-label small fw-medium">Correo electrónico</label>

<input id="perfilEmail" type="email" class="form-control rounded-3" formControlName="email" />

</div>

</div>



<div class="modal-footer border-top-0 pt-0">

<button type="button" class="btn btn-light rounded-3" (click)="cerrarModalEditar()">

Cancelar

</button>

<button type="submit" class="btn btn-primary rounded-3" [disabled]="guardandoPerfil()">

@if (guardandoPerfil()) {

<span class="spinner-border spinner-border-sm me-1" role="status"></span>

}

Guardar cambios

</button>

</div>

</form>

</div>

</div>

</div>

}



<!-- Modal para cambiar contraseña -->

@if (mostrarModalPassword()) {

<app-cambiar-password (cerrar)="cerrarModalPassword()" />

}

Solo tienes que mover el bloque <section> de Actividad semanal justo encima de <app-panel-estadisticas-page />, cambiando mt-4 por mb-4 para que mantenga el margen inferior respecto al panel de estadísticas.

Aquí tienes el HTML completo ya reordenado:

HTML
<div class="container py-4">
    <!-- Cabecera del perfil -->
    <div class="d-flex align-items-center gap-3 mb-4">
        <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"
            style="width: 52px; height: 52px;">
            {{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}
        </div>
        <div>
            <h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>
            <p class="text-secondary small mb-0">{{ usuario()?.email }}</p>
        </div>
    </div>

    <!-- Navegación por pestañas -->
    <ul class="nav nav-tabs mb-4">
        <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"
                (click)="pestanaActiva.set('ESTADISTICAS')">
                Estadísticas
            </button>
        </li>
        <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"
                (click)="pestanaActiva.set('DATOS')">
                Mis datos
            </button>
        </li>
    </ul>

    @if (pestanaActiva() === 'ESTADISTICAS') {
    <!-- Actividad semanal (GET /estadisticas/tests-por-semana) -->
    <section class="card border-0 shadow-sm rounded-3 mb-4">
        <div class="card-body p-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div>
                    <h2 class="h5 fw-semibold text-dark mb-0">Actividad semanal</h2>
                    <small class="text-secondary">
                        Tests completados y nota media en las últimas {{ semanasSeleccionadas() }} semanas
                    </small>
                </div>

                <div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">
                    @for (rango of [4, 8, 12]; track rango) {
                    <button type="button" class="btn" [class.btn-primary]="semanasSeleccionadas() === rango"
                        [class.btn-outline-primary]="semanasSeleccionadas() !== rango"
                        (click)="cambiarRangoSemanas(rango)">
                        {{ rango }} sem.
                    </button>
                    }
                </div>
            </div>

            @if (cargandoActividad()) {
            <div class="text-center py-4 text-secondary small">
                <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
                Cargando actividad semanal...
            </div>
            } @else if (errorActividad()) {
            <div class="alert alert-danger mb-0 small" role="alert">
                {{ errorActividad() }}
            </div>
            } @else if (actividadSemanal().length === 0) {
            <div class="text-center py-4 text-secondary small">
                Aún no hay tests completados en este periodo.
            </div>
            } @else {
            <!-- Resumen rápido del periodo -->
            <div class="d-flex gap-4 mb-4 small">
                <div>
                    <span class="text-secondary d-block">Total tests</span>
                    <strong class="fs-5 text-dark">{{ totalTestsPeriodo() }}</strong>
                </div>
                <div>
                    <span class="text-secondary d-block">Nota media</span>
                    <strong class="fs-5 text-dark">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>
                </div>
            </div>

            <!-- Gráfica de barras -->
            <div class="d-flex align-items-end justify-content-around gap-2" style="height: 180px;">
                @for (item of actividadSemanal(); track item.anio + '-' + item.semana) {
                <div class="d-flex flex-column align-items-center h-100 flex-grow-1" style="max-width: 72px;">
                    <small class="text-secondary mb-1">{{ item.totalTests }}</small>
                    <div class="w-100 flex-grow-1 d-flex align-items-end">
                        <div class="w-100 rounded-top bg-primary"
                            [style.height.%]="calcularAlturaBarra(item.totalTests)" [title]="
                      'Semana ' +
                      item.semana +
                      '/' +
                      item.anio +
                      ' — ' +
                      item.totalTests +
                      ' tests · Nota media: ' +
                      (item.notaMedia | number: '1.1-2')
                    "></div>
                    </div>
                    <small class="text-secondary mt-2">S{{ item.semana }}</small>
                </div>
                }
            </div>
            }
        </div>
    </section>

    <app-panel-estadisticas-page />
    } @else {
    <!-- Pestaña Mis datos -->
    <div class="card border-0 shadow-sm rounded-3">
        <div class="card-body p-4">
            @if (exitoPerfil()) {
            <div class="alert alert-success py-2 small mb-3" role="alert">
                {{ exitoPerfil() }}
            </div>
            }

            <div class="row g-3 align-items-center">
                <div class="col-md-4">
                    <label class="text-secondary small d-block">Nombre</label>
                    <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
                </div>
                <div class="col-md-4">
                    <label class="text-secondary small d-block">Correo electrónico</label>
                    <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
                </div>
                <div class="col-md-4">
                    <label class="text-secondary small d-block">Contraseña</label>
                    <div class="fw-semibold text-dark">{{ passwordEnmascarada() }}</div>
                </div>
            </div>

            <div class="d-flex flex-wrap gap-2 mt-4">
                <button type="button" class="btn btn-primary btn-sm rounded-3 px-3" (click)="abrirModalEditar()">
                    Editar datos
                </button>
                <button type="button" class="btn btn-outline-secondary btn-sm rounded-3 px-3"
                    (click)="abrirModalPassword()">
                    Cambiar contraseña
                </button>
            </div>
        </div>
    </div>
    }
</div>

<!-- Modal para editar perfil -->
@if (mostrarModalEditar()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">Editar mis datos</h2>
                <button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModalEditar()"></button>
            </div>

            <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
                <div class="modal-body">
                    @if (errorPerfil()) {
                    <div class="alert alert-danger py-2 small" role="alert">
                        {{ errorPerfil() }}
                    </div>
                    }

                    <div class="mb-3">
                        <label for="perfilNombre" class="form-label small fw-medium">Nombre</label>
                        <input id="perfilNombre" type="text" class="form-control rounded-3" formControlName="nombre" />
                    </div>

                    <div class="mb-2">
                        <label for="perfilEmail" class="form-label small fw-medium">Correo electrónico</label>
                        <input id="perfilEmail" type="email" class="form-control rounded-3" formControlName="email" />
                    </div>
                </div>

                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-light rounded-3" (click)="cerrarModalEditar()">
                        Cancelar
                    </button>
                    <button type="submit" class="btn btn-primary rounded-3" [disabled]="guardandoPerfil()">
                        @if (guardandoPerfil()) {
                        <span class="spinner-border spinner-border-sm me-1" role="status"></span>
                        }
                        Guardar cambios
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
}

<!-- Modal para cambiar contraseña -->
@if (mostrarModalPassword()) {
<app-cambiar-password (cerrar)="cerrarModalPassword()" />
}
esta en esta seccion <div _ngcontent-ng-c585347638="" class="container-fluid py-4 px-4 px-lg-5"><h1 _ngcontent-ng-c585347638="" class="h3 fw-bold text-dark mb-1">Panel de estadísticas</h1><p _ngcontent-ng-c585347638="" class="text-secondary small mb-4">Tu progreso en los tests realizados.</p><div _ngcontent-ng-c585347638="" class="row g-3"><div _ngcontent-ng-c585347638="" class="col-12 col-lg-6"><div _ngcontent-ng-c585347638="" class="card border rounded-4 shadow-none h-100"><div _ngcontent-ng-c585347638="" class="card-body p-4"><h2 _ngcontent-ng-c585347638="" class="h6 fw-semibold text-dark">Actividad semanal</h2><p _ngcontent-ng-c585347638="" class="text-secondary small mb-0">Próximamente.</p></div></div></div><div _ngcontent-ng-c585347638="" class="col-12 col-lg-6"><div _ngcontent-ng-c585347638="" class="card border rounded-4 shadow-none h-100"><div _ngcontent-ng-c585347638="" class="card-body p-4"><h2 _ngcontent-ng-c585347638="" class="h6 fw-semibold text-dark">Preguntas más falladas</h2><p _ngcontent-ng-c585347638="" class="text-secondary small mb-0">Próximamente.</p></div></div></div><div _ngcontent-ng-c585347638="" class="col-12 col-lg-6"><div _ngcontent-ng-c585347638="" class="card border rounded-4 shadow-none h-100"><div _ngcontent-ng-c585347638="" class="card-body p-4"><app-nota-media-etiquetas-chart _ngcontent-ng-c585347638="" _nghost-ng-c3619062993=""><div _ngcontent-ng-c3619062993="" class="h-100 d-flex flex-column"><div _ngcontent-ng-c3619062993="" class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3"><h2 _ngcontent-ng-c3619062993="" class="h6 fw-semibold text-dark mb-0">Mi nota media por etiqueta</h2><button _ngcontent-ng-c3619062993="" type="button" class="btn btn-outline-secondary btn-sm" aria-pressed="false"> Ver como tabla </button><!--container--></div><!--container--><!--container--><!--container--><!--container--><div _ngcontent-ng-c3619062993="" role="img" aria-label="Gráfico de barras horizontales con tu nota media por etiqueta en escala de 0 a 10" class="chart-container"><div _ngcontent-ng-c3619062993="" class="chart-scale d-flex justify-content-between small text-secondary mb-2"><span _ngcontent-ng-c3619062993="">0</span><span _ngcontent-ng-c3619062993="" class="fw-semibold text-dark">5 (Aprobado)</span><span _ngcontent-ng-c3619062993="">10</span></div><div _ngcontent-ng-c3619062993="" class="chart-bars position-relative d-flex flex-column gap-3"><div _ngcontent-ng-c3619062993="" aria-hidden="true" class="aprobado-line"></div><div _ngcontent-ng-c3619062993="" class="chart-row"><div _ngcontent-ng-c3619062993="" class="d-flex justify-content-between align-items-baseline gap-2 mb-1"><span _ngcontent-ng-c3619062993="" class="small fw-medium text-dark text-truncate" title="Derecho Administrativo"> Derecho Administrativo </span><span _ngcontent-ng-c3619062993="" class="small fw-semibold text-nowrap"> 10.0 / 10 <span _ngcontent-ng-c3619062993="" class="text-secondary fw-normal"> (1) </span></span></div><div _ngcontent-ng-c3619062993="" class="bar-track rounded-2 position-relative"><div _ngcontent-ng-c3619062993="" class="bar-fill rounded-2 h-100 d-flex align-items-center justify-content-end px-2 bar-aprobado" style="width: 100%;"><span _ngcontent-ng-c3619062993="" class="visually-hidden"> Aprobado </span></div></div></div><div _ngcontent-ng-c3619062993="" class="chart-row"><div _ngcontent-ng-c3619062993="" class="d-flex justify-content-between align-items-baseline gap-2 mb-1"><span _ngcontent-ng-c3619062993="" class="small fw-medium text-dark text-truncate" title="Constitución"> Constitución </span><span _ngcontent-ng-c3619062993="" class="small fw-semibold text-nowrap"> 6.25 / 10 <span _ngcontent-ng-c3619062993="" class="text-secondary fw-normal"> (2) </span></span></div><div _ngcontent-ng-c3619062993="" class="bar-track rounded-2 position-relative"><div _ngcontent-ng-c3619062993="" class="bar-fill rounded-2 h-100 d-flex align-items-center justify-content-end px-2 bar-aprobado" style="width: 62.5%;"><span _ngcontent-ng-c3619062993="" class="visually-hidden"> Aprobado </span></div></div></div><!--container--></div><div _ngcontent-ng-c3619062993="" class="d-flex flex-wrap gap-3 mt-3 small text-secondary"><span _ngcontent-ng-c3619062993="" class="d-inline-flex align-items-center gap-1"><span _ngcontent-ng-c3619062993="" aria-hidden="true" class="legend-dot bar-aprobado"></span> ✓ Aprobado (≥ 5) </span><span _ngcontent-ng-c3619062993="" class="d-inline-flex align-items-center gap-1"><span _ngcontent-ng-c3619062993="" aria-hidden="true" class="legend-dot bar-suspenso"></span> ✗ Suspenso (&lt; 5) </span></div></div><!--container--></div></app-nota-media-etiquetas-chart></div></div></div><div _ngcontent-ng-c585347638="" class="col-12 col-lg-6"><div _ngcontent-ng-c585347638="" class="card border rounded-4 shadow-none h-100"><div _ngcontent-ng-c585347638="" class="card-body p-4"><h2 _ngcontent-ng-c585347638="" class="h6 fw-semibold text-dark">Evolución de tus notas</h2><app-evolucion-notas _ngcontent-ng-c585347638=""><!--container--><canvas basechart="" width="794" height="397" style="display: block; box-sizing: border-box; height: 198.5px; width: 397px;"></canvas><!--container--><!--container--></app-evolucion-notas></div></div></div></div></div>

¡Ahora sí! Ese HTML que me acabas de pasar es el de PanelEstadisticasPage (panel-estadisticas-page.html), que ya tiene el grid 2×2 con las cuatro tarjetas:

Actividad semanal (con el texto "Próximamente.")

Preguntas más falladas (con el texto "Próximamente.")

<app-nota-media-etiquetas-chart />

<app-evolucion-notas />

Así que quita el bloque de Actividad semanal de usuario-perfil-page.html y usuario-perfil-page.ts (déjalo limpio solo con <app-panel-estadisticas-page />) y ponlo directamente dentro de panel-estadisticas-page.ts y panel-estadisticas-page.html.

1. En panel-estadisticas-page.html
Reemplaza el contenido de la primera tarjeta (Actividad semanal, donde ponía "Próximamente.") por la gráfica de barras:

HTML
<div class="col-12 col-lg-6">
  <div class="card border rounded-4 shadow-none h-100">
    <div class="card-body p-4">
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div>
          <h2 class="h6 fw-semibold text-dark mb-0">Actividad semanal</h2>
          <small class="text-secondary">
            Últimas {{ semanasSeleccionadas() }} semanas
          </small>
        </div>

        <div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">
          @for (rango of [4, 8, 12]; track rango) {
            <button
              type="button"
              class="btn"
              [class.btn-primary]="semanasSeleccionadas() === rango"
              [class.btn-outline-primary]="semanasSeleccionadas() !== rango"
              (click)="cambiarRangoSemanas(rango)"
            >
              {{ rango }} sem.
            </button>
          }
        </div>
      </div>

      @if (cargandoActividad()) {
        <div class="text-center py-4 text-secondary small">
          <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
          Cargando actividad semanal...
        </div>
      } @else if (errorActividad()) {
        <div class="alert alert-danger mb-0 small" role="alert">
          {{ errorActividad() }}
        </div>
      } @else if (actividadSemanal().length === 0) {
        <div class="text-center py-4 text-secondary small">
          Aún no hay tests completados en este periodo.
        </div>
      } @else {
        <!-- Resumen rápido -->
        <div class="d-flex gap-4 mb-3 small">
          <div>
            <span class="text-secondary d-block">Total tests</span>
            <strong class="fs-5 text-dark">{{ totalTestsPeriodo() }}</strong>
          </div>
          <div>
            <span class="text-secondary d-block">Nota media</span>
            <strong class="fs-5 text-dark">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>
          </div>
        </div>

        <!-- Gráfica de barras -->
        <div class="d-flex align-items-end justify-content-around gap-2" style="height: 150px;">
          @for (item of actividadSemanal(); track item.anio + '-' + item.semana) {
            <div
              class="d-flex flex-column align-items-center h-100 flex-grow-1"
              style="max-width: 60px;"
            >
              <small class="text-secondary mb-1">{{ item.totalTests }}</small>
              <div class="w-100 flex-grow-1 d-flex align-items-end">
                <div
                  class="w-100 rounded-top bg-primary"
                  [style.height.%]="calcularAlturaBarra(item.totalTests)"
                  [title]="
                    'Semana ' +
                    item.semana +
                    '/' +
                    item.anio +
                    ' — ' +
                    item.totalTests +
                    ' tests · Nota media: ' +
                    (item.notaMedia | number: '1.1-2')
                  "
                ></div>
              </div>
              <small class="text-secondary mt-2">S{{ item.semana }}</small>
            </div>
          }
        </div>
      }
    </div>
  </div>
</div>
2. En panel-estadisticas-page.ts
Asegúrate de tener en PanelEstadisticasPage los imports (CommonModule, EstadisticasService, TestsPorSemana, y tus componentes hijos NotaMediaEtiquetasChart y EvolucionNotas), más la lógica de la actividad semanal:

TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EstadisticasService } from '../../../services/estadisticas.service';
import { TestsPorSemana } from '../../../interfaces/estadistica';
import { NotaMediaEtiquetasChart } from '../nota-media-etiquetas-chart/nota-media-etiquetas-chart';
import { EvolucionNotas } from '../evolucion-notas/evolucion-notas';

@Component({
  selector: 'app-panel-estadisticas-page',
  standalone: true,
  imports: [CommonModule, NotaMediaEtiquetasChart, EvolucionNotas],
  templateUrl: './panel-estadisticas-page.html',
  styleUrl: './panel-estadisticas-page.css',
})
export class PanelEstadisticasPage implements OnInit {
  private readonly estadisticasService = inject(EstadisticasService);

  readonly semanasSeleccionadas = signal<number>(8);
  readonly actividadSemanal = signal<TestsPorSemana[]>([]);
  readonly cargandoActividad = signal<boolean>(false);
  readonly errorActividad = signal<string | null>(null);

  readonly maxTestsSemana = computed(() => {
    const lista = this.actividadSemanal();
    if (lista.length === 0) return 1;
    return Math.max(...lista.map((item) => item.totalTests), 1);
  });

  readonly totalTestsPeriodo = computed(() =>
    this.actividadSemanal().reduce((acc, item) => acc + item.totalTests, 0)
  );

  readonly notaMediaPeriodo = computed(() => {
    const lista = this.actividadSemanal();
    const total = this.totalTestsPeriodo();
    if (lista.length === 0 || total === 0) return 0;

    const sumaPonderada = lista.reduce(
      (acc, item) => acc + item.notaMedia * item.totalTests,
      0
    );
    return sumaPonderada / total;
  });

  ngOnInit(): void {
    this.cargarActividadSemanal();
  }

  cargarActividadSemanal(): void {
    this.cargandoActividad.set(true);
    this.errorActividad.set(null);

    this.estadisticasService
      .getTestsPorSemana(this.semanasSeleccionadas())
      .subscribe({
        next: (datos) => {
          this.actividadSemanal.set(datos);
          this.cargandoActividad.set(false);
        },
        error: (err) => {
          console.error('Error al cargar actividad semanal:', err);
          this.errorActividad.set('No se pudo cargar la actividad semanal.');
          this.cargandoActividad.set(false);
        },
      });
  }

  cambiarRangoSemanas(semanas: number): void {
    if (this.semanasSeleccionadas() === semanas) return;
    this.semanasSeleccionadas.set(semanas);
    this.cargarActividadSemanal();
  }

  calcularAlturaBarra(totalTests: number): number {
    return Math.max((totalTests / this.maxTestsSemana()) * 100, 6);
  }
}
(Ajusta los paths de NotaMediaEtiquetasChart y EvolucionNotas a los nombres exactos de sus carpetas/clases si ya los tenías importados en tu panel-estadisticas-page.ts).

Con esto, la gráfica de Actividad semanal aparecerá integrada directamente en su propia tarjeta arriba a la izquierda, justo al lado de Preguntas más falladas.

nota media etiquetas chart no existe. esta es la ruta de las stats semanales import { EstadisticasSemanal } from '../../../services/estadisticas-semanal';

¡Perfecto! Aquí tienes tu panel-estadisticas-page.ts corregido: quitamos NotaMediaEtiquetasChart y usamos tu import exacto EstadisticasSemanal desde '../../../services/estadisticas-semanal'.

TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EstadisticasSemanal } from '../../../services/estadisticas-semanal';
import { TestsPorSemana } from '../../../interfaces/estadistica';
import { EvolucionNotas } from '../evolucion-notas/evolucion-notas';

@Component({
  selector: 'app-panel-estadisticas-page',
  standalone: true,
  imports: [CommonModule, EvolucionNotas],
  templateUrl: './panel-estadisticas-page.html',
  styleUrl: './panel-estadisticas-page.css',
})
export class PanelEstadisticasPage implements OnInit {
  private readonly estadisticasSemanal = inject(EstadisticasSemanal);

  readonly semanasSeleccionadas = signal<number>(8);
  readonly actividadSemanal = signal<TestsPorSemana[]>([]);
  readonly cargandoActividad = signal<boolean>(false);
  readonly errorActividad = signal<string | null>(null);

  readonly maxTestsSemana = computed(() => {
    const lista = this.actividadSemanal();
    if (lista.length === 0) return 1;
    return Math.max(...lista.map((item) => item.totalTests), 1);
  });

  readonly totalTestsPeriodo = computed(() =>
    this.actividadSemanal().reduce((acc, item) => acc + item.totalTests, 0)
  );

  readonly notaMediaPeriodo = computed(() => {
    const lista = this.actividadSemanal();
    const total = this.totalTestsPeriodo();
    if (lista.length === 0 || total === 0) return 0;

    const sumaPonderada = lista.reduce(
      (acc, item) => acc + item.notaMedia * item.totalTests,
      0
    );
    return sumaPonderada / total;
  });

  ngOnInit(): void {
    this.cargarActividadSemanal();
  }

  cargarActividadSemanal(): void {
    this.cargandoActividad.set(true);
    this.errorActividad.set(null);

    this.estadisticasSemanal
      .getTestsPorSemana(this.semanasSeleccionadas())
      .subscribe({
        next: (datos) => {
          this.actividadSemanal.set(datos);
          this.cargandoActividad.set(false);
        },
        error: (err) => {
          console.error('Error al cargar actividad semanal:', err);
          this.errorActividad.set('No se pudo cargar la actividad semanal.');
          this.cargandoActividad.set(false);
        },
      });
  }

  cambiarRangoSemanas(semanas: number): void {
    if (this.semanasSeleccionadas() === semanas) return;
    this.semanasSeleccionadas.set(semanas);
    this.cargarActividadSemanal();
  }

  calcularAlturaBarra(totalTests: number): number {
    return Math.max((totalTests / this.maxTestsSemana()) * 100, 6);
  }
}
Solo asegúrate de dos cosas:

Que el método dentro de EstadisticasSemanal se llame getTestsPorSemana(...) (si lo nombraste distinto, cambia esa línea).

De mantener en imports: [...] cualquier otro componente hijo que ya estuviera usando tu panel-estadisticas-page.html.

dame el html arreglado

Aquí tienes el panel-estadisticas-page.html completo y arreglado, con la tarjeta de Actividad semanal ya integrada en su sitio (arriba a la izquierda) y manteniendo el resto del grid 2×2 exactamente igual que lo tenías:

HTML
<div class="container-fluid py-4 px-4 px-lg-5">
  <h1 class="h3 fw-bold text-dark mb-1">Panel de estadísticas</h1>
  <p class="text-secondary small mb-4">Tu progreso en los tests realizados.</p>

  <div class="row g-3">
    <!-- 1. Actividad semanal (arriba a la izquierda) -->
    <div class="col-12 col-lg-6">
      <div class="card border rounded-4 shadow-none h-100">
        <div class="card-body p-4">
          <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
            <div>
              <h2 class="h6 fw-semibold text-dark mb-0">Actividad semanal</h2>
              <small class="text-secondary">
                Últimas {{ semanasSeleccionadas() }} semanas
              </small>
            </div>

            <div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">
              @for (rango of [4, 8, 12]; track rango) {
                <button
                  type="button"
                  class="btn"
                  [class.btn-primary]="semanasSeleccionadas() === rango"
                  [class.btn-outline-primary]="semanasSeleccionadas() !== rango"
                  (click)="cambiarRangoSemanas(rango)"
                >
                  {{ rango }} sem.
                </button>
              }
            </div>
          </div>

          @if (cargandoActividad()) {
            <div class="text-center py-4 text-secondary small">
              <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
              Cargando actividad semanal...
            </div>
          } @else if (errorActividad()) {
            <div class="alert alert-danger mb-0 small" role="alert">
              {{ errorActividad() }}
            </div>
          } @else if (actividadSemanal().length === 0) {
            <div class="text-center py-4 text-secondary small">
              Aún no hay tests completados en este periodo.
            </div>
          } @else {
            <!-- Resumen rápido del periodo -->
            <div class="d-flex gap-4 mb-3 small">
              <div>
                <span class="text-secondary d-block">Total tests</span>
                <strong class="fs-5 text-dark">{{ totalTestsPeriodo() }}</strong>
              </div>
              <div>
                <span class="text-secondary d-block">Nota media</span>
                <strong class="fs-5 text-dark">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>
              </div>
            </div>

            <!-- Gráfica de barras -->
            <div class="d-flex align-items-end justify-content-around gap-2" style="height: 150px;">
              @for (item of actividadSemanal(); track item.anio + '-' + item.semana) {
                <div
                  class="d-flex flex-column align-items-center h-100 flex-grow-1"
                  style="max-width: 60px;"
                >
                  <small class="text-secondary mb-1">{{ item.totalTests }}</small>
                  <div class="w-100 flex-grow-1 d-flex align-items-end">
                    <div
                      class="w-100 rounded-top bg-primary"
                      [style.height.%]="calcularAlturaBarra(item.totalTests)"
                      [title]="
                        'Semana ' +
                        item.semana +
                        '/' +
                        item.anio +
                        ' — ' +
                        item.totalTests +
                        ' tests · Nota media: ' +
                        (item.notaMedia | number: '1.1-2')
                      "
                    ></div>
                  </div>
                  <small class="text-secondary mt-2">S{{ item.semana }}</small>
                </div>
              }
            </div>
          }
        </div>
      </div>
    </div>

    <!-- 2. Preguntas más falladas (arriba a la derecha) -->
    <div class="col-12 col-lg-6">
      <div class="card border rounded-4 shadow-none h-100">
        <div class="card-body p-4">
          <h2 class="h6 fw-semibold text-dark">Preguntas más falladas</h2>
          <p class="text-secondary small mb-0">Próximamente.</p>
        </div>
      </div>
    </div>

    <!-- 3. Mi nota media por etiqueta (abajo a la izquierda) -->
    <div class="col-12 col-lg-6">
      <div class="card border rounded-4 shadow-none h-100">
        <div class="card-body p-4">
          <app-nota-media-etiquetas-chart />
        </div>
      </div>
    </div>

    <!-- 4. Evolución de tus notas (abajo a la derecha) -->
    <div class="col-12 col-lg-6">
      <div class="card border rounded-4 shadow-none h-100">
        <div class="card-body p-4">
          <h2 class="h6 fw-semibold text-dark">Evolución de tus notas</h2>
          <app-evolucion-notas />
        </div>
      </div>
    </div>
  </div>
</div>
(Nota: si en tu panel-estadisticas-page.ts no tienes importado app-nota-media-etiquetas-chart porque tiene otro nombre de selector/archivo, asegúrate de mantener el import que ya tenía tu proyecto para esa tercera tarjeta).

ya queda este <div class="container py-4">

<!-- Cabecera del perfil -->

<div class="d-flex align-items-center gap-3 mb-4">

<div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"

style="width: 52px; height: 52px;">

{{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}

</div>

<div>

<h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>

<p class="text-secondary small mb-0">{{ usuario()?.email }}</p>

</div>

</div>



<!-- Navegación por pestañas -->

<ul class="nav nav-tabs mb-4">

<li class="nav-item">

<button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"

(click)="pestanaActiva.set('ESTADISTICAS')">

Estadísticas

</button>

</li>

<li class="nav-item">

<button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"

(click)="pestanaActiva.set('DATOS')">

Mis datos

</button>

</li>

</ul>



@if (pestanaActiva() === 'ESTADISTICAS') {

<!-- Actividad semanal (GET /estadisticas/tests-por-semana) -->

<section class="card border-0 shadow-sm rounded-3 mb-4">

<div class="card-body p-4">

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">

<div>

<h2 class="h5 fw-semibold text-dark mb-0">Actividad semanal</h2>

<small class="text-secondary">

Tests completados y nota media en las últimas {{ semanasSeleccionadas() }} semanas

</small>

</div>



<div class="btn-group btn-group-sm" role="group" aria-label="Rango de semanas">

@for (rango of [4, 8, 12]; track rango) {

<button type="button" class="btn" [class.btn-primary]="semanasSeleccionadas() === rango"

[class.btn-outline-primary]="semanasSeleccionadas() !== rango"

(click)="cambiarRangoSemanas(rango)">

{{ rango }} sem.

</button>

}

</div>

</div>



@if (cargandoActividad()) {

<div class="text-center py-4 text-secondary small">

<div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>

Cargando actividad semanal...

</div>

} @else if (errorActividad()) {

<div class="alert alert-danger mb-0 small" role="alert">

{{ errorActividad() }}

</div>

} @else if (actividadSemanal().length === 0) {

<div class="text-center py-4 text-secondary small">

Aún no hay tests completados en este periodo.

</div>

} @else {

<!-- Resumen rápido del periodo -->

<div class="d-flex gap-4 mb-4 small">

<div>

<span class="text-secondary d-block">Total tests</span>

<strong class="fs-5 text-dark">{{ totalTestsPeriodo() }}</strong>

</div>

<div>

<span class="text-secondary d-block">Nota media</span>

<strong class="fs-5 text-dark">{{ notaMediaPeriodo() | number: '1.1-2' }}</strong>

</div>

</div>



<!-- Gráfica de barras -->

<div class="d-flex align-items-end justify-content-around gap-2" style="height: 180px;">

@for (item of actividadSemanal(); track item.anio + '-' + item.semana) {

<div class="d-flex flex-column align-items-center h-100 flex-grow-1" style="max-width: 72px;">

<small class="text-secondary mb-1">{{ item.totalTests }}</small>

<div class="w-100 flex-grow-1 d-flex align-items-end">

<div class="w-100 rounded-top bg-primary"

[style.height.%]="calcularAlturaBarra(item.totalTests)" [title]="

'Semana ' +

item.semana +

'/' +

item.anio +

' — ' +

item.totalTests +

' tests · Nota media: ' +

(item.notaMedia | number: '1.1-2')

"></div>

</div>

<small class="text-secondary mt-2">S{{ item.semana }}</small>

</div>

}

</div>

}

</div>

</section>



<app-panel-estadisticas-page />

} @else {

<!-- Pestaña Mis datos -->

<div class="card border-0 shadow-sm rounded-3">

<div class="card-body p-4">

@if (exitoPerfil()) {

<div class="alert alert-success py-2 small mb-3" role="alert">

{{ exitoPerfil() }}

</div>

}



<div class="row g-3 align-items-center">

<div class="col-md-4">

<label class="text-secondary small d-block">Nombre</label>

<div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>

</div>

<div class="col-md-4">

<label class="text-secondary small d-block">Correo electrónico</label>

<div class="fw-semibold text-dark">{{ usuario()?.email }}</div>

</div>

<div class="col-md-4">

<label class="text-secondary small d-block">Contraseña</label>

<div class="fw-semibold text-dark">{{ passwordEnmascarada() }}</div>

</div>

</div>



<div class="d-flex flex-wrap gap-2 mt-4">

<button type="button" class="btn btn-primary btn-sm rounded-3 px-3" (click)="abrirModalEditar()">

Editar datos

</button>

<button type="button" class="btn btn-outline-secondary btn-sm rounded-3 px-3"

(click)="abrirModalPassword()">

Cambiar contraseña

</button>

</div>

</div>

</div>

}

</div>



<!-- Modal para editar perfil -->

@if (mostrarModalEditar()) {

<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">

<div class="modal-dialog modal-dialog-centered">

<div class="modal-content rounded-4 border-0 shadow">

<div class="modal-header border-bottom-0 pb-0">

<h2 class="modal-title h5 fw-bold">Editar mis datos</h2>

<button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModalEditar()"></button>

</div>



<form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">

<div class="modal-body">

@if (errorPerfil()) {

<div class="alert alert-danger py-2 small" role="alert">

{{ errorPerfil() }}

</div>

}



<div class="mb-3">

<label for="perfilNombre" class="form-label small fw-medium">Nombre</label>

<input id="perfilNombre" type="text" class="form-control rounded-3" formControlName="nombre" />

</div>



<div class="mb-2">

<label for="perfilEmail" class="form-label small fw-medium">Correo electrónico</label>

<input id="perfilEmail" type="email" class="form-control rounded-3" formControlName="email" />

</div>

</div>



<div class="modal-footer border-top-0 pt-0">

<button type="button" class="btn btn-light rounded-3" (click)="cerrarModalEditar()">

Cancelar

</button>

<button type="submit" class="btn btn-primary rounded-3" [disabled]="guardandoPerfil()">

@if (guardandoPerfil()) {

<span class="spinner-border spinner-border-sm me-1" role="status"></span>

}

Guardar cambios

</button>

</div>

</form>

</div>

</div>

</div>

}



<!-- Modal para cambiar contraseña -->

@if (mostrarModalPassword()) {

<app-cambiar-password (cerrar)="cerrarModalPassword()" />

}

¡Perfecto! Como ya tienes la gráfica de Actividad semanal dentro de <app-panel-estadisticas-page />, lo único que te falta en usuario-perfil-page.html es quitar ese bloque <section> duplicado de arriba y dejar solo <app-panel-estadisticas-page /> dentro de la pestaña de Estadísticas.

Aquí tienes tu usuario-perfil-page.html limpio y definitivo:

HTML
<div class="container py-4">
    <!-- Cabecera del perfil -->
    <div class="d-flex align-items-center gap-3 mb-4">
        <div class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center"
            style="width: 52px; height: 52px;">
            {{ (usuario()?.nombre ?? 'U').slice(0, 2).toUpperCase() }}
        </div>
        <div>
            <h1 class="h4 fw-bold text-dark mb-0">{{ usuario()?.nombre ?? 'Mi perfil' }}</h1>
            <p class="text-secondary small mb-0">{{ usuario()?.email }}</p>
        </div>
    </div>

    <!-- Navegación por pestañas -->
    <ul class="nav nav-tabs mb-4">
        <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"
                (click)="pestanaActiva.set('ESTADISTICAS')">
                Estadísticas
            </button>
        </li>
        <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"
                (click)="pestanaActiva.set('DATOS')">
                Mis datos
            </button>
        </li>
    </ul>

    @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
    } @else {
    <!-- Pestaña Mis datos -->
    <div class="card border-0 shadow-sm rounded-3">
        <div class="card-body p-4">
            @if (exitoPerfil()) {
            <div class="alert alert-success py-2 small mb-3" role="alert">
                {{ exitoPerfil() }}
            </div>
            }

            <div class="row g-3 align-items-center">
                <div class="col-md-4">
                    <label class="text-secondary small d-block">Nombre</label>
                    <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
                </div>
                <div class="col-md-4">
                    <label class="text-secondary small d-block">Correo electrónico</label>
                    <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
                </div>
                <div class="col-md-4">
                    <label class="text-secondary small d-block">Contraseña</label>
                    <div class="fw-semibold text-dark">{{ passwordEnmascarada() }}</div>
                </div>
            </div>

            <div class="d-flex flex-wrap gap-2 mt-4">
                <button type="button" class="btn btn-primary btn-sm rounded-3 px-3" (click)="abrirModalEditar()">
                    Editar datos
                </button>
                <button type="button" class="btn btn-outline-secondary btn-sm rounded-3 px-3"
                    (click)="abrirModalPassword()">
                    Cambiar contraseña
                </button>
            </div>
        </div>
    </div>
    }
</div>

<!-- Modal para editar perfil -->
@if (mostrarModalEditar()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">Editar mis datos</h2>
                <button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModalEditar()"></button>
            </div>

            <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
                <div class="modal-body">
                    @if (errorPerfil()) {
                    <div class="alert alert-danger py-2 small" role="alert">
                        {{ errorPerfil() }}
                    </div>
                    }

                    <div class="mb-3">
                        <label for="perfilNombre" class="form-label small fw-medium">Nombre</label>
                        <input id="perfilNombre" type="text" class="form-control rounded-3" formControlName="nombre" />
                    </div>

                    <div class="mb-2">
                        <label for="perfilEmail" class="form-label small fw-medium">Correo electrónico</label>
                        <input id="perfilEmail" type="email" class="form-control rounded-3" formControlName="email" />
                    </div>
                </div>

                <div class="modal-footer border-top-0 pt-0">
                    <button type="button" class="btn btn-light rounded-3" (click)="cerrarModalEditar()">
                        Cancelar
                    </button>
                    <button type="submit" class="btn btn-primary rounded-3" [disabled]="guardandoPerfil()">
                        @if (guardandoPerfil()) {
                        <span class="spinner-border spinner-border-sm me-1" role="status"></span>
                        }
                        Guardar cambios
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
}

<!-- Modal para cambiar contraseña -->
@if (mostrarModalPassword()) {
<app-cambiar-password (cerrar)="cerrarModalPassword()" />
}
que es esto que aparece bajo mi grafica S52

S52 significa Semana 52 del año (la última semana de diciembre).

Viene directamente de esta línea en la gráfica de barras de tu panel-estadisticas-page.html:

HTML
<small class="text-secondary mt-2">S{{ item.semana }}</small>
La S es un prefijo fijo para indicar "Semana".

item.semana es el número de semana del año (del 1 al 52/53) que devuelve tu consulta SQL en H2 con EXTRACT(WEEK FROM r.fecha_envio).

Como hoy es 21 de diciembre de 2026, esa semana corresponde a la semana 52, por lo que en el eje inferior de la barra aparece S52.

Si prefieres que sea más descriptivo para el usuario (por ejemplo, Sem 52 o S52/2026), puedes cambiar esa línea en panel-estadisticas-page.html a:

HTML
<small class="text-secondary mt-2">Sem {{ item.semana }}</small>
prefiero el dia del mes

No hace falta que toques nada del backend (TestsPorSemanaDto ni la query SQL): a partir de item.anio e item.semana puedes calcular directamente en Angular la fecha del lunes de esa semana (por ejemplo, 21 dic) y mostrarla debajo de cada barra.

1. En panel-estadisticas-page.ts
Añade este método dentro de la clase PanelEstadisticasPage:

TypeScript
formatearFechaSemana(anio: number, semana: number): string {
  // Calcula el lunes de la semana ISO indicada
  const jan4 = new Date(Date.UTC(anio, 0, 4));
  const dayOfWeek = jan4.getUTCDay() || 7; // 1 = lunes ... 7 = domingo
  const firstMonday = new Date(jan4);
  firstMonday.setUTCDate(jan4.getUTCDate() - dayOfWeek + 1);

  const monday = new Date(firstMonday);
  monday.setUTCDate(firstMonday.getUTCDate() + (semana - 1) * 7);

  return monday.toLocaleDateString('es-ES', {
    day: 'numeric',
    month: 'short',
    timeZone: 'UTC',
  });
}
2. En panel-estadisticas-page.html
Cambia la línea del <small> debajo de la barra:

HTML
<small class="text-secondary mt-2">{{ formatearFechaSemana(item.anio, item.semana) }}</small>
Con esto, en lugar de S52, debajo de la barra te aparecerá 21 dic (o la fecha del lunes de cada semana, mucho más fácil de leer de un vistazo).

añade una realizacion el dia anterior al que se ejecuta private void cargarRealizaciones() {

if (!environment.acceptsProfiles(Profiles.of("dev"))) {

return;

}

if (realizacionRepository.count() > 0) {

return;

}



Usuario admin = usuarioRepository.findByEmailIgnoreCase("admin@admin.com").orElse(null);

Usuario carlos = usuarioRepository.findByEmailIgnoreCase("carlos.perez@email.com").orElse(null);

List<Test> tests = testRepository.findAll();

List<Pregunta> preguntas = preguntaRepository.findAll();

List<Respuesta> respuestas = respuestaRepository.findAll();



if (admin == null || carlos == null || tests.size() < 3 || preguntas.size() < 3) {

log.warn("DataSeed: faltan datos para cargar realizaciones. No se cargan.");

return;

}



Test constitucion = testPorNombre(tests, "Test Constitución - básico");

Test administrativo = testPorNombre(tests, "Test Derecho Administrativo");

Test informatica = testPorNombre(tests, "Test Informática Básica");



Pregunta p1 = preguntas.get(0);

Pregunta p2 = preguntas.get(1);



Respuesta idCorrecta = opcionPorTexto(respuestas, "@Id");

Respuesta orphanCorrecta = opcionPorTexto(respuestas, "Elimina los hijos que se quitan de la colección del padre");

Respuesta orphanIncorrecta = opcionPorTexto(respuestas, "Carga los hijos de forma perezosa");



Realizacion r1 = nuevaRealizacion(admin, constitucion, Estado.ENVIADA, "1.00", "4.00");

responder(r1, p1, idCorrecta, true, "1.00");

responder(r1, p2, orphanIncorrecta, false, "0.00");



Realizacion r2 = nuevaRealizacion(admin, administrativo, Estado.ENVIADA, "1.50", "1.50");

responder(r2, p2, orphanCorrecta, true, "1.50");



Realizacion r3 = nuevaRealizacion(admin, informatica, Estado.EN_CURSO, null, "1.00");

responder(r3, p1, idCorrecta, null, null);



Realizacion r4 = nuevaRealizacion(carlos, constitucion, Estado.ENVIADA, "2.00", "4.00");

responder(r4, p1, idCorrecta, true, "1.00");

responder(r4, p2, orphanCorrecta, true, "1.00");



realizacionRepository.saveAll(List.of(r1, r2, r3, r4));

}

Para añadir una realización con fecha del día anterior al que se ejecuta (Instant.now().minus(1, ChronoUnit.DAYS)), solo tienes que crear r5 usando el helper nuevaRealizacion(...), asignarle fechaEnvio al día anterior y guardarla en realizacionRepository.saveAll(...):

Java
        Realizacion r5 = nuevaRealizacion(admin, constitucion, Estado.ENVIADA, "3.00", "4.00");
        r5.setFechaEnvio(Instant.now().minus(1, ChronoUnit.DAYS));
        responder(r5, p1, idCorrecta, true, "1.00");
        responder(r5, p2, orphanCorrecta, true, "2.00");

        realizacionRepository.saveAll(List.of(r1, r2, r3, r4, r5));
(Asegúrate de tener los imports java.time.Instant; y java.time.temporal.ChronoUnit;).

Detalle importante con fechaInicio y fechaEnvio
En tu entidad Realizacion, fechaInicio tiene @CreationTimestamp, por lo que Hibernate la rellena automáticamente al insertar. En cambio, fechaEnvio no tiene esa anotación, así que r5.setFechaEnvio(...) se guardará exactamente con la fecha de ayer.

Como tu consulta nativa de estadísticas semanales filtra por r.fecha_envio, con eso r5 ya aparecerá en la semana anterior (o en la misma semana si ayer no era domingo).

de repente ha dejado de funcionar "C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe" -XX:TieredStopAtLevel=1 -Dspring.output.ansi.enabled=always "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA\lib\idea_rt.jar=61488" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-h2console\4.2.0\spring-boot-h2console-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot\4.2.0\spring-boot-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-core\7.1.0\spring-core-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\commons-logging\commons-logging\1.4.0\commons-logging-1.4.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jspecify\jspecify\1.0.1\jspecify-1.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-context\7.1.0\spring-context-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-expression\7.1.0\spring-expression-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-observation\1.18.0\micrometer-observation-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-commons\1.18.0\micrometer-commons-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\4.2.0\spring-boot-starter-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter\4.2.0\spring-boot-starter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-logging\4.2.0\spring-boot-starter-logging-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-classic\1.6.6\logback-classic-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-core\1.6.6\logback-core-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.26.1\log4j-to-slf4j-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-api\2.26.1\log4j-api-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\jul-to-slf4j\2.0.20\jul-to-slf4j-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\4.2.0\spring-boot-autoconfigure-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\annotation\jakarta.annotation-api\3.0.0\jakarta.annotation-api-3.0.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\yaml\snakeyaml\2.7\snakeyaml-2.7.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\4.2.0\spring-boot-starter-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\zaxxer\HikariCP\7.1.0\HikariCP-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\slf4j-api\2.0.20\slf4j-api-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-jpa\4.2.0\spring-boot-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-commons\4.2.0\spring-boot-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-persistence\4.2.0\spring-boot-persistence-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-commons\4.2.0\spring-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-hibernate\4.2.0\spring-boot-hibernate-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jpa\4.2.0\spring-boot-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.2.0\jakarta.persistence-api-3.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\orm\hibernate-core\7.4.15.Final\hibernate-core-7.4.15.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\models\hibernate-models\1.1.2\hibernate-models-1.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.9\jaxb-runtime-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.9\jaxb-core-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\txw2\4.0.9\txw2-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-orm\7.1.0\spring-orm-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-jpa\4.2.0\spring-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-tx\7.1.0\spring-tx-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aspects\7.1.0\spring-aspects-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\aspectj\aspectjweaver\1.9.27\aspectjweaver-1.9.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jdbc\4.2.0\spring-boot-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-sql\4.2.0\spring-boot-sql-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-transaction\4.2.0\spring-boot-transaction-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-jdbc\7.1.0\spring-jdbc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-security\4.2.0\spring-boot-starter-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-security\4.2.0\spring-boot-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-config\7.2.0\spring-security-config-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-core\7.2.0\spring-security-core-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-crypto\7.2.0\spring-security-crypto-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-web\7.2.0\spring-security-web-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aop\7.1.0\spring-aop-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-beans\7.1.0\spring-beans-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-validation\4.2.0\spring-boot-starter-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-validation\4.2.0\spring-boot-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\11.0.27\tomcat-embed-el-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\validator\hibernate-validator\9.1.6.Final\hibernate-validator-9.1.6.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\validation\jakarta.validation-api\3.1.1\jakarta.validation-api-3.1.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jboss\logging\jboss-logging\3.6.3.Final\jboss-logging-3.6.3.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\classmate\1.8.0\classmate-1.8.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-webmvc\4.2.0\spring-boot-starter-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jackson\4.2.0\spring-boot-starter-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jackson\4.2.0\spring-boot-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-databind\3.1.8\jackson-databind-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-core\3.1.8\jackson-core-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\4.2.0\spring-boot-starter-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat-runtime\4.2.0\spring-boot-starter-tomcat-runtime-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\11.0.27\tomcat-embed-core-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\11.0.27\tomcat-embed-websocket-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-tomcat\4.2.0\spring-boot-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-http-converter\4.2.0\spring-boot-http-converter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-web\7.1.0\spring-web-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-webmvc\4.2.0\spring-boot-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-servlet\4.2.0\spring-boot-servlet-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-webmvc\7.1.0\spring-webmvc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\postgresql\postgresql\42.7.14\postgresql-42.7.14.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\checkerframework\checker-qual\3.55.1\checker-qual-3.55.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\projectlombok\lombok\1.18.48\lombok-1.18.48.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.5\jakarta.xml.bind-api-4.0.5.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\net\bytebuddy\byte-buddy\1.18.17\byte-buddy-1.18.17.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-web-server\4.2.0\spring-boot-web-server-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-api\0.13.0\jjwt-api-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-impl\0.13.0\jjwt-impl-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-jackson\0.13.0\jjwt-jackson-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.21.8\jackson-databind-2.21.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.21\jackson-annotations-2.21.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.21.8\jackson-core-2.21.8.jar com.salesianos.dam.oposiciones.OposicionesApplication



. ____ _ __ _ _

/\\ / ___'_ __ _ _(_)_ __ __ _ \ \ \ \

( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \

\\/ ___)| |_)| | | | | || (_| | ) ) ) )

' |____| .__|_| |_|_| |_\__, | / / / /

=========|_|==============|___/=/_/_/_/



:: Spring Boot :: (v4.2.0)



2026-12-21T12:42:54.136+01:00 INFO 904 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Starting OposicionesApplication using Java 25.0.4.1 with PID 904 (C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes started by aguilar.cifra25_tria in C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones)

2026-12-21T12:42:54.140+01:00 INFO 904 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : The following 1 profile is active: "dev"

2026-12-21T12:42:55.044+01:00 INFO 904 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.

2026-12-21T12:42:55.139+01:00 INFO 904 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 85 ms. Found 9 JPA repository interfaces.

2026-12-21T12:42:55.644+01:00 INFO 904 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat initialized with port 8080 (http)

2026-12-21T12:42:55.660+01:00 INFO 904 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Starting service [Tomcat]

2026-12-21T12:42:55.660+01:00 INFO 904 --- [oposiciones] [ main] o.apache.catalina.core.StandardEngine : Starting Servlet engine: [Apache Tomcat/11.0.27]

2026-12-21T12:42:55.714+01:00 INFO 904 --- [oposiciones] [ main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1513 ms

2026-12-21T12:42:55.910+01:00 INFO 904 --- [oposiciones] [ main] c.s.d.o.s.jwt.JwtAccessTokenService : Duración: 14400

2026-12-21T12:42:56.036+01:00 INFO 904 --- [oposiciones] [ main] org.hibernate.orm.jpa : HHH008540: Processing PersistenceUnitInfo [name: default]

2026-12-21T12:42:56.089+01:00 INFO 904 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000001: Hibernate ORM core version 7.4.15.Final

2026-12-21T12:42:56.551+01:00 INFO 904 --- [oposiciones] [ main] o.s.o.j.p.SpringPersistenceUnitInfo : No LoadTimeWeaver setup: ignoring JPA class transformer

2026-12-21T12:42:56.582+01:00 INFO 904 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Starting...

2026-12-21T12:42:56.772+01:00 INFO 904 --- [oposiciones] [ main] com.zaxxer.hikari.pool.HikariPool : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:oposiciones user=SA

2026-12-21T12:42:56.773+01:00 INFO 904 --- [oposiciones] [ main] com.zaxxer.hikari.HikariDataSource : HikariPool-1 - Start completed.

2026-12-21T12:42:56.828+01:00 INFO 904 --- [oposiciones] [ main] org.hibernate.orm.connections.pooling : HHH10001005: Database info:

Database JDBC URL [jdbc:h2:mem:oposiciones]

Database driver: H2 JDBC Driver

Database dialect: H2Dialect

Database version: 2.5.252

Default catalog/schema: OPOSICIONES/PUBLIC

Autocommit mode: undefined/unknown

Isolation level: READ_COMMITTED [default READ_COMMITTED]

JDBC fetch size: 100

Pool: DataSourceConnectionProvider

Minimum pool size: undefined/unknown

Maximum pool size: undefined/unknown

2026-12-21T12:42:58.205+01:00 INFO 904 --- [oposiciones] [ main] org.hibernate.orm.core : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)

2026-12-21T12:42:58.274+01:00 INFO 904 --- [oposiciones] [ main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'

2026-12-21T12:42:58.325+01:00 INFO 904 --- [oposiciones] [ main] o.s.d.j.r.query.QueryEnhancerFactories : Hibernate is in classpath; If applicable, HQL parser will be used.

2026-12-21T12:42:58.502+01:00 WARN 904 --- [oposiciones] [ main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning

2026-12-21T12:42:59.747+01:00 INFO 904 --- [oposiciones] [ main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService

2026-12-21T12:43:00.189+01:00 INFO 904 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat started on port 8080 (http) with context path '/'

2026-12-21T12:43:00.194+01:00 INFO 904 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Started OposicionesApplication in 6.477 seconds (process running for 6.962)

>>> PERFIL ACTIVO: dev

2026-12-21T12:43:06.846+01:00 INFO 904 --- [oposiciones] [nio-8080-exec-1] o.a.c.c.C.[Tomcat].[localhost].[/] : Initializing Spring DispatcherServlet 'dispatcherServlet'

2026-12-21T12:43:06.846+01:00 INFO 904 --- [oposiciones] [nio-8080-exec-1] o.s.web.servlet.DispatcherServlet : Initializing Servlet 'dispatcherServlet'

2026-12-21T12:43:06.846+01:00 INFO 904 --- [oposiciones] [nio-8080-exec-1] o.s.web.servlet.DispatcherServlet : Completed initialization in 0 ms

2026-12-21T12:43:07.050+01:00 WARN 904 --- [oposiciones] [nio-8080-exec-9] org.hibernate.orm.jdbc.error : HHH000247: ErrorCode: 90016, SQLState: 90016

2026-12-21T12:43:07.050+01:00 WARN 904 --- [oposiciones] [nio-8080-exec-9] org.hibernate.orm.jdbc.error : La columna "R.FECHA_ENVIO" debe estar incluida en la lista de GROUP BY

Column "R.FECHA_ENVIO" must be in the GROUP BY list; SQL statement:

SELECT

CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,

CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,

COUNT(r.id) AS totalTests,

CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_envio >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)

ORDER BY anio ASC, semana ASC [90016-252]

2026-12-21T12:43:07.067+01:00 ERROR 904 --- [oposiciones] [nio-8080-exec-9] o.a.c.c.C.[.[.[/].[dispatcherServlet] : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception [Request processing failed: org.springframework.dao.InvalidDataAccessResourceUsageException: JDBC exception executing SQL [La columna "R.FECHA_ENVIO" debe estar incluida en la lista de GROUP BY

Column "R.FECHA_ENVIO" must be in the GROUP BY list; SQL statement:

SELECT

CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,

CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,

COUNT(r.id) AS totalTests,

CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_envio >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)

ORDER BY anio ASC, semana ASC [90016-252]] [SELECT

CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,

CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,

COUNT(r.id) AS totalTests,

CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_envio >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)

ORDER BY anio ASC, semana ASC

]; SQL [SELECT

CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,

CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,

COUNT(r.id) AS totalTests,

CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_envio >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)

ORDER BY anio ASC, semana ASC

]] with root cause



org.h2.jdbc.JdbcSQLSyntaxErrorException: La columna "R.FECHA_ENVIO" debe estar incluida en la lista de GROUP BY

Column "R.FECHA_ENVIO" must be in the GROUP BY list; SQL statement:

SELECT

CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,

CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,

COUNT(r.id) AS totalTests,

CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia

FROM realizacion r

WHERE r.usuario_id = ?

AND r.estado = ?

AND r.fecha_envio >= ?

AND r.puntuacion_maxima > 0

AND r.puntuacion_obtenida IS NOT NULL

GROUP BY EXTRACT(YEAR FROM r.fecha_envio), EXTRACT(WEEK FROM r.fecha_envio)

ORDER BY anio ASC, semana ASC [90016-252]

at org.h2.message.DbException.getJdbcSQLException(DbException.java:644) ~[h2-2.5.252.jar:2.5.252]

at org.h2.message.DbException.getJdbcSQLException(DbException.java:489) ~[h2-2.5.252.jar:2.5.252]

at org.h2.message.DbException.get(DbException.java:223) ~[h2-2.5.252.jar:2.5.252]

at org.h2.message.DbException.get(DbException.java:199) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.ExpressionColumn.updateAggregate(ExpressionColumn.java:266) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.Operation1_2.updateAggregate(Operation1_2.java:61) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.Operation1_2.updateAggregate(Operation1_2.java:61) ~[h2-2.5.252.jar:2.5.252]

at org.h2.expression.Alias.updateAggregate(Alias.java:74) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Select.updateAgg(Select.java:528) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Select.gatherGroup(Select.java:511) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Select.queryGroup(Select.java:477) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Select.queryWithoutCache(Select.java:868) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Query.queryWithoutCacheLazyCheck(Query.java:215) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Query.query(Query.java:549) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.query.Query.query(Query.java:511) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.CommandContainer.query(CommandContainer.java:222) ~[h2-2.5.252.jar:2.5.252]

at org.h2.command.Command.executeQuery(Command.java:199) ~[h2-2.5.252.jar:2.5.252]

at org.h2.jdbc.JdbcPreparedStatement.executeQuery(JdbcPreparedStatement.java:130) ~[h2-2.5.252.jar:2.5.252]

at com.zaxxer.hikari.pool.ProxyPreparedStatement.executeQuery(ProxyPreparedStatement.java:52) ~[HikariCP-7.1.0.jar:na]

at com.zaxxer.hikari.pool.HikariProxyPreparedStatement.executeQuery(HikariProxyPreparedStatement.java) ~[HikariCP-7.1.0.jar:na]

at org.hibernate.sql.results.jdbc.internal.DeferredResultSetAccess.executeQuery(DeferredResultSetAccess.java:269) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.DeferredResultSetAccess.getResultSet(DeferredResultSetAccess.java:188) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.AbstractResultSetAccess.getResultSetMetaData(AbstractResultSetAccess.java:52) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.results.jdbc.internal.AbstractResultSetAccess.getColumnCount(AbstractResultSetAccess.java:66) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.results.internal.ResultSetMappingImpl.resolve(ResultSetMappingImpl.java:183) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.resolveJdbcValues(JdbcSelectExecutorStandardImpl.java:409) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.resolveJdbcValuesSource(JdbcSelectExecutorStandardImpl.java:349) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.doExecuteQuery(JdbcSelectExecutorStandardImpl.java:143) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.internal.JdbcSelectExecutorStandardImpl.executeQuery(JdbcSelectExecutorStandardImpl.java:100) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.executeQuery(JdbcSelectExecutor.java:63) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:137) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:114) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.sql.exec.spi.JdbcSelectExecutor.list(JdbcSelectExecutor.java:104) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.sql.internal.NativeSelectQueryPlanImpl.performList(NativeSelectQueryPlanImpl.java:138) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.sql.internal.NativeQueryImpl.doList(NativeQueryImpl.java:756) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.spi.AbstractSelectionQuery.list(AbstractSelectionQuery.java:153) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.hibernate.query.Query.getResultList(Query.java:121) ~[hibernate-core-7.4.15.Final.jar:7.4.15.Final]

at org.springframework.data.jpa.repository.query.JpaQueryExecution$CollectionExecution.doExecute(JpaQueryExecution.java:138) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.JpaQueryExecution.execute(JpaQueryExecution.java:97) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.AbstractJpaQuery.doExecute(AbstractJpaQuery.java:166) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.jpa.repository.query.AbstractJpaQuery.execute(AbstractJpaQuery.java:156) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.RepositoryMethodInvoker.doInvoke(RepositoryMethodInvoker.java:169) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.RepositoryMethodInvoker.invoke(RepositoryMethodInvoker.java:158) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.QueryExecutorMethodInterceptor.doInvoke(QueryExecutorMethodInterceptor.java:167) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.data.repository.core.support.QueryExecutorMethodInterceptor.invoke(QueryExecutorMethodInterceptor.java:146) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.data.projection.DefaultMethodInvokingMethodInterceptor.invoke(DefaultMethodInvokingMethodInterceptor.java:69) ~[spring-data-commons-4.2.0.jar:4.2.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor$1.proceedWithInvocation(TransactionInterceptor.java:133) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionAspectSupport.invokeWithinTransaction(TransactionAspectSupport.java:371) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor.invoke(TransactionInterceptor.java:130) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.dao.support.PersistenceExceptionTranslationInterceptor.invoke(PersistenceExceptionTranslationInterceptor.java:135) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.data.jpa.repository.support.CrudMethodMetadataPostProcessor$CrudMethodMetadataPopulatingMethodInterceptor.invoke(CrudMethodMetadataPostProcessor.java:137) ~[spring-data-jpa-4.2.0.jar:4.2.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.JdkDynamicAopProxy.invoke(JdkDynamicAopProxy.java:219) ~[spring-aop-7.1.0.jar:7.1.0]

at jdk.proxy2/jdk.proxy2.$Proxy161.obtenerTestsPorSemana(Unknown Source) ~[na:na]

at com.salesianos.dam.oposiciones.service.TestService.obtenerTestsPorSemana(TestService.java:279) ~[classes/:na]

at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]

at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]

at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:359) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:190) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:158) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor$1.proceedWithInvocation(TransactionInterceptor.java:133) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionAspectSupport.invokeWithinTransaction(TransactionAspectSupport.java:371) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.transaction.interceptor.TransactionInterceptor.invoke(TransactionInterceptor.java:130) ~[spring-tx-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:179) ~[spring-aop-7.1.0.jar:7.1.0]

at org.springframework.aop.framework.CglibAopProxy$DynamicAdvisedInterceptor.intercept(CglibAopProxy.java:738) ~[spring-aop-7.1.0.jar:7.1.0]

at com.salesianos.dam.oposiciones.service.TestService$$SpringCGLIB$$0.obtenerTestsPorSemana(<generated>) ~[classes/:na]

at com.salesianos.dam.oposiciones.controller.EstadisticasTestController.getTestsPorSemana(EstadisticasTestController.java:37) ~[classes/:na]

at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]

at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]

at org.springframework.web.method.support.InvocableHandlerMethod.doInvoke(InvocableHandlerMethod.java:252) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.method.support.InvocableHandlerMethod.invokeForRequest(InvocableHandlerMethod.java:184) ~[spring-web-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.ServletInvocableHandlerMethod.invokeAndHandle(ServletInvocableHandlerMethod.java:117) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.invokeHandlerMethod(RequestMappingHandlerAdapter.java:938) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter.handleInternal(RequestMappingHandlerAdapter.java:857) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.mvc.method.AbstractHandlerMethodAdapter.handle(AbstractHandlerMethodAdapter.java:86) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.DispatcherServlet.doDispatch(DispatcherServlet.java:963) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.DispatcherServlet.doService(DispatcherServlet.java:866) ~[spring-webmvc-7.1.0.jar:7.1.0]

at org.springframework.web.servlet.FrameworkServlet.processRequest(FrameworkServle

El error es muy concreto y lo dice la propia H2:

Plaintext
Column "R.FECHA_ENVIO" must be in the GROUP BY list
¿Por qué pasa?
En el SELECT tienes CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT), mientras que en el GROUP BY tienes solo EXTRACT(YEAR FROM r.fecha_envio) sin el CAST. H2 exige que la expresión del SELECT coincida exactamente con la del GROUP BY.

Solución
Usa exactamente la misma expresión en el GROUP BY (con CAST(... AS INT)) en EstadisticasTestRepository.java:

Java
    @Query(value = """
        SELECT
            CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,
            CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,
            COUNT(r.id) AS totalTests,
            CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia
        FROM realizacion r
        WHERE r.usuario_id = :usuarioId
          AND r.estado = :estado
          AND r.fecha_envio >= :desde
          AND r.puntuacion_maxima > 0
          AND r.puntuacion_obtenida IS NOT NULL
        GROUP BY CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT), CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT)
        ORDER BY anio ASC, semana ASC
        """, nativeQuery = true)
    List<TestsPorSemanaDto> obtenerTestsPorSemana(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") String estado,
            @Param("desde") Instant desde
    );
Reinicia Spring Boot y vuelve a probar la petición; con eso H2 ya no se quejará del GROUP BY.