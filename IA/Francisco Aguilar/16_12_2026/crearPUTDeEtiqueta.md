 Toma el rol de un programador experto en Spring Boot y ayudame a crear el controller y service para realizar la peticion PUT de etiquetas. Te comparto mi controller y service actual. No respondas nada.

Entendido. Quedo a la espera de que me pases tu código actual de EtiquetaController y EtiquetaService (y si quieres, el DTO de actualización o EtiquetaRepository para comprobar duplicados al editar) para generar el método PUT encajado con tu arquitectura.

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

El usuario en el turno anterior dijo:
"Toma el rol de un programador experto en Spring Boot y ayudame a crear el controller y service para realizar la peticion PUT de etiquetas. Te comparto mi controller y service actual. No respondas nada."
Y ahora ha compartido el código de EtiquetaController.java. Aún le falta compartir EtiquetaService.java (y si aplica EtiquetaUpdateRequest.java o EtiquetaRepository.java).

Debo responder de forma breve indicando que he recibido EtiquetaController.java y que quedo a la espera de EtiquetaService.java (y del DTO de actualización si ya lo tiene creado) para generar el método PUT completo. Recibido EtiquetaController.java. Quedo a la espera de que me pases EtiquetaService.java (y tu DTO EtiquetaUpdateRequest si ya lo tienes creado) para generar la implementación completa del PUT.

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

Aquí tienes la implementación completa del endpoint PUT /etiquetas/{id} integrada con tu arquitectura actual (DTOs como record, validación con Jakarta Bean Validation, manejo de errores con ResponseStatusException y comprobación de duplicados excluyendo el propio ID).
1. DTO de actualización (EtiquetaUpdateRequest.java)

Si aún no lo tienes creado en el paquete dto, usa este record manteniendo las mismas reglas de validación de tu entidad Etiqueta (nombre obligatorio y formato rgb(R, G, B) opcional)
:
Java

package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EtiquetaUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "El nombre no puede superar los 40 caracteres")
        String nombre,

        @Pattern(
                regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" +
                        "\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$",
                message = "El formato debe ser rgb(R, G, B) con valores entre 0 y 255"
        )
        String color
) {
}

(Nota: Si prefieres reutilizar EtiquetaCreateRequest tanto para crear como para editar, simplemente sustituye EtiquetaUpdateRequest por EtiquetaCreateRequest en los métodos siguientes).
2. EtiquetaRepository.java

Asegúrate de añadir este método derivado en tu repositorio para verificar que no exista otra etiqueta distinta con el mismo nombre al actualizar:
Java

boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

3. EtiquetaService.java

Se añade el método editar anotado con @Transactional. Al modificar los campos de la entidad recuperada (etiqueta), Hibernate sincroniza los cambios automáticamente mediante dirty checking al finalizar la transacción:
Java

package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.controller.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.dto.EtiquetaUpdateRequest;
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

    @Transactional
    public EtiquetaResponse editar(Long id, EtiquetaUpdateRequest request) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));

        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otra etiqueta con el nombre '" + nombre + "'");
        }

        etiqueta.setNombre(nombre);
        etiqueta.setColor(request.color() != null ? request.color().trim() : null);

        return mapper.toResponse(etiqueta);
    }
}

4. EtiquetaController.java

Se añade el endpoint @PutMapping("/{id}") devolviendo 200 OK con la EtiquetaResponse actualizada, listo para conectar con el método update(id, payload) de tu servicio en Angular
:
Java

package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.dto.EtiquetaUpdateRequest;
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

    @PutMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<EtiquetaResponse> editar(
            @PathVariable Long id,
            @Valid @RequestBody EtiquetaUpdateRequest request) {
        return ResponseEntity.ok(etiquetaService.editar(id, request));
    }
}

A continuacion toma el rol de un desarrollador experto en angular y ayudame a introducir la edicion de la etiqueta en el boton de editar. Te voy a compartir mi service y component. No respondas nada

Entendido. Quedo a la espera de que me compartas el código actual de tu EtiquetaService y de tu componente (etiquetas-page.ts y .html) para integrar la edición (update) conectada al endpoint PUT del backend.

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

Recibido el HTML de la plantilla (etiquetas-page.html). Quedo a la espera de que me compartas el TypeScript del componente (etiquetas-page.ts) y EtiquetaService (o confirmar si siguen exactamente iguales a los de tu proyecto) para ajustar el flujo completo de edición.

import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { CommonModule } from '@angular/common';

import { FormsModule } from '@angular/forms';

import { RouterLink } from '@angular/router';

import { Etiqueta } from '../../../interfaces/etiqueta';

import { EtiquetaService } from '../../../services/etiquetas';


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

Tu componente etiquetas-page.ts ya tiene la llamada this.etiquetaService.update(...) conectada al botón Editar, pero le faltan algunos detalles clave para que funcione de forma fluida y segura con tu backend en Spring Boot:

    Estado de guardado (guardando) y manejo de errores en el modal: Evitar dobles clics mientras responde PUT /etiquetas/{id} y mostrar los mensajes de validación/conflicto (400 Bad Request o 409 Conflict) directamente dentro del modal en lugar de usar un alert() bloqueante.

    Conservar preguntasAsociadas al editar: En tu mapearAEstadoVista actual, al editar una etiqueta se sobrescribe preguntasAsociadas a 0. Al actualizar, es mejor conservar el contador que ya tenía esa fila.

    Soporte para tecla Enter / envío de formulario: Envolver el cuerpo del modal en un <form (ngSubmit)="guardarEtiqueta()"> para poder guardar pulsando Enter y respetar la validación required y maxlength="40".

Aquí tienes los archivos actualizados y listos para usar:
1. etiquetas.ts (Servicio)

Verifica que tu servicio tenga exactamente el método update apuntando al endpoint PUT /etiquetas/{id} que creamos en Spring Boot
:
TypeScript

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

  getAll(nombre?: string): Observable<Etiqueta[]> {
    let params = new HttpParams();
    if (nombre && nombre.trim().length > 0) {
      params = params.set('nombre', nombre.trim());
    }
    return this.http.get<Etiqueta[]>(this.apiUrl, { params });
  }

  getById(id: number): Observable<Etiqueta> {
    return this.http.get<Etiqueta>(`${this.apiUrl}/${id}`);
  }

  create(payload: EtiquetaCreateRequest): Observable<Etiqueta> {
    return this.http.post<Etiqueta>(this.apiUrl, payload);
  }

  update(id: number, payload: EtiquetaUpdateRequest): Observable<Etiqueta> {
    return this.http.put<Etiqueta>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

2. etiquetas-page.ts (Componente)

Se añaden las señales guardando y errorModal, la extracción limpia de mensajes de error de Spring Boot y la preservación de preguntasAsociadas al editar:
TypeScript

import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { EtiquetaService } from '../../../services/etiquetas';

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
  readonly guardando = signal<boolean>(false);
  readonly errorModal = signal<string | null>(null);
  formNombre = '';
  formColorHex = '#0d6efd';

  // Listado cargado desde Spring Boot
  readonly etiquetas = signal<EtiquetaVista[]>([]);

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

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
    this.errorModal.set(null);
    this.mostrarModal.set(true);
  }

  abrirModalEditar(etiqueta: EtiquetaVista): void {
    this.etiquetaEditandoId.set(etiqueta.id);
    this.formNombre = etiqueta.nombre;
    this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');
    this.errorModal.set(null);
    this.mostrarModal.set(true);
  }

  cerrarModal(): void {
    if (this.guardando()) return;
    this.mostrarModal.set(false);
    this.etiquetaEditandoId.set(null);
    this.errorModal.set(null);
    this.formNombre = '';
  }

  guardarEtiqueta(): void {
    const nombreLimpio = this.formNombre.trim();
    if (!nombreLimpio) {
      this.errorModal.set('El nombre de la etiqueta es obligatorio.');
      return;
    }

    const colorRgb = this.hexToRgb(this.formColorHex);
    const idEdicion = this.etiquetaEditandoId();

    this.guardando.set(true);
    this.errorModal.set(null);

    if (idEdicion !== null) {
      this.etiquetaService.update(idEdicion, { nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (actualizada) => {
          this.etiquetas.update((lista) =>
            lista.map((item) =>
              item.id === idEdicion
                ? this.mapearAEstadoVista(actualizada, 'Editada ahora', item.preguntasAsociadas)
                : item
            )
          );
          this.guardando.set(false);
          this.cerrarModal();
        },
        error: (err: HttpErrorResponse) => {
          this.guardando.set(false);
          this.errorModal.set(this.obtenerMensajeError(err, 'No se pudo actualizar la etiqueta.'));
        },
      });
    } else {
      this.etiquetaService.create({ nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (creada) => {
          const nuevaVista = this.mapearAEstadoVista(creada, 'Creada ahora', 0);
          this.etiquetas.update((lista) => [nuevaVista, ...lista]);
          this.paginaActual.set(1);
          this.guardando.set(false);
          this.cerrarModal();
        },
        error: (err: HttpErrorResponse) => {
          this.guardando.set(false);
          this.errorModal.set(
            this.obtenerMensajeError(err, 'Ya existe una etiqueta con ese nombre o los datos no son válidos.')
          );
        },
      });
    }
  }

  eliminarEtiqueta(id: number): void {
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

  private obtenerMensajeError(err: HttpErrorResponse, fallback: string): string {
    if (err.status === 409) {
      return err.error?.detail || err.error?.message || 'Ya existe otra etiqueta con ese nombre.';
    }
    if (err.status === 404) {
      return 'La etiqueta ya no existe en el servidor.';
    }
    return err.error?.detail || err.error?.message || fallback;
  }

  private mapearAEstadoVista(
    etiqueta: Etiqueta,
    ultimaActualizacion = 'Sincronizada',
    preguntasAsociadas = 0
  ): EtiquetaVista {
    const colorSeguro = etiqueta.color ?? 'rgb(13, 110, 253)';
    const hex = this.rgbToHex(colorSeguro);
    const { gama, gamaEtiqueta } = this.clasificarColor(hex);

    return {
      ...etiqueta,
      color: colorSeguro,
      gama,
      gamaEtiqueta,
      preguntasAsociadas,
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

3. Actualización del bloque del modal en etiquetas-page.html

Sustituye el bloque @if (mostrarModal()) al final de tu HTML para incluir la alerta de error del servidor (errorModal()), el estado disabled mientras guarda y una vista previa en tiempo real del badge con el color elegido:
HTML

<!-- Modal Bootstrap para Crear / Editar Etiqueta -->
@if (mostrarModal()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content rounded-4 border-0 shadow" (ngSubmit)="guardarEtiqueta()">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">
                    {{ etiquetaEditandoId() !== null ? 'Editar etiqueta' : 'Nueva etiqueta' }}
                </h2>
                <button type="button" class="btn-close" aria-label="Cerrar" [disabled]="guardando()"
                    (click)="cerrarModal()"></button>
            </div>

            <div class="modal-body">
                @if (errorModal()) {
                <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
                    {{ errorModal() }}
                </div>
                }

                <div class="mb-3">
                    <label for="inputNombreEtiqueta" class="form-label small fw-medium">Nombre de la etiqueta</label>
                    <input id="inputNombreEtiqueta" name="nombre" type="text" maxlength="40" required
                        class="form-control rounded-3" placeholder="Ej. Derecho Constitucional"
                        [disabled]="guardando()" [(ngModel)]="formNombre" />
                    <div class="form-text x-small">Máximo 40 caracteres.</div>
                </div>

                <div class="mb-3">
                    <label for="inputColorEtiqueta" class="form-label small fw-medium">Color identificador</label>
                    <div class="d-flex align-items-center gap-3">
                        <input id="inputColorEtiqueta" name="color" type="color"
                            class="form-control form-control-color rounded-3" title="Elige un color"
                            [disabled]="guardando()" [(ngModel)]="formColorHex" />
                        <span class="badge bg-body-secondary text-dark font-monospace px-3 py-2">
                            {{ hexToRgb(formColorHex) }}
                        </span>
                    </div>
                </div>

                <div>
                    <span class="form-label small fw-medium d-block">Vista previa</span>
                    <span class="badge rounded-pill fw-medium px-3 py-2 text-white"
                        [style.background-color]="hexToRgb(formColorHex)">
                        {{ formNombre.trim() || 'Nombre de etiqueta' }}
                    </span>
                </div>
            </div>

            <div class="modal-footer border-top-0 pt-0">
                <button type="button" class="btn btn-light rounded-3" [disabled]="guardando()"
                    (click)="cerrarModal()">
                    Cancelar
                </button>
                <button type="submit" class="btn btn-primary rounded-3"
                    [disabled]="guardando() || !formNombre.trim()">
                    @if (guardando()) {
                    <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                    Guardando...
                    } @else {
                    {{ etiquetaEditandoId() !== null ? 'Guardar cambios' : 'Crear etiqueta' }}
                    }
                </button>
            </div>
        </form>
    </div>
</div>
}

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

Tu EtiquetaService ya está perfecto: el método update(id: number, payload: EtiquetaUpdateRequest) realiza exactamente la petición PUT contra ${environment.apiUrl}/etiquetas/${id}
.

Para que el botón Editar de cada fila en la tabla funcione de principio a fin conectado al PUT /etiquetas/{id} de Spring Boot (con validación, estado de carga mientras guarda, control de duplicados 409 Conflict sin usar alert() y conservando el número de preguntas asociadas), asegúrate de tener aplicadas estas actualizaciones en el componente:
1. etiquetas-page.ts (Lógica de edición conectada al PUT)

Añade las señales guardando y errorModal, la gestión limpia de errores HTTP de Spring Boot y la conservación de preguntasAsociadas al editar una etiqueta existente:
TypeScript

import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { EtiquetaService } from '../../../services/etiquetas';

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
  readonly guardando = signal<boolean>(false);
  readonly errorModal = signal<string | null>(null);
  formNombre = '';
  formColorHex = '#0d6efd';

  // Listado cargado desde Spring Boot
  readonly etiquetas = signal<EtiquetaVista[]>([]);

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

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
    this.errorModal.set(null);
    this.mostrarModal.set(true);
  }

  /**
   * Precarga los datos de la etiqueta seleccionada y abre el modal en modo edición
   */
  abrirModalEditar(etiqueta: EtiquetaVista): void {
    this.etiquetaEditandoId.set(etiqueta.id);
    this.formNombre = etiqueta.nombre;
    this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');
    this.errorModal.set(null);
    this.mostrarModal.set(true);
  }

  cerrarModal(): void {
    if (this.guardando()) return;
    this.mostrarModal.set(false);
    this.etiquetaEditandoId.set(null);
    this.errorModal.set(null);
    this.formNombre = '';
  }

  guardarEtiqueta(): void {
    const nombreLimpio = this.formNombre.trim();
    if (!nombreLimpio) {
      this.errorModal.set('El nombre de la etiqueta es obligatorio.');
      return;
    }

    const colorRgb = this.hexToRgb(this.formColorHex);
    const idEdicion = this.etiquetaEditandoId();

    this.guardando.set(true);
    this.errorModal.set(null);

    if (idEdicion !== null) {
      // Petición PUT /etiquetas/{id}
      this.etiquetaService.update(idEdicion, { nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (actualizada) => {
          this.etiquetas.update((lista) =>
            lista.map((item) =>
              item.id === idEdicion
                ? this.mapearAEstadoVista(actualizada, 'Editada ahora', item.preguntasAsociadas)
                : item
            )
          );
          this.guardando.set(false);
          this.cerrarModal();
        },
        error: (err: HttpErrorResponse) => {
          this.guardando.set(false);
          this.errorModal.set(this.obtenerMensajeError(err, 'No se pudo actualizar la etiqueta.'));
        },
      });
    } else {
      // Petición POST /etiquetas
      this.etiquetaService.create({ nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (creada) => {
          const nuevaVista = this.mapearAEstadoVista(creada, 'Creada ahora', 0);
          this.etiquetas.update((lista) => [nuevaVista, ...lista]);
          this.paginaActual.set(1);
          this.guardando.set(false);
          this.cerrarModal();
        },
        error: (err: HttpErrorResponse) => {
          this.guardando.set(false);
          this.errorModal.set(
            this.obtenerMensajeError(err, 'Ya existe una etiqueta con ese nombre o los datos no son válidos.')
          );
        },
      });
    }
  }

  eliminarEtiqueta(id: number): void {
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

  private obtenerMensajeError(err: HttpErrorResponse, fallback: string): string {
    if (err.status === 409) {
      return err.error?.detail || err.error?.message || 'Ya existe otra etiqueta con ese nombre.';
    }
    if (err.status === 404) {
      return 'La etiqueta ya no existe en el servidor.';
    }
    return err.error?.detail || err.error?.message || fallback;
  }

  private mapearAEstadoVista(
    etiqueta: Etiqueta,
    ultimaActualizacion = 'Sincronizada',
    preguntasAsociadas = 0
  ): EtiquetaVista {
    const colorSeguro = etiqueta.color ?? 'rgb(13, 110, 253)';
    const hex = this.rgbToHex(colorSeguro);
    const { gama, gamaEtiqueta } = this.clasificarColor(hex);

    return {
      ...etiqueta,
      color: colorSeguro,
      gama,
      gamaEtiqueta,
      preguntasAsociadas,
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

2. Bloque del modal en etiquetas-page.html

Sustituye la sección @if (mostrarModal()) de tu HTML para que al pulsar Editar en cualquier fila se muestre la alerta de validación/conflicto dentro del propio modal, el botón se deshabilite con spinner mientras responde el backend y se visualice la vista previa del badge antes de confirmar:
HTML

<!-- Modal Bootstrap para Crear / Editar Etiqueta -->
@if (mostrarModal()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content rounded-4 border-0 shadow" (ngSubmit)="guardarEtiqueta()">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">
                    {{ etiquetaEditandoId() !== null ? 'Editar etiqueta' : 'Nueva etiqueta' }}
                </h2>
                <button type="button" class="btn-close" aria-label="Cerrar" [disabled]="guardando()"
                    (click)="cerrarModal()"></button>
            </div>

            <div class="modal-body">
                @if (errorModal()) {
                <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
                    {{ errorModal() }}
                </div>
                }

                <div class="mb-3">
                    <label for="inputNombreEtiqueta" class="form-label small fw-medium">Nombre de la etiqueta</label>
                    <input id="inputNombreEtiqueta" name="nombre" type="text" maxlength="40" required
                        class="form-control rounded-3" placeholder="Ej. Derecho Constitucional"
                        [disabled]="guardando()" [(ngModel)]="formNombre" />
                    <div class="form-text x-small">Máximo 40 caracteres.</div>
                </div>

                <div class="mb-3">
                    <label for="inputColorEtiqueta" class="form-label small fw-medium">Color identificador</label>
                    <div class="d-flex align-items-center gap-3">
                        <input id="inputColorEtiqueta" name="color" type="color"
                            class="form-control form-control-color rounded-3" title="Elige un color"
                            [disabled]="guardando()" [(ngModel)]="formColorHex" />
                        <span class="badge bg-body-secondary text-dark font-monospace px-3 py-2">
                            {{ hexToRgb(formColorHex) }}
                        </span>
                    </div>
                </div>

                <div>
                    <span class="form-label small fw-medium d-block">Vista previa</span>
                    <span class="badge rounded-pill fw-medium px-3 py-2 text-white"
                        [style.background-color]="hexToRgb(formColorHex)">
                        {{ formNombre.trim() || 'Nombre de etiqueta' }}
                    </span>
                </div>
            </div>

            <div class="modal-footer border-top-0 pt-0">
                <button type="button" class="btn btn-light rounded-3" [disabled]="guardando()"
                    (click)="cerrarModal()">
                    Cancelar
                </button>
                <button type="submit" class="btn btn-primary rounded-3"
                    [disabled]="guardando() || !formNombre.trim()">
                    @if (guardando()) {
                    <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                    Guardando...
                    } @else {
                    {{ etiquetaEditandoId() !== null ? 'Guardar cambios' : 'Crear etiqueta' }}
                    }
                </button>
            </div>
        </form>
    </div>
</div>
}

import { Routes } from '@angular/router';

import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';

import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';

import { TestsPage } from './components/test/tests-page/tests-page';

import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';

import { TestForm } from './components/test/test-form/test-form';

import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';


export const routes: Routes = [

{ path: '', redirectTo: 'usuarios', pathMatch: 'full' },

{ path: 'usuarios', component: UsuarioPage },

{ path: 'etiquetas', component: EtiquetaPage },

{ path: 'etiquetas/nueva', component: NuevaEtiquetaComponent },

{ path: 'test', component: TestsPage },

{ path: 'test/nuevo', component: TestForm },

{ path: 'realizaciones', component: PanelEstadisticasPage },

{

path: 'preguntas/nueva',

loadComponent: () =>

import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),

},

{

path: 'preguntas',

loadComponent: () =>

import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),

},

{ path: '**', redirectTo: 'usuarios' },

];

Al revisar tu app.routes.ts, se observa que para crear una etiqueta usas una ruta dedicada (/etiquetas/nueva con NuevaEtiquetaComponent), mientras que para editar tienes dos opciones según cómo quieras estructurar tu flujo en Angular:

    Opción A (Recomendada, sin crear más vistas): Modal en la propia lista (/etiquetas)

        Mantienes la ruta /etiquetas/nueva para el botón superior Nueva etiqueta (como ya lo tienes en tu HTML con routerLink="/etiquetas/nueva").

        Al pulsar Editar en cualquier fila de la tabla, se ejecuta (click)="abrirModalEditar(etiqueta)", abriendo el modal precargado con los datos de esa etiqueta y llamando directamente a etiquetaService.update(id, payload) (PUT /etiquetas/{id}). No necesitas tocar app.routes.ts.

    Opción B: Ruta dedicada /etiquetas/:id/editar reutilizando NuevaEtiquetaComponent

        Si prefieres que Editar navegue a otra página igual que Nueva etiqueta (en lugar de abrir el modal):

            En app.routes.ts, añade la ruta con parámetro dinámico :id:
            TypeScript

            { path: 'etiquetas/nueva', component: NuevaEtiquetaComponent },
            { path: 'etiquetas/:id/editar', component: NuevaEtiquetaComponent },

            En etiquetas-page.html, cambia el botón Editar de (click)="abrirModalEditar(etiqueta)" a [routerLink]="['/etiquetas', etiqueta.id, 'editar']".

            Dentro de NuevaEtiquetaComponent, lee ActivatedRoute (route.snapshot.paramMap.get('id')); si existe id, carga la etiqueta con etiquetaService.getById(id) y al guardar llama a etiquetaService.update(id, payload) en lugar de create(payload).

¿Con cuál de las dos opciones prefieres quedarte (modal en la tabla o reutilizar NuevaEtiquetaComponent con ruta /etiquetas/:id/editar)?

Utiliza el modal. Devuelveme los archivos necesarios

Aquí tienes los archivos completos y listos para reemplazar en tu proyecto (etiquetas-page.ts y etiquetas-page.html), manteniendo tu botón superior Nueva etiqueta con routerLink="/etiquetas/nueva" y utilizando el modal exclusivamente para la edición de etiquetas contra PUT /etiquetas/{id} (tu EtiquetaService y app.routes.ts ya están correctos y no requieren cambios)
.
1. etiquetas-page.ts
TypeScript

import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { EtiquetaService } from '../../../services/etiquetas';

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

  // Estado del modal de edición
  readonly mostrarModal = signal<boolean>(false);
  readonly etiquetaEditandoId = signal<number | null>(null);
  readonly guardando = signal<boolean>(false);
  readonly errorModal = signal<string | null>(null);
  formNombre = '';
  formColorHex = '#0d6efd';

  // Listado cargado desde Spring Boot
  readonly etiquetas = signal<EtiquetaVista[]>([]);

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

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

  abrirModalEditar(etiqueta: EtiquetaVista): void {
    this.etiquetaEditandoId.set(etiqueta.id);
    this.formNombre = etiqueta.nombre;
    this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');
    this.errorModal.set(null);
    this.mostrarModal.set(true);
  }

  cerrarModal(): void {
    if (this.guardando()) return;
    this.mostrarModal.set(false);
    this.etiquetaEditandoId.set(null);
    this.errorModal.set(null);
    this.formNombre = '';
  }

  guardarEdicionEtiqueta(): void {
    const idEdicion = this.etiquetaEditandoId();
    if (idEdicion === null) return;

    const nombreLimpio = this.formNombre.trim();
    if (!nombreLimpio) {
      this.errorModal.set('El nombre de la etiqueta es obligatorio.');
      return;
    }

    const colorRgb = this.hexToRgb(this.formColorHex);
    this.guardando.set(true);
    this.errorModal.set(null);

    this.etiquetaService.update(idEdicion, { nombre: nombreLimpio, color: colorRgb }).subscribe({
      next: (actualizada) => {
        this.etiquetas.update((lista) =>
          lista.map((item) =>
            item.id === idEdicion
              ? this.mapearAEstadoVista(actualizada, 'Editada ahora', item.preguntasAsociadas)
              : item
          )
        );
        this.guardando.set(false);
        this.cerrarModal();
      },
      error: (err: HttpErrorResponse) => {
        this.guardando.set(false);
        this.errorModal.set(this.obtenerMensajeError(err, 'No se pudo actualizar la etiqueta.'));
      },
    });
  }

  eliminarEtiqueta(id: number): void {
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

  private obtenerMensajeError(err: HttpErrorResponse, fallback: string): string {
    if (err.status === 409) {
      return err.error?.detail || err.error?.message || 'Ya existe otra etiqueta con ese nombre.';
    }
    if (err.status === 404) {
      return 'La etiqueta ya no existe en el servidor.';
    }
    return err.error?.detail || err.error?.message || fallback;
  }

  private mapearAEstadoVista(
    etiqueta: Etiqueta,
    ultimaActualizacion = 'Sincronizada',
    preguntasAsociadas = 0
  ): EtiquetaVista {
    const colorSeguro = etiqueta.color ?? 'rgb(13, 110, 253)';
    const hex = this.rgbToHex(colorSeguro);
    const { gama, gamaEtiqueta } = this.clasificarColor(hex);

    return {
      ...etiqueta,
      color: colorSeguro,
      gama,
      gamaEtiqueta,
      preguntasAsociadas,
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

2. etiquetas-page.html
HTML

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

<!-- Modal Bootstrap para Editar Etiqueta -->
@if (mostrarModal()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content rounded-4 border-0 shadow" (ngSubmit)="guardarEdicionEtiqueta()">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">Editar etiqueta</h2>
                <button type="button" class="btn-close" aria-label="Cerrar" [disabled]="guardando()"
                    (click)="cerrarModal()"></button>
            </div>

            <div class="modal-body">
                @if (errorModal()) {
                <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
                    {{ errorModal() }}
                </div>
                }

                <div class="mb-3">
                    <label for="inputNombreEtiqueta" class="form-label small fw-medium">Nombre de la etiqueta</label>
                    <input id="inputNombreEtiqueta" name="nombre" type="text" maxlength="40" required
                        class="form-control rounded-3" placeholder="Ej. Derecho Constitucional"
                        [disabled]="guardando()" [(ngModel)]="formNombre" />
                    <div class="form-text x-small">Máximo 40 caracteres.</div>
                </div>

                <div class="mb-3">
                    <label for="inputColorEtiqueta" class="form-label small fw-medium">Color identificador</label>
                    <div class="d-flex align-items-center gap-3">
                        <input id="inputColorEtiqueta" name="color" type="color"
                            class="form-control form-control-color rounded-3" title="Elige un color"
                            [disabled]="guardando()" [(ngModel)]="formColorHex" />
                        <span class="badge bg-body-secondary text-dark font-monospace px-3 py-2">
                            {{ hexToRgb(formColorHex) }}
                        </span>
                    </div>
                </div>

                <div>
                    <span class="form-label small fw-medium d-block">Vista previa</span>
                    <span class="badge rounded-pill fw-medium px-3 py-2 text-white"
                        [style.background-color]="hexToRgb(formColorHex)">
                        {{ formNombre.trim() || 'Nombre de etiqueta' }}
                    </span>
                </div>
            </div>

            <div class="modal-footer border-top-0 pt-0">
                <button type="button" class="btn btn-light rounded-3" [disabled]="guardando()"
                    (click)="cerrarModal()">
                    Cancelar
                </button>
                <button type="submit" class="btn btn-primary rounded-3"
                    [disabled]="guardando() || !formNombre.trim()">
                    @if (guardando()) {
                    <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                    Guardando...
                    } @else {
                    Guardar cambios
                    }
                </button>
            </div>
        </form>
    </div>
</div>
}
