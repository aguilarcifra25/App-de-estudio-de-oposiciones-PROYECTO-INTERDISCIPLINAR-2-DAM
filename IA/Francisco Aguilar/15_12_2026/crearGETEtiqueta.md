
Conversación con Gemini
Comportate coom un programador experto en SpringBoot y crea el metodo para controlador y service de tipo get, te paso a continuación mis archivos, no respondas.

Entendido. Quedo a la espera de que me pases tus archivos para analizarlos y crear los métodos GET en el controlador y el servicio.

package com.salesianos.dam.oposiciones.controller;



import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;

import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;

import com.salesianos.dam.oposiciones.service.EtiquetaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;



import java.net.URI;



@RestController

@RequestMapping("/etiquetas")

@CrossOrigin(origins = "http://localhost:4200")

@RequiredArgsConstructor

public class EtiquetaController {



private final EtiquetaService etiquetaService;



@PostMapping

// @PreAuthorize("hasRole('ADMIN')") // activar con la HU-07 (+ @EnableMethodSecurity)

public ResponseEntity<EtiquetaResponse> crear(@Valid @RequestBody EtiquetaCreateRequest request) {

EtiquetaResponse creada = etiquetaService.crear(request);



URI location = ServletUriComponentsBuilder.fromCurrentRequest()

.path("/{id}")

.buildAndExpand(creada.id())

.toUri();



return ResponseEntity.created(location).body(creada);

}

}

Por ahora solo me has pasado el código de EtiquetaController.java (con el método POST).

Para que la implementación de los métodos GET encaje al 100% con el resto de tu arquitectura y no dé errores de compilación, pásame también:

EtiquetaService.java (para ver cómo estás mapeando los DTOs o si lanzas excepciones personalizadas como EntityNotFoundException).

EtiquetaRepository.java (para ver si ya tienes consultas derivadas como findByNombreContainingIgnoreCase o similar).

EtiquetaResponse.java (para confirmar los campos del DTO/record).

Si aún te quedan archivos por pegar, envíalos en el siguiente mensaje. Si ya quieres que los genere con lo que tenemos, dime si necesitas GET de todas las etiquetas (con o sin filtro por nombre) y GET /{id}.

package com.salesianos.dam.oposiciones.service;



import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;

import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;

import com.salesianos.dam.oposiciones.controller.EtiquetaMapper;

import com.salesianos.dam.oposiciones.model.Etiqueta;

import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;



@Service

@RequiredArgsConstructor

public class EtiquetaService {



private final EtiquetaRepository etiquetaRepository;

private final EtiquetaMapper mapper;



@Transactional

public EtiquetaResponse crear(EtiquetaCreateRequest request) {

String nombre = request.nombre().trim();



if (etiquetaRepository.existsByNombreIgnoreCase(nombre)) {

throw new ResponseStatusException(HttpStatus.CONFLICT,

"Ya existe una etiqueta con el nombre '" + nombre + "'");

}



Etiqueta guardada = etiquetaRepository.save(mapper.toEntity(request));

return mapper.toResponse(guardada);

}

}

Con la arquitectura que tienes en EtiquetaController y EtiquetaService (y en línea con lo que espera tu servicio de Angular: getAll(nombre?: string) y getById(id: number)), aquí tienes la implementación completa de los endpoints GET junto con el método necesario en EtiquetaRepository.

1. EtiquetaRepository.java
Asegúrate de tener declarada la búsqueda por nombre ignorando mayúsculas/minúsculas (además de existsByNombreIgnoreCase que ya usas en el servicio):

Java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<Etiqueta> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    List<Etiqueta> findAllByOrderByNombreAsc();
}
2. EtiquetaService.java
Se añaden listar (con filtrado opcional por nombre y transacción de solo lectura readOnly = true para optimizar el rendimiento de Hibernate) y buscarPorId lanzando ResponseStatusException(HttpStatus.NOT_FOUND) siguiendo exactamente tu estilo de manejo de errores:

Java
package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.controller.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final EtiquetaMapper mapper;

    @Transactional(readOnly = true)
    public List<EtiquetaResponse> listar(String nombre) {
        List<Etiqueta> etiquetas = (nombre != null && !nombre.isBlank())
                ? etiquetaRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(nombre.trim())
                : etiquetaRepository.findAllByOrderByNombreAsc();

        return etiquetas.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EtiquetaResponse buscarPorId(Long id) {
        return etiquetaRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));
    }

    @Transactional
    public EtiquetaResponse crear(EtiquetaCreateRequest request) {
        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una etiqueta con el nombre '" + nombre + "'");
        }

        Etiqueta guardada = etiquetaRepository.save(mapper.toEntity(request));
        return mapper.toResponse(guardada);
    }
}
3. EtiquetaController.java
Se añaden GET /etiquetas (con @RequestParam(required = false) String nombre) y GET /etiquetas/{id}:

Java
package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.service.EtiquetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/etiquetas")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class EtiquetaController {

    private final EtiquetaService etiquetaService;

    @GetMapping
    public ResponseEntity<List<EtiquetaResponse>> listar(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(etiquetaService.listar(nombre));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EtiquetaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(etiquetaService.buscarPorId(id));
    }

    @PostMapping
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<EtiquetaResponse> crear(@Valid @RequestBody EtiquetaCreateRequest request) {
        EtiquetaResponse creada = etiquetaService.crear(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }
}
Decisiones técnicas aplicadas
Compatibilidad con Angular: El parámetro @RequestParam(required = false) String nombre en GET /etiquetas y el path variable GET /etiquetas/{id} coinciden directamente con las llamadas getAll(nombre?: string) y getById(id: number) de tu EtiquetaService en el frontend.

Ordenación consistente: Ordenar alfabéticamente por nombre (OrderByNombreAsc) garantiza que tanto el listado general como los selectores de etiquetas en el formulario de preguntas mantengan siempre un orden predecible.

Import de @Transactional: Se utiliza org.springframework.transaction.annotation.Transactional en lugar de jakarta.transaction.Transactional para poder aprovechar el atributo readOnly = true en las operaciones de lectura, evitando el dirty checking innecesario de JPA.

Necesito conectarlo con Angular. Te voy a pasar mi componente que se encarga de pintar la lista y tambien el servicio. No me mandes nada

Entendido. Quedo a la espera de que me pases el componente y el servicio de Angular para conectarlos con el backend.

import { Injectable, inject } from '@angular/core';

import { HttpClient, HttpParams } from '@angular/common/http';

import { Observable } from 'rxjs';

import {

Etiqueta,

EtiquetaCreateRequest,

EtiquetaUpdateRequest,

} from '../interfaces/etiqueta';

import { environment } from '../../environments/environment';



@Injectable({

providedIn: 'root',

})

export class EtiquetaService {

private readonly http = inject(HttpClient);

private readonly apiUrl = `${environment.apiUrl}/etiquetas`;



/**

* Obtiene todas las etiquetas o filtra por nombre si se proporciona.

*/

getAll(nombre?: string): Observable<Etiqueta[]> {

let params = new HttpParams();

if (nombre && nombre.trim().length > 0) {

params = params.set('nombre', nombre.trim());

}

return this.http.get<Etiqueta[]>(this.apiUrl, { params });

}



/**

* Obtiene una etiqueta por su identificador único.

*/

getById(id: number): Observable<Etiqueta> {

return this.http.get<Etiqueta>(`${this.apiUrl}/${id}`);

}



/**

* Crea una nueva etiqueta en el sistema.

*/

create(payload: EtiquetaCreateRequest): Observable<Etiqueta> {

return this.http.post<Etiqueta>(this.apiUrl, payload);

}



/**

* Actualiza una etiqueta existente.

*/

update(id: number, payload: EtiquetaUpdateRequest): Observable<Etiqueta> {

return this.http.put<Etiqueta>(`${this.apiUrl}/${id}`, payload);

}



/**

* Elimina una etiqueta por su ID.

*/

delete(id: number): Observable<void> {

return this.http.delete<void>(`${this.apiUrl}/${id}`);

}

}

Entendido. Recibido EtiquetaService. Quedo a la espera de que me pases el componente que pinta la lista (etiqueta-page.ts / .html) para darte la conexión completa con el backend.

<div class="min-vh-100 bg-page-light">

<!-- Barra superior -->

<header class="bg-white border-bottom py-3 px-4 px-lg-5">

<div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">

<nav aria-label="breadcrumb">

<ol class="breadcrumb mb-0 small">

<li class="breadcrumb-item text-secondary">Mi espacio</li>

<li class="breadcrumb-item active text-dark fw-medium" aria-current="page">

Etiquetas

</li>

</ol>

</nav>



<div class="d-flex align-items-center gap-3">

<input type="search"

class="form-control form-control-sm bg-body-tertiary border-0 rounded-3 px-3 py-2 global-search"

placeholder="Buscar en OpoBase" aria-label="Buscar en OpoBase" />

<div class="rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center avatar-sm"

title="Laura Morales">

U

</div>

</div>

</div>

</header>



<!-- Contenido principal -->

<main class="container-fluid py-4 px-4 px-lg-5">

<!-- Encabezado y botón principal -->

<div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">

<div>

<h1 class="h3 fw-bold text-dark mb-1">Etiquetas</h1>

<p class="text-secondary small mb-0">

Organiza y clasifica las preguntas del temario por bloques y materias.

</p>

</div>

<button type="button" class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"

routerLink="/etiquetas/nueva">

Nueva etiqueta

</button>

</div>



<!-- Tarjetas de métricas (KPIs) -->

<div class="row g-3 mb-4">

<div class="col-12 col-md-4">

<div class="card border rounded-4 shadow-none h-100">

<div class="card-body p-4">

<span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>

<div class="h3 fw-bold text-dark mb-1">{{ totalEtiquetas() }}</div>

<div class="small fw-medium text-secondary">Etiquetas activas</div>

<div class="x-small text-muted mt-1">Clasificación por temario</div>

</div>

</div>

</div>



<div class="col-12 col-md-4">

<div class="card border rounded-4 shadow-none h-100">

<div class="card-body p-4">

<span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>

<div class="h3 fw-bold text-dark mb-1">{{ totalPreguntasEtiquetadas() }}</div>

<div class="small fw-medium text-secondary">Preguntas etiquetadas</div>

<div class="x-small text-muted mt-1">Distribuidas en bloques</div>

</div>

</div>

</div>



<div class="col-12 col-md-4">

<div class="card border rounded-4 shadow-none h-100">

<div class="card-body p-4">

<span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>

<div class="h5 fw-bold text-dark mb-1 text-truncate">{{ etiquetaMasUsada() }}</div>

<div class="small fw-medium text-secondary">Etiqueta más usada</div>

<div class="x-small text-muted mt-1">Mayor volumen de test</div>

</div>

</div>

</div>

</div>



<!-- Contenedor de tabla y filtros -->

<div class="card border rounded-4 shadow-none">

<div class="card-body p-4">

<!-- Barra de búsqueda y selectores -->

<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">

<div class="flex-grow-1 search-filter-box">

<input type="text" class="form-control rounded-3 py-2 text-secondary"

placeholder="Nombre o código RGB" [ngModel]="busqueda()"

(ngModelChange)="actualizarBusqueda($event)" />

</div>



<div class="d-flex flex-wrap align-items-center gap-2">

<select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"

aria-label="Filtrar por color" [ngModel]="gamaSeleccionada()"

(ngModelChange)="cambiarFiltroGama($event)">

<option value="TODAS">Todos los colores</option>

<option value="ROJO">Gama: Rojo</option>

<option value="AZUL">Gama: Azul</option>

<option value="VERDE">Gama: Verde</option>

<option value="AMARILLO">Gama: Amarillo</option>

<option value="MORADO">Gama: Morado</option>

</select>



<select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"

aria-label="Ordenar etiquetas" [ngModel]="ordenSeleccionado()"

(ngModelChange)="cambiarOrden($event)">

<option value="RECIENTES">Orden: recientes</option>

<option value="NOMBRE_ASC">Orden: A – Z</option>

<option value="MAS_USADAS">Orden: más usadas</option>

</select>

</div>

</div>



<!-- Tabla de etiquetas con geometría fija -->

<div class="table-responsive">

<table class="table align-middle mb-0 tabla-fija">

<thead class="table-light">

<tr class="text-uppercase text-secondary x-small">

<th scope="col" class="border-0 py-2 ps-3 fw-semibold col-etiqueta">Etiqueta</th>

<th scope="col" class="border-0 py-2 fw-semibold col-rgb">Color RGB</th>

<th scope="col" class="border-0 py-2 fw-semibold col-preguntas">Preguntas</th>

<th scope="col" class="border-0 py-2 fw-semibold col-vista">Vista previa</th>

<th scope="col" class="border-0 py-2 pe-3 text-end fw-semibold col-acciones">Acciones

</th>

</tr>

</thead>

<tbody>

@for (etiqueta of etiquetasPaginadas(); track etiqueta.id) {

<tr>

<td class="py-3 ps-3">

<div class="d-flex align-items-center gap-3">

<span class="rounded-circle flex-shrink-0 color-swatch border"

[style.background-color]="etiqueta.color"></span>

<div class="min-w-0">

<div class="fw-semibold text-dark small text-truncate">

{{ etiqueta.nombre }}

</div>

<div class="x-small text-muted text-truncate">

{{ etiqueta.ultimaActualizacion }}

</div>

</div>

</div>

</td>

<td class="py-3 text-secondary small font-monospace text-truncate">

{{ etiqueta.color }}

</td>

<td class="py-3 fw-semibold text-dark small">

{{ etiqueta.preguntasAsociadas }} preguntas

</td>

<td class="py-3">

<span class="badge rounded-pill fw-medium px-3 py-2 text-white text-truncate mw-100"

[style.background-color]="etiqueta.color">

{{ etiqueta.nombre }}

</span>

</td>

<td class="py-3 pe-3 text-end">

<div class="d-inline-flex gap-1">

<button type="button"

class="btn btn-sm btn-light border rounded-3 px-2 py-1 text-dark"

(click)="abrirModalEditar(etiqueta)">

Editar

</button>

<button type="button" class="btn btn-sm btn-outline-danger rounded-3 px-2 py-1"

(click)="eliminarEtiqueta(etiqueta.id)">

Eliminar

</button>

</div>

</td>

</tr>

} @empty {

<tr>

<td colspan="5" class="text-center py-5 text-secondary small">

No se encontraron etiquetas que coincidan con los filtros aplicados.

</td>

</tr>

}

</tbody>

</table>

</div>



<!-- Pie de tabla y paginación -->

<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top">

<div class="small text-secondary">

Mostrando {{ etiquetasPaginadas().length }} de {{ etiquetasFiltradas().length }} etiquetas

</div>



<nav aria-label="Paginación de etiquetas">

<ul class="pagination pagination-sm mb-0 gap-1">

<li class="page-item" [class.disabled]="paginaActual() === 1">

<button type="button" class="page-link rounded-3 text-dark px-3 py-2"

(click)="irAPagina(paginaActual() - 1)">

Anterior

</button>

</li>



@for (pagina of paginasArray(); track pagina) {

<li class="page-item" [class.active]="paginaActual() === pagina">

<button type="button" class="page-link rounded-3 px-3 py-2" (click)="irAPagina(pagina)">

{{ pagina }}

</button>

</li>

}



<li class="page-item" [class.disabled]="paginaActual() === totalPaginas()">

<button type="button" class="page-link rounded-3 text-dark px-3 py-2"

(click)="irAPagina(paginaActual() + 1)">

Siguiente

</button>

</li>

</ul>

</nav>

</div>

</div>

</div>

</main>

</div>



<!-- Modal Bootstrap para Crear / Editar Etiqueta -->

@if (mostrarModal()) {

<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">

<div class="modal-dialog modal-dialog-centered">

<div class="modal-content rounded-4 border-0 shadow">

<div class="modal-header border-bottom-0 pb-0">

<h2 class="modal-title h5 fw-bold">

{{ etiquetaEditandoId() !== null ? 'Editar etiqueta' : 'Nueva etiqueta' }}

</h2>

<button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModal()"></button>

</div>

<div class="modal-body">

<div class="mb-3">

<label class="form-label small fw-medium">Nombre de la etiqueta</label>

<input type="text" maxlength="40" class="form-control rounded-3"

placeholder="Ej. Derecho Constitucional" [(ngModel)]="formNombre" />

<div class="form-text x-small">Máximo 40 caracteres.</div>

</div>



<div class="mb-2">

<label class="form-label small fw-medium">Color identificador</label>

<div class="d-flex align-items-center gap-3">

<input type="color" class="form-control form-control-color rounded-3" title="Elige un color"

[(ngModel)]="formColorHex" />

<span class="badge bg-body-secondary text-dark font-monospace px-3 py-2">

{{ hexToRgb(formColorHex) }}

</span>

</div>

</div>

</div>

<div class="modal-footer border-top-0 pt-0">

<button type="button" class="btn btn-light rounded-3" (click)="cerrarModal()">

Cancelar

</button>

<button type="button" class="btn btn-primary rounded-3" (click)="guardarEtiqueta()">

{{ etiquetaEditandoId() !== null ? 'Guardar cambios' : 'Crear etiqueta' }}

</button>

</div>

</div>

</div>

</div>

}

Para conectar completamente tu vista de etiquetas con Spring Boot (consumiendo el endpoint GET /etiquetas que acabamos de crear y preparando la sincronización real con EtiquetaService), aquí tienes la actualización de `etiqueta-page.ts

import { Component, computed, signal } from '@angular/core';

import { CommonModule } from '@angular/common';

import { FormsModule } from '@angular/forms';

import { Etiqueta } from '../../../interfaces/etiqueta';

import { RouterLink } from '@angular/router';



export type GamaColor = 'ROJO' | 'AZUL' | 'VERDE' | 'AMARILLO' | 'MORADO';



export interface EtiquetaVista extends Etiqueta {

gama: GamaColor;

gamaEtiqueta: string;

preguntasAsociadas: number;

ultimaActualizacion: string;

}



@Component({

selector: 'app-etiqueta-page',

standalone: true,

imports: [CommonModule, FormsModule, RouterLink],

templateUrl: './etiquetas-page.html',

styleUrl: './etiquetas-page.css',

})

export class EtiquetaPage {

// Filtros reactivos con Signals

readonly busqueda = signal<string>('');

readonly gamaSeleccionada = signal<string>('TODAS');

readonly ordenSeleccionado = signal<string>('RECIENTES');



// Paginación

readonly paginaActual = signal<number>(1);

readonly itemsPorPagina = 4;



// Estado del modal (crear / editar)

readonly mostrarModal = signal<boolean>(false);

readonly etiquetaEditandoId = signal<number | null>(null);

formNombre = '';

formColorHex = '#0d6efd';



// Listado inicial alineado con los datos semilla del backend[cite: 2]

readonly etiquetas = signal<EtiquetaVista[]>([

{

id: 1,

nombre: 'Constitución',

color: 'rgb(220, 53, 69)',

gama: 'ROJO',

gamaEtiqueta: 'Rojo',

preguntasAsociadas: 142,

ultimaActualizacion: 'Hoy, 10:15',

},

{

id: 2,

nombre: 'Derecho Administrativo',

color: 'rgb(13, 110, 253)',

gama: 'AZUL',

gamaEtiqueta: 'Azul',

preguntasAsociadas: 218,

ultimaActualizacion: 'Ayer',

},

{

id: 3,

nombre: 'Informática Básica',

color: 'rgb(25, 135, 84)',

gama: 'VERDE',

gamaEtiqueta: 'Verde',

preguntasAsociadas: 95,

ultimaActualizacion: 'Lun, 16:40',

},

{

id: 4,

nombre: 'Psicotécnicos',

color: 'rgb(255, 193, 7)',

gama: 'AMARILLO',

gamaEtiqueta: 'Amarillo',

preguntasAsociadas: 184,

ultimaActualizacion: 'Hace 2 días',

},

{

id: 5,

nombre: 'Estatuto Básico del Empleado Público',

color: 'rgb(126, 34, 206)',

gama: 'MORADO',

gamaEtiqueta: 'Morado',

preguntasAsociadas: 110,

ultimaActualizacion: 'Hace 4 días',

},

{

id: 6,

nombre: 'Igualdad y Violencia de Género',

color: 'rgb(13, 110, 253)',

gama: 'AZUL',

gamaEtiqueta: 'Azul',

preguntasAsociadas: 64,

ultimaActualizacion: 'Hace 5 días',

},

]);



// Métricas dinámicas para las tarjetas superiores

readonly totalEtiquetas = computed(() => this.etiquetas().length);

readonly totalPreguntasEtiquetadas = computed(() =>

this.etiquetas().reduce((acc, e) => acc + e.preguntasAsociadas, 0)

);

readonly etiquetaMasUsada = computed(() => {

const lista = this.etiquetas();

if (lista.length === 0) return '—';

return [...lista].sort((a, b) => b.preguntasAsociadas - a.preguntasAsociadas)[0].nombre;

});



// Filtrado y ordenación combinados

readonly etiquetasFiltradas = computed(() => {

const termino = this.busqueda().toLowerCase().trim();

const gama = this.gamaSeleccionada();

const orden = this.ordenSeleccionado();



const filtradas = this.etiquetas().filter((e) => {

const coincideTexto =

!termino ||

e.nombre.toLowerCase().includes(termino) ||

(e.color ?? '').toLowerCase().includes(termino);



const coincideGama = gama === 'TODAS' || e.gama === gama;



return coincideTexto && coincideGama;

});



if (orden === 'NOMBRE_ASC') {

return [...filtradas].sort((a, b) => a.nombre.localeCompare(b.nombre));

}

if (orden === 'MAS_USADAS') {

return [...filtradas].sort((a, b) => b.preguntasAsociadas - a.preguntasAsociadas);

}

return filtradas;

});



// Etiquetas visibles en la página actual

readonly etiquetasPaginadas = computed(() => {

const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;

return this.etiquetasFiltradas().slice(inicio, inicio + this.itemsPorPagina);

});



readonly totalPaginas = computed(() =>

Math.max(1, Math.ceil(this.etiquetasFiltradas().length / this.itemsPorPagina))

);



readonly paginasArray = computed(() =>

Array.from({ length: this.totalPaginas() }, (_, i) => i + 1)

);



actualizarBusqueda(valor: string): void {

this.busqueda.set(valor);

this.paginaActual.set(1);

}



cambiarFiltroGama(gama: string): void {

this.gamaSeleccionada.set(gama);

this.paginaActual.set(1);

}



cambiarOrden(orden: string): void {

this.ordenSeleccionado.set(orden);

this.paginaActual.set(1);

}



irAPagina(pagina: number): void {

if (pagina >= 1 && pagina <= this.totalPaginas()) {

this.paginaActual.set(pagina);

}

}



abrirModalNueva(): void {

this.etiquetaEditandoId.set(null);

this.formNombre = '';

this.formColorHex = '#0d6efd';

this.mostrarModal.set(true);

}



abrirModalEditar(etiqueta: EtiquetaVista): void {

this.etiquetaEditandoId.set(etiqueta.id);

this.formNombre = etiqueta.nombre;

this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');

this.mostrarModal.set(true);

}



cerrarModal(): void {

this.mostrarModal.set(false);

this.etiquetaEditandoId.set(null);

this.formNombre = '';

}



guardarEtiqueta(): void {

const nombreLimpio = this.formNombre.trim();

if (!nombreLimpio) return;



const colorRgb = this.hexToRgb(this.formColorHex);

const { gama, gamaEtiqueta } = this.clasificarColor(this.formColorHex);

const idEdicion = this.etiquetaEditandoId();



if (idEdicion !== null) {

this.etiquetas.update((lista) =>

lista.map((item) =>

item.id === idEdicion

? {

...item,

nombre: nombreLimpio,

color: colorRgb,

gama,

gamaEtiqueta,

ultimaActualizacion: 'Editada ahora',

}

: item

)

);

} else {

const nueva: EtiquetaVista = {

id: Date.now(),

nombre: nombreLimpio,

color: colorRgb,

gama,

gamaEtiqueta,

preguntasAsociadas: 0,

ultimaActualizacion: 'Creada ahora',

};

this.etiquetas.update((lista) => [nueva, ...lista]);

this.paginaActual.set(1);

}



this.cerrarModal();

}



eliminarEtiqueta(id: number): void {

this.etiquetas.update((lista) => lista.filter((e) => e.id !== id));

if (this.paginaActual() > this.totalPaginas()) {

this.paginaActual.set(this.totalPaginas());

}

}



/**

* Convierte el color hexadecimal del input nativo al formato rgb(R, G, B)

* validado por el backend en Spring Boot.

*/

hexToRgb(hex: string): string {

const limpio = hex.replace('#', '');

const r = parseInt(limpio.substring(0, 2), 16) || 0;

const g = parseInt(limpio.substring(2, 4), 16) || 0;

const b = parseInt(limpio.substring(4, 6), 16) || 0;

return `rgb(${r}, ${g}, ${b})`;

}



private rgbToHex(rgb: string): string {

const match = rgb.match(/\d+/g);

if (!match || match.length < 3) return '#0d6efd';

const toHex = (n: string) => Number(n).toString(16).padStart(2, '0');

return `#${toHex(match[0])}${toHex(match[1])}${toHex(match[2])}`;

}



private clasificarColor(hex: string): { gama: GamaColor; gamaEtiqueta: string } {

const limpio = hex.replace('#', '');

const r = parseInt(limpio.substring(0, 2), 16) || 0;

const g = parseInt(limpio.substring(2, 4), 16) || 0;

const b = parseInt(limpio.substring(4, 6), 16) || 0;



if (r > 180 && g > 150 && b < 100) return { gama: 'AMARILLO', gamaEtiqueta: 'Amarillo' };

if (r > g && r > b && b > 100) return { gama: 'MORADO', gamaEtiqueta: 'Morado' };

if (r >= g && r >= b) return { gama: 'ROJO', gamaEtiqueta: 'Rojo' };

if (g >= r && g >= b) return { gama: 'VERDE', gamaEtiqueta: 'Verde' };

return { gama: 'AZUL', gamaEtiqueta: 'Azul' };

}

}

Aquí tienes etiquetas-page.ts conectado directamente con tu EtiquetaService y los endpoints de Spring Boot (GET /etiquetas y POST /etiquetas), manteniendo todas las funcionalidades visuales de tu tabla (KPIs, filtro por gama de color, paginación y modal).

1. Lógica conectada al backend (etiquetas-page.ts)
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { EtiquetaService } from '../../../services/etiqueta.service';

export type GamaColor = 'ROJO' | 'AZUL' | 'VERDE' | 'AMARILLO' | 'MORADO';

export interface EtiquetaVista extends Etiqueta {
  gama: GamaColor;
  gamaEtiqueta: string;
  preguntasAsociadas: number;
  ultimaActualizacion: string;
}

@Component({
  selector: 'app-etiqueta-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './etiquetas-page.html',
  styleUrl: './etiquetas-page.css',
})
export class EtiquetaPage implements OnInit {
  private readonly etiquetaService = inject(EtiquetaService);

  // Estado de carga y errores de API
  readonly cargando = signal<boolean>(false);
  readonly errorApi = signal<string | null>(null);

  // Filtros reactivos con Signals
  readonly busqueda = signal<string>('');
  readonly gamaSeleccionada = signal<string>('TODAS');
  readonly ordenSeleccionado = signal<string>('RECIENTES');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Estado del modal (crear / editar)
  readonly mostrarModal = signal<boolean>(false);
  readonly etiquetaEditandoId = signal<number | null>(null);
  formNombre = '';
  formColorHex = '#0d6efd';

  // Listado cargado desde Spring Boot
  readonly etiquetas = signal<EtiquetaVista[]>([]);

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

  /**
   * Obtiene las etiquetas reales desde GET /etiquetas
   */
  cargarEtiquetas(nombre?: string): void {
    this.cargando.set(true);
    this.errorApi.set(null);

    this.etiquetaService.getAll(nombre).subscribe({
      next: (datos) => {
        const adaptadas = datos.map((item) => this.mapearAEstadoVista(item));
        this.etiquetas.set(adaptadas);
        this.cargando.set(false);
      },
      error: (err) => {
        console.error('Error al cargar etiquetas:', err);
        this.errorApi.set('No se pudieron cargar las etiquetas desde el servidor.');
        this.cargando.set(false);
      },
    });
  }

  // Métricas dinámicas para las tarjetas superiores
  readonly totalEtiquetas = computed(() => this.etiquetas().length);
  readonly totalPreguntasEtiquetadas = computed(() =>
    this.etiquetas().reduce((acc, e) => acc + e.preguntasAsociadas, 0)
  );
  readonly etiquetaMasUsada = computed(() => {
    const lista = this.etiquetas();
    if (lista.length === 0) return '—';
    return [...lista].sort((a, b) => b.preguntasAsociadas - a.preguntasAsociadas)[0].nombre;
  });

  // Filtrado y ordenación combinados
  readonly etiquetasFiltradas = computed(() => {
    const termino = this.busqueda().toLowerCase().trim();
    const gama = this.gamaSeleccionada();
    const orden = this.ordenSeleccionado();

    const filtradas = this.etiquetas().filter((e) => {
      const coincideTexto =
        !termino ||
        e.nombre.toLowerCase().includes(termino) ||
        (e.color ?? '').toLowerCase().includes(termino);

      const coincideGama = gama === 'TODAS' || e.gama === gama;

      return coincideTexto && coincideGama;
    });

    if (orden === 'NOMBRE_ASC') {
      return [...filtradas].sort((a, b) => a.nombre.localeCompare(b.nombre));
    }
    if (orden === 'MAS_USADAS') {
      return [...filtradas].sort((a, b) => b.preguntasAsociadas - a.preguntasAsociadas);
    }
    return filtradas;
  });

  // Etiquetas visibles en la página actual
  readonly etiquetasPaginadas = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;
    return this.etiquetasFiltradas().slice(inicio, inicio + this.itemsPorPagina);
  });

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.etiquetasFiltradas().length / this.itemsPorPagina))
  );

  readonly paginasArray = computed(() =>
    Array.from({ length: this.totalPaginas() }, (_, i) => i + 1)
  );

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  cambiarFiltroGama(gama: string): void {
    this.gamaSeleccionada.set(gama);
    this.paginaActual.set(1);
  }

  cambiarOrden(orden: string): void {
    this.ordenSeleccionado.set(orden);
    this.paginaActual.set(1);
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  abrirModalNueva(): void {
    this.etiquetaEditandoId.set(null);
    this.formNombre = '';
    this.formColorHex = '#0d6efd';
    this.mostrarModal.set(true);
  }

  abrirModalEditar(etiqueta: EtiquetaVista): void {
    this.etiquetaEditandoId.set(etiqueta.id);
    this.formNombre = etiqueta.nombre;
    this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');
    this.mostrarModal.set(true);
  }

  cerrarModal(): void {
    this.mostrarModal.set(false);
    this.etiquetaEditandoId.set(null);
    this.formNombre = '';
  }

  guardarEtiqueta(): void {
    const nombreLimpio = this.formNombre.trim();
    if (!nombreLimpio) return;

    const colorRgb = this.hexToRgb(this.formColorHex);
    const idEdicion = this.etiquetaEditandoId();

    if (idEdicion !== null) {
      // Actualización contra PUT /etiquetas/{id} (cuando lo implementes en Spring)
      this.etiquetaService.update(idEdicion, { nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (actualizada) => {
          const vistaActualizada = this.mapearAEstadoVista(actualizada, 'Editada ahora');
          this.etiquetas.update((lista) =>
            lista.map((item) => (item.id === idEdicion ? vistaActualizada : item))
          );
          this.cerrarModal();
        },
        error: (err) => {
          alert(err?.error?.message ?? 'Error al actualizar la etiqueta');
        },
      });
    } else {
      // Creación real contra POST /etiquetas
      this.etiquetaService.create({ nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (creada) => {
          const nuevaVista = this.mapearAEstadoVista(creada, 'Creada ahora');
          this.etiquetas.update((lista) => [nuevaVista, ...lista]);
          this.paginaActual.set(1);
          this.cerrarModal();
        },
        error: (err) => {
          // Captura el 409 CONFLICT si ya existe una etiqueta con ese nombre
          alert(err?.error?.message ?? 'Ya existe una etiqueta con ese nombre o los datos no son válidos.');
        },
      });
    }
  }

  eliminarEtiqueta(id: number): void {
    // Borrado contra DELETE /etiquetas/{id} (cuando lo implementes en Spring)
    this.etiquetaService.delete(id).subscribe({
      next: () => {
        this.etiquetas.update((lista) => lista.filter((e) => e.id !== id));
        if (this.paginaActual() > this.totalPaginas()) {
          this.paginaActual.set(this.totalPaginas());
        }
      },
      error: (err) => {
        console.error('Error al eliminar etiqueta:', err);
        alert('No se pudo eliminar la etiqueta.');
      },
    });
  }

  /**
   * Adapta el DTO Etiqueta { id, nombre, color } recibido de Spring Boot
   * al modelo enriquecido que necesita la tabla.
   */
  private mapearAEstadoVista(
    etiqueta: Etiqueta,
    ultimaActualizacion = 'Sincronizada'
  ): EtiquetaVista {
    const colorSeguro = etiqueta.color ?? 'rgb(13, 110, 253)';
    const hex = this.rgbToHex(colorSeguro);
    const { gama, gamaEtiqueta } = this.clasificarColor(hex);

    return {
      ...etiqueta,
      color: colorSeguro,
      gama,
      gamaEtiqueta,
      preguntasAsociadas: 0, // Se actualizará cuando el DTO incluya el conteo real
      ultimaActualizacion,
    };
  }

  hexToRgb(hex: string): string {
    const limpio = hex.replace('#', '');
    const r = parseInt(limpio.substring(0, 2), 16) || 0;
    const g = parseInt(limpio.substring(2, 4), 16) || 0;
    const b = parseInt(limpio.substring(4, 6), 16) || 0;
    return `rgb(${r}, ${g}, ${b})`;
  }

  private rgbToHex(rgb: string): string {
    const match = rgb.match(/\d+/g);
    if (!match || match.length < 3) return '#0d6efd';
    const toHex = (n: string) => Number(n).toString(16).padStart(2, '0');
    return `#${toHex(match[0])}${toHex(match[1])}${toHex(match[2])}`;
  }

  private clasificarColor(hex: string): { gama: GamaColor; gamaEtiqueta: string } {
    const limpio = hex.replace('#', '');
    const r = parseInt(limpio.substring(0, 2), 16) || 0;
    const g = parseInt(limpio.substring(2, 4), 16) || 0;
    const b = parseInt(limpio.substring(4, 6), 16) || 0;

    if (r > 180 && g > 150 && b < 100) return { gama: 'AMARILLO', gamaEtiqueta: 'Amarillo' };
    if (r > g && r > b && b > 100) return { gama: 'MORADO', gamaEtiqueta: 'Morado' };
    if (r >= g && r >= b) return { gama: 'ROJO', gamaEtiqueta: 'Rojo' };
    if (g >= r && g >= b) return { gama: 'VERDE', gamaEtiqueta: 'Verde' };
    return { gama: 'AZUL', gamaEtiqueta: 'Azul' };
  }
}
2. Verificación indispensable en app.config.ts
Para que HttpClient inyectado en EtiquetaService funcione al arrancar la aplicación, comprueba que provideHttpClient() esté registrado en src/app/app.config.ts:

TypeScript
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(),
  ],
};
Puntos clave de la integración
Carga inicial automática (ngOnInit): Nada más entrar a /etiquetas, se dispara GET http://localhost:8080/etiquetas y se adaptan los DTOs (id, nombre, color) mediante mapearAEstadoVista para calcular automáticamente su gama cromática (ROJO, AZUL, VERDE, etc.) y pintar el swatch y el badge.

Creación conectada (POST): Al guardar desde el modal, llama directamente a etiquetaService.create(...) y añade la respuesta real del backend (con su id autogenerado en base de datos) a la lista reactiva.

Aviso de CORS y Security: Si en Spring Boot tienes spring-boot-starter-security activo en el pom.xml, asegúrate de permitir las peticiones GET y POST a /etiquetas/** (y habilitar .cors(Customizer.withDefaults())) en tu SecurityFilterChain, o Angular recibirá un error 401/403 al intentar listar.

