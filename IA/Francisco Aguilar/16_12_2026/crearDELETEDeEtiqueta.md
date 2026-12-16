 Toma el rol de un programador experto en Spring Boot y ayudame a crear el controller y service para realizar la peticion DELETE de etiquetas. Te comparto mi controller y service actual. No respondas nada.

Entendido. Quedo a la espera de que me pases tu código actual de EtiquetaController y EtiquetaService para implementar el endpoint DELETE /etiquetas/{id} adaptado exactamente a tu arquitectura.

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

// @PreAuthorize("hasRole('ADMIN')") // activar con la HU-07 (+ @EnableMethodSecurity)

public ResponseEntity<EtiquetaResponse> crear(@Valid @RequestBody EtiquetaCreateRequest request) {

EtiquetaResponse creada = etiquetaService.crear(request);


URI location = ServletUriComponentsBuilder.fromCurrentRequest()

.path("/{id}")

.buildAndExpand(creada.id())

.toUri();


return ResponseEntity.created(location).body(creada);

}


@PutMapping("/{id}")

// @PreAuthorize("hasRole('ADMIN')") // activar con la HU-07 (+ @EnableMethodSecurity)

public ResponseEntity<EtiquetaResponse> editar(

@PathVariable Long id,

@Valid @RequestBody EtiquetaUpdateRequest request) {

return ResponseEntity.ok(etiquetaService.editar(id, request));

}

}

Recibido EtiquetaController.java. Quedo a la espera de que me pases EtiquetaService.java (y, si aplica, la relación en Etiqueta o Pregunta por si necesitas desasociar o controlar restricciones de clave foránea al borrar) para implementar el método DELETE encajado exactamente con tu código.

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

Aquí tienes la implementación del endpoint DELETE /etiquetas/{id} integrada con tu arquitectura actual en Spring Boot, siguiendo tus convenciones (ResponseStatusException, @Transactional, código de estado 204 No Content y preparado para la futura autorización HU-07).
1. EtiquetaService.java

Se añade el método eliminar(Long id) anotado con @Transactional. Comprueba primero que la etiqueta exista para devolver un 404 Not Found coherente con el resto de tus métodos (buscarPorId y editar):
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

    @Transactional
    public void eliminar(Long id) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));

        etiquetaRepository.delete(etiqueta);
    }
}

2. EtiquetaController.java

Se añade el método eliminar mapeado con @DeleteMapping("/{id}"), devolviendo ResponseEntity.noContent().build() (204 No Content), que encaja directamente con el delete(id: number): Observable<void> de tu servicio en Angular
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

    @DeleteMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        etiquetaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

    Nota sobre integridad referencial con Pregunta: Si en tu modelo Pregunta es el lado propietario de la relación (@ManyToMany con @JoinTable en Pregunta y mappedBy = "etiquetas" en Etiqueta), intentar borrar una etiqueta asignada a alguna pregunta lanzará una DataIntegrityViolationException (500 por defecto). Si quieres impedir el borrado con un 409 Conflict legible o desasociarla automáticamente antes de eliminar, compárteme la entidad Etiqueta y lo ajustamos.

@Getter

@Setter

@ToString

@NoArgsConstructor

@AllArgsConstructor

@Builder

@Entity

public class Etiqueta {


@Id @GeneratedValue

private Long id;


@NotBlank(message = "El nombre es obligatorio")

@Size(max = 40, message = "El nombre no puede superar los 40 caracteres")

@Column(nullable = false, length = 40, unique = true)

private String nombre;


@Column(length = 20)

@Pattern(

regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" +

"\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$",

message = "El formato debe ser rgb(R, G, B) con valores entre 0 y 255"

)

private String color;

}

Tu entidad Etiqueta actual no tiene ninguna relación definida todavía (id, nombre y color), por lo que no existe ninguna restricción de clave foránea que impida o complique el borrado en este momento.

El código del EtiquetaController y EtiquetaService que generamos en el paso anterior te sirve tal cual sin modificaciones y funcionará a la primera:

    Si el id existe, etiquetaRepository.delete(etiqueta) elimina el registro y el controlador devuelve 204 No Content.

    Si el id no existe, el servicio lanza ResponseStatusException(HttpStatus.NOT_FOUND) y el controlador responde con 404 Not Found.

(Nota: Cuando más adelante implementes la entidad Pregunta y añadas una relación @ManyToMany con Etiqueta, simplemente tendrás que decidir si quieres desasociar la etiqueta de sus preguntas antes del delete o lanzar un 409 Conflict si está en uso).

A continuacion toma el rol de un programador expereto en Angular y ayudame a hacer la conexion con la API. Te comparto el componente y el servicio, ademas de una captura de como queda e lmodal. No me mandes nada hasta tener esa informacion.

Recibida la captura del modal de confirmación de borrado (Eliminar etiqueta con validación por texto exacto y vista previa del badge y su código rgb(37, 99, 235))
.   
imagen.png

Quedo a la espera de que me compartas el código de tu componente (etiquetas-page.ts y etiquetas-page.html) y de tu EtiquetaService para conectar el botón Eliminar etiqueta con el endpoint DELETE /etiquetas/{id}.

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

Recibido EtiquetaService (que ya incluye correctamente el método delete(id: number): Observable<void>).

Quedo a la espera de que me pases el código de tu componente (etiquetas-page.ts y etiquetas-page.html) para conectar la lógica del modal de confirmación y el borrado contra la API.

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

Recibido etiquetas-page.ts. Para encajar el modal de borrado exactamente con tus clases CSS, estructura de tabla y el botón de eliminar de cada fila, pásame ahora etiquetas-page.html (y si tienes ya el boceto del modal en el HTML o en el CSS, inclúyelo también).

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

class="form-control rounded-3" placeholder="Ej. Derecho Constitucional" [disabled]="guardando()"

[(ngModel)]="formNombre" />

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

<button type="button" class="btn btn-light rounded-3" [disabled]="guardando()" (click)="cerrarModal()">

Cancelar

</button>

<button type="submit" class="btn btn-primary rounded-3" [disabled]="guardando() || !formNombre.trim()">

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

Aquí tienes la implementación completa en Angular para conectar el modal de confirmación de borrado (igual al diseño de tu captura) con el endpoint DELETE /etiquetas/{id} de tu EtiquetaService
.   
imagen.png
1. Lógica del componente (etiquetas-page.ts)

Se sustituye el borrado directo con alert() por un flujo controlado mediante Signals (etiquetaAEliminar, confirmacionEliminacion, eliminando, errorEliminar) y una propiedad computada puedeConfirmarEliminacion que habilita el botón rojo Eliminar etiqueta únicamente cuando el texto escrito coincide exactamente con el nombre de la etiqueta
:   
imagen.png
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

  // Estado del modal de eliminación
  readonly etiquetaAEliminar = signal<EtiquetaVista | null>(null);
  readonly confirmacionEliminacion = signal<string>('');
  readonly eliminando = signal<boolean>(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly puedeConfirmarEliminacion = computed(() => {
    const objetivo = this.etiquetaAEliminar();
    if (!objetivo || this.eliminando()) return false;
    return this.confirmacionEliminacion().trim() === objetivo.nombre;
  });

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

  // --- Lógica del Modal de Eliminación ---

  abrirModalEliminar(etiqueta: EtiquetaVista): void {
    this.etiquetaAEliminar.set(etiqueta);
    this.confirmacionEliminacion.set('');
    this.errorEliminar.set(null);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.etiquetaAEliminar.set(null);
    this.confirmacionEliminacion.set('');
    this.errorEliminar.set(null);
  }

  confirmarEliminacionEtiqueta(): void {
    const objetivo = this.etiquetaAEliminar();
    if (!objetivo || !this.puedeConfirmarEliminacion()) return;

    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.etiquetaService.delete(objetivo.id).subscribe({
      next: () => {
        this.etiquetas.update((lista) => lista.filter((e) => e.id !== objetivo.id));
        if (this.paginaActual() > this.totalPaginas()) {
          this.paginaActual.set(this.totalPaginas());
        }
        this.eliminando.set(false);
        this.cerrarModalEliminar();
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        this.errorEliminar.set(
          this.obtenerMensajeError(err, 'No se pudo eliminar la etiqueta en el servidor.')
        );
      },
    });
  }

  private obtenerMensajeError(err: HttpErrorResponse, fallback: string): string {
    if (err.status === 409) {
      return err.error?.detail || err.error?.message || 'No se puede completar la operación por un conflicto.';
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

2. Cambios en la plantilla (etiquetas-page.html)

    En la columna de acciones de la tabla, cambia el (click) del botón Eliminar para abrir el modal pasando el objeto etiqueta completo:

HTML

<button type="button" class="btn btn-sm btn-outline-danger rounded-3 px-2 py-1"
    (click)="abrirModalEliminar(etiqueta)">
    Eliminar
</button>

    Al final de etiquetas-page.html (justo debajo del modal de edición), añade el bloque @if (etiquetaAEliminar(); as etiqueta) replicando fielmente el diseño de tu captura (icono circular rojo, descripción, tarjeta con vista previa del badge + código RGB, validación escribiendo el nombre exacto y botones inferiores)
    :
    imagen.png

HTML

<!-- Modal Bootstrap para Eliminar Etiqueta -->
@if (etiquetaAEliminar(); as etiqueta) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog" aria-modal="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content rounded-4 border-0 shadow p-2" (ngSubmit)="confirmarEliminacionEtiqueta()">
            <div class="modal-header border-bottom-0 pb-2 d-flex align-items-center justify-content-between">
                <div class="d-flex align-items-center gap-3">
                    <div class="rounded-circle bg-danger-subtle text-danger d-flex align-items-center justify-content-center flex-shrink-0"
                        style="width: 44px; height: 44px;">
                        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="currentColor"
                            viewBox="0 0 16 16" aria-hidden="true">
                            <path
                                d="M5.5 5.5A.5.5 0 0 1 6 6v6a.5.5 0 0 1-1 0V6a.5.5 0 0 1 .5-.5m2.5 0a.5.5 0 0 1 .5.5v6a.5.5 0 0 1-1 0V6a.5.5 0 0 1 .5-.5m3 .5a.5.5 0 0 0-1 0v6a.5.5 0 0 0 1 0z" />
                            <path
                                d="M14.5 3a1 1 0 0 1-1 1H13v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V4h-.5a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1H6a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1h3.5a1 1 0 0 1 1 1zM4.118 4 4 4.059V13a1 1 0 0 0 1 1h6a1 1 0 0 0 1-1V4.059L11.882 4zM2.5 3h11V2h-11z" />
                        </svg>
                    </div>
                    <h2 class="modal-title h4 fw-bold text-dark mb-0">Eliminar etiqueta</h2>
                </div>
                <button type="button" class="btn-close" aria-label="Cerrar" [disabled]="eliminando()"
                    (click)="cerrarModalEliminar()"></button>
            </div>

            <div class="modal-body pt-2">
                @if (errorEliminar()) {
                <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
                    {{ errorEliminar() }}
                </div>
                }

                <p class="text-secondary small lh-base mb-3">
                    ¿Estás seguro de que deseas eliminar esta etiqueta? Se desvinculará de todas las preguntas
                    asociadas y esta acción no se puede deshacer.
                </p>

                <!-- Tarjeta resumen de la etiqueta seleccionada -->
                <div
                    class="border rounded-3 bg-body-tertiary px-3 py-2 d-flex align-items-center justify-content-between gap-2 mb-3">
                    <span class="badge rounded-pill fw-medium px-3 py-2 text-white text-truncate"
                        [style.background-color]="etiqueta.color">
                        {{ etiqueta.nombre }}
                    </span>
                    <span class="text-secondary small font-monospace flex-shrink-0">
                        {{ etiqueta.color }}
                    </span>
                </div>

                <!-- Campo de confirmación por nombre exacto -->
                <div>
                    <label for="inputConfirmarBorrado" class="form-label small text-dark mb-2">
                        Escribe <strong class="fw-bold">{{ etiqueta.nombre }}</strong> para confirmar
                    </label>
                    <input id="inputConfirmarBorrado" name="confirmacion" type="text" autocomplete="off"
                        class="form-control rounded-3 py-2" [placeholder]="etiqueta.nombre" [disabled]="eliminando()"
                        [ngModel]="confirmacionEliminacion()"
                        (ngModelChange)="confirmacionEliminacion.set($event)" />
                </div>
            </div>

            <div class="modal-footer border-top-0 pt-2 gap-2">
                <button type="button" class="btn btn-light border rounded-3 px-3 py-2 fw-medium"
                    [disabled]="eliminando()" (click)="cerrarModalEliminar()">
                    Cancelar
                </button>
                <button type="submit" class="btn btn-danger rounded-3 px-4 py-2 fw-medium"
                    [disabled]="!puedeConfirmarEliminacion()">
                    @if (eliminando()) {
                    <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                    Eliminando...
                    } @else {
                    Eliminar etiqueta
                    }
                </button>
            </div>
        </form>
    </div>
</div>
}

 Me ha aparecido un error. 2026-12-16T20:24:08.026+01:00 WARN 31576 --- [oposiciones] [nio-8080-exec-3] org.hibernate.orm.jdbc.error : HHH000247: ErrorCode: 23503, SQLState: 23503

2026-12-16T20:24:08.026+01:00 WARN 31576 --- [oposiciones] [nio-8080-exec-3] org.hibernate.orm.jdbc.error : Violación de una restricción de Integridad Referencial: "FKQNNRLO9YTY31FUJBQBHBVDW7G: PUBLIC.TEST_ETIQUETA FOREIGN KEY(ETIQUETA_ID) REFERENCES PUBLIC.ETIQUETA(ID) (CAST(1 AS BIGINT))"

Referential integrity constraint violation: "FKQNNRLO9YTY31FUJBQBHBVDW7G: PUBLIC.TEST_ETIQUETA FOREIGN KEY(ETIQUETA_ID) REFERENCES PUBLIC.ETIQUETA(ID) (CAST(1 AS BIGINT))"; SQL statement:

delete from etiqueta where id=? [23503-252]

Ese error ocurre porque en tu base de datos existe una tabla intermedia TEST_ETIQUETA (creada por la relación @ManyToMany entre Test y Etiqueta) donde Test es la entidad propietaria de la relación (@JoinTable(name = "test_etiqueta", ...)).

Al ejecutar etiquetaRepository.delete(etiqueta) sobre la etiqueta con id = 1, H2 lanza una violación de integridad referencial (SQLState: 23503) porque todavía hay uno o más registros en TEST_ETIQUETA apuntando a esa etiqueta.

Como viste en el texto de tu propio modal de Angular ("Se desvinculará de todas las preguntas asociadas..."), tienes dos formas de solucionarlo en EtiquetaService según el comportamiento que quieras darle al negocio:
Opción A: Desvincular la etiqueta de los tests antes de borrarla (Recomendada)

Si quieres permitir que se borre la etiqueta eliminando antes sus filas en TEST_ETIQUETA sin borrar los tests, necesitas desasociarla desde el lado propietario (TestRepository) dentro de EtiquetaService.eliminar(Long id):

    En TestRepository.java, añade un método derivado para buscar los tests que tienen esa etiqueta:

Java

List<Test> findByEtiquetasId(Long etiquetaId);

    En EtiquetaService.java, inyecta TestRepository y limpia la colección antes del delete:

Java

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final TestRepository testRepository;
    private final EtiquetaMapper mapper;

    // ... resto de métodos ...

    @Transactional
    public void eliminar(Long id) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));

        // 1. Desvincular la etiqueta de todos los tests asociados (limpia TEST_ETIQUETA)
        List<Test> testsAsociados = testRepository.findByEtiquetasId(id);
        for (Test test : testsAsociados) {
            test.getEtiquetas().remove(etiqueta);
        }

        // 2. Ahora ya se puede eliminar sin violar la clave foránea
        etiquetaRepository.delete(etiqueta);
    }
}

(Nota: Cuando más adelante conectes también Pregunta con Etiqueta mediante PREGUNTA_ETIQUETA, harás exactamente lo mismo con preguntaRepository.findByEtiquetasId(id)).
Opción B: Impedir el borrado si está en uso devolviendo 409 Conflict

Si prefieres no permitir borrar una etiqueta mientras esté asignada a algún test (en lugar de devolver un 500 Internal Server Error genérico):

    En TestRepository.java:

Java

boolean existsByEtiquetasId(Long etiquetaId);

    En EtiquetaService.java:

Java

@Transactional
public void eliminar(Long id) {
    Etiqueta etiqueta = etiquetaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No se ha encontrado ninguna etiqueta con el id " + id));

    if (testRepository.existsByEtiquetasId(id)) {
        throw new ResponseStatusException(HttpStatus.CONFLICT,
                "No se puede eliminar la etiqueta porque está asignada a uno o más tests");
    }

    etiquetaRepository.delete(etiqueta);
}

Con esta opción, el obtenerMensajeError que ya tienes en tu modal de Angular capturará automáticamente el código 409 y mostrará el mensaje claro en rojo dentro del modal.