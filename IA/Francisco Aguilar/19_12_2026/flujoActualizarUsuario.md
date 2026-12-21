 Toma el rol de un experto en Spring Boot y ayudame a crear el controller y service par actualizar usuarios. El admin podra actualizar todos y el usuario solo el suyo.

Siguiendo la estructura y convenciones de tu proyecto (com.salesianos.dam.oposiciones, DTOs con record, ResponseStatusException, @Transactional y rutas completas en UsuarioController sin @RequestMapping a nivel de clase), la forma más limpia y segura de resolver esto es separar las responsabilidades en dos endpoints
:

    PUT /usuarios/me: Para que el usuario autenticado actualice solo sus propios datos básicos (nombre y email), sin poder tocar su rol ni activo.

    PUT /usuarios/{id}: Exclusivo para ADMIN, permitiéndole actualizar cualquier usuario (incluyendo su rol y si está activo).

1. DTOs de actualización

En com.salesianos.dam.oposiciones.dto, crea dos record para evitar que un usuario estándar pueda escalar privilegios enviando rol: "ADMIN" en el JSON:

PerfilUpdateRequest.java (para el usuario autenticado):
Java

package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El formato del email no es válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        String email
) {}

UsuarioUpdateRequest.java (para el administrador):
Java

package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El formato del email no es válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        String email,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        @NotNull(message = "El estado activo es obligatorio")
        Boolean activo
) {}

2. Métodos en UsuarioRepository.java

En com.salesianos.dam.oposiciones.repo.UsuarioRepository, añade esta comprobación para evitar duplicar un email que ya pertenezca a otro usuario al editar (sin fallar si el usuario mantiene su propio email):
Java

boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

3. Métodos en UsuarioService.java

Añade estos dos métodos en com.salesianos.dam.oposiciones.service.UsuarioService. Reutilizamos una pequeña validación privada para el email:
Java

@Transactional
public UsuarioResponse actualizarPerfil(String emailAutenticado, PerfilUpdateRequest request) {
    Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            ));

    String emailNormalizado = validarYNormalizarEmail(request.email(), usuario.getId());

    usuario.setNombre(request.nombre().trim());
    usuario.setEmail(emailNormalizado);

    return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
}

@Transactional
public UsuarioResponse actualizarUsuario(Long id, UsuarioUpdateRequest request) {
    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se ha encontrado ningún usuario con el id " + id
            ));

    String emailNormalizado = validarYNormalizarEmail(request.email(), id);

    usuario.setNombre(request.nombre().trim());
    usuario.setEmail(emailNormalizado);
    usuario.setRol(request.rol());
    usuario.setActivo(request.activo());

    return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
}

private String validarYNormalizarEmail(String email, Long idActual) {
    String emailNormalizado = email.trim().toLowerCase();
    if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, idActual)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe otro usuario registrado con el email '" + emailNormalizado + "'"
        );
    }
    return emailNormalizado;
}

(Imports nuevos si no los tienes: PerfilUpdateRequest y UsuarioUpdateRequest)
4. Endpoints en UsuarioController.java

En com.salesianos.dam.oposiciones.controller.UsuarioController (manteniendo la ruta completa en cada método como ya haces con /usuarios, /usuarios/{id} y /usuarios/me/password)
:
Java

@PutMapping("/usuarios/me")
public ResponseEntity<UsuarioResponse> actualizarPerfil(
        Authentication authentication,
        @Valid @RequestBody PerfilUpdateRequest request) {
    return ResponseEntity.ok(
            usuarioService.actualizarPerfil(authentication.getName(), request)
    );
}

@PutMapping("/usuarios/{id}")
// @PreAuthorize("hasRole('ADMIN')") // Si usas seguridad por método además de SecurityConfig
public ResponseEntity<UsuarioResponse> actualizarUsuario(
        @PathVariable Long id,
        @Valid @RequestBody UsuarioUpdateRequest request) {
    return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
}

5. Regla en SecurityConfig.java

Asegúrate de permitir PUT /usuarios/me para usuarios autenticados antes de la regla general de /usuarios/** exclusiva para ADMIN
:
Java

.requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()
.requestMatchers(HttpMethod.PUT, "/usuarios/me").authenticated()
.requestMatchers(HttpMethod.PATCH, "/usuarios/me/password").authenticated()
.requestMatchers("/usuarios/**").hasRole("ADMIN")

    Ojo con el JWT si el usuario cambia su email: Como el subject de tu token JWT (authentication.getName()) suele ser el email
    , si un usuario cambia su propio correo con PUT /usuarios/me, el token que tiene guardado en el navegador seguirá llevando el email antiguo y la siguiente petición fallará. Si vas a permitir cambiar el email desde /perfil, lo más recomendable es que en Angular cierres sesión y redirijas a /login tras el cambio (o bien que el endpoint devuelva un nuevo JWT).

Ahora toma el rol y ayudame a implementar el actualizar usuario. Por un lado debe haber un boton en la pagina de mi perfil donde actualizar los dato de un user logeado y por otro en la vista de usuarios un boton de detalle donde se pueda editar. Usa un modal en ambos casos

Para mantener el mismo patrón de tu proyecto (componentes standalone, Angular Signals, ReactiveFormsModule, HttpErrorResponse y modales de Bootstrap 5 con @if (mostrarModal())
), lo más limpio es crear los dos métodos en UsuarioService y usar un modal en cada vista:

    En /perfil (UsuarioPerfilPage): Un botón Editar datos junto a Nombre y Correo electrónico que abre un modal para editar solo nombre y email (PUT /usuarios/me).

    En /usuarios (UsuarioPage): Un botón Detalle en cada fila de la tabla que abre un modal con los datos del usuario y un formulario para editar nombre, email, rol y activo (PUT /usuarios/{id}).

1. Interfaces y métodos en usuario.service.ts

Añade las interfaces de actualización en src/app/interfaces/usuario.ts (o junto a tus DTOs):
TypeScript

export interface PerfilUpdateRequest {
  nombre: string;
  email: string;
}

export interface UsuarioUpdateRequest {
  nombre: string;
  email: string;
  rol: RolUsuario;
  activo: boolean;
}

Y en src/app/services/usuario.service.ts, añade los dos métodos HTTP:
TypeScript

updateMe(payload: PerfilUpdateRequest): Observable<Usuario> {
  return this.http.put<Usuario>(`${this.apiUrl}/me`, payload);
}

update(id: number, payload: UsuarioUpdateRequest): Observable<Usuario> {
  return this.http.put<Usuario>(`${this.apiUrl}/${id}`, payload);
}

2. Modal de actualización en Mi Perfil (usuario-perfil-page)

En usuario-perfil-page.ts, añadimos el FormBuilder para el formulario de perfil, las signals del modal (mostrarModalEditar, guardandoPerfil, errorPerfil, exitoPerfil) y la llamada a updateMe()
:
TypeScript

import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { Usuario } from '../../../interfaces/usuario';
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

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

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
  }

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
      next: (usuarioActualizado) => {
        this.usuario.set(usuarioActualizado);
        this.guardandoPerfil.set(false);
        this.exitoPerfil.set('Tus datos se han actualizado correctamente.');
        this.cerrarModalEditar();
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoPerfil.set(false);
        if (err.status === 409) {
          this.errorPerfil.set(err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.');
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

En usuario-perfil-page.html, añade el botón Editar datos (y opcionalmente el mensaje de éxito) en el bloque de datos del perfil
:
HTML

@if (exitoPerfil()) {
  <div class="alert alert-success py-2 small mb-3" role="alert">
    {{ exitoPerfil() }}
  </div>
}

<div class="row g-3">
  <div class="col-md-6">
    <label class="text-secondary small">Nombre</label>
    <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
  </div>
  <div class="col-md-6">
    <label class="text-secondary small">Correo electrónico</label>
    <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
  </div>
  <div class="col-12">
    <button
      type="button"
      class="btn btn-sm btn-outline-primary rounded-3"
      (click)="abrirModalEditar()"
    >
      Editar datos
    </button>
  </div>
  <div class="col-12">
    <label class="text-secondary small">Contraseña</label>
    <div class="d-flex align-items-center justify-content-between gap-3 flex-wrap">
      <div class="fw-semibold text-dark font-monospace">
        {{ passwordEnmascarada() }}
      </div>
      <button
        type="button"
        class="btn btn-sm btn-outline-primary rounded-3"
        (click)="abrirModalPassword()"
      >
        Cambiar
      </button>
    </div>
  </div>
</div>

Y al final de usuario-perfil-page.html, añade el modal de edición de perfil:
HTML

<!-- Modal para editar datos del usuario logueado -->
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
            [disabled]="guardandoPerfil()"
            (click)="cerrarModalEditar()"
          ></button>
        </div>

        <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
          <div class="modal-body pt-3">
            @if (errorPerfil()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorPerfil() }}
              </div>
            }

            <div class="mb-3">
              <label for="perfilNombre" class="form-label small fw-semibold">Nombre</label>
              <input
                id="perfilNombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="perfilForm.controls.nombre.touched && perfilForm.controls.nombre.invalid"
              />
              @if (perfilForm.controls.nombre.touched && perfilForm.controls.nombre.errors?.['required']) {
                <div class="invalid-feedback">El nombre es obligatorio.</div>
              }
            </div>

            <div class="mb-2">
              <label for="perfilEmail" class="form-label small fw-semibold">Correo electrónico</label>
              <input
                id="perfilEmail"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="perfilForm.controls.email.touched && perfilForm.controls.email.invalid"
              />
              @if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['required']) {
                <div class="invalid-feedback">El correo electrónico es obligatorio.</div>
              } @else if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['email']) {
                <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
              }
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              [disabled]="guardandoPerfil()"
              (click)="cerrarModalEditar()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary btn-sm"
              [disabled]="guardandoPerfil()"
            >
              @if (guardandoPerfil()) {
                Guardando...
              } @else {
                Guardar cambios
              }
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

3. Modal de detalle/edición en la lista de usuarios (usuario-page)

En usuario-page.ts, añade ReactiveFormsModule a imports, inyecta FormBuilder y UsuarioService, y añade la lógica del modal de detalle/edición:
TypeScript

// Dentro de imports del @Component:
imports: [CommonModule, FormsModule, ReactiveFormsModule],

// Dentro de la clase UsuarioPage:
private readonly fb = inject(FormBuilder);
private readonly usuarioService = inject(UsuarioService);

readonly mostrarModalDetalle = signal<boolean>(false);
readonly usuarioSeleccionado = signal<UsuarioVista | null>(null);
readonly guardandoUsuario = signal<boolean>(false);
readonly errorEdicion = signal<string | null>(null);

readonly usuarioEditForm = this.fb.nonNullable.group({
  nombre: ['', [Validators.required, Validators.maxLength(100)]],
  email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  rol: ['USER' as RolUsuario, [Validators.required]],
  activo: [true, [Validators.required]],
});

abrirModalDetalle(usuario: UsuarioVista): void {
  this.usuarioSeleccionado.set(usuario);
  this.errorEdicion.set(null);
  this.usuarioEditForm.reset({
    nombre: usuario.nombre,
    email: usuario.email,
    rol: usuario.rol,
    activo: usuario.activo,
  });
  this.mostrarModalDetalle.set(true);
}

cerrarModalDetalle(): void {
  this.mostrarModalDetalle.set(false);
  this.usuarioSeleccionado.set(null);
  this.errorEdicion.set(null);
}

guardarCambiosUsuario(): void {
  const actual = this.usuarioSeleccionado();
  if (!actual || this.usuarioEditForm.invalid) {
    this.usuarioEditForm.markAllAsTouched();
    return;
  }

  this.guardandoUsuario.set(true);
  this.errorEdicion.set(null);

  const payload = this.usuarioEditForm.getRawValue();

  this.usuarioService.update(actual.id, payload).subscribe({
    next: (actualizado) => {
      // Actualizamos el usuario en la lista en memoria para que la tabla y los KPIs se refresquen
      this.usuarios.update((lista) =>
        lista.map((u) => {
          if (u.id !== actualizado.id) return u;

          const partes = actualizado.nombre.trim().split(' ');
          const iniciales = (
            (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
          ).toUpperCase();

          return {
            ...u,
            nombre: actualizado.nombre,
            email: actualizado.email,
            rol: actualizado.rol,
            activo: actualizado.activo,
            iniciales,
            rolEtiqueta: actualizado.rol === 'ADMIN' ? 'Tutor' : 'Opositor',
            estadoEtiqueta: actualizado.activo ? 'Activo' : 'Pendiente',
            rolBadgeClass:
              actualizado.rol === 'ADMIN'
                ? 'badge-tutor'
                : 'bg-body-secondary text-secondary',
            estadoBadgeClass: actualizado.activo
              ? 'bg-success-subtle text-success'
              : 'bg-warning-subtle text-warning-emphasis',
          };
        })
      );

      this.guardandoUsuario.set(false);
      this.cerrarModalDetalle();
    },
    error: (err: HttpErrorResponse) => {
      this.guardandoUsuario.set(false);
      if (err.status === 409) {
        this.errorEdicion.set(err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.');
      } else {
        this.errorEdicion.set('No se pudo actualizar el usuario. Inténtalo de nuevo.');
      }
    },
  });
}

En usuario-page.html, añade el botón Detalle en la columna de acciones de cada fila de la tabla:
HTML

<button
  type="button"
  class="btn btn-sm btn-outline-primary rounded-3"
  (click)="abrirModalDetalle(usuario)"
>
  Detalle
</button>

Y al final de usuario-page.html, añade el modal de detalle/edición:
HTML

<!-- Modal de detalle y edición de usuario (ADMIN) -->
@if (mostrarModalDetalle() && usuarioSeleccionado(); as detalle) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <div>
            <h2 class="modal-title h5 fw-bold mb-0">Detalle de usuario</h2>
            <p class="text-secondary small mb-0">ID #{{ detalle.id }} · Alta: {{ detalle.fechaAlta | date: 'dd/MM/yyyy' }}</p>
          </div>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            [disabled]="guardandoUsuario()"
            (click)="cerrarModalDetalle()"
          ></button>
        </div>

        <form [formGroup]="usuarioEditForm" (ngSubmit)="guardarCambiosUsuario()">
          <div class="modal-body pt-3">
            @if (errorEdicion()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorEdicion() }}
              </div>
            }

            <div class="mb-3">
              <label for="editNombre" class="form-label small fw-semibold">Nombre</label>
              <input
                id="editNombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="usuarioEditForm.controls.nombre.touched && usuarioEditForm.controls.nombre.invalid"
              />
              @if (usuarioEditForm.controls.nombre.touched && usuarioEditForm.controls.nombre.errors?.['required']) {
                <div class="invalid-feedback">El nombre es obligatorio.</div>
              }
            </div>

            <div class="mb-3">
              <label for="editEmail" class="form-label small fw-semibold">Correo electrónico</label>
              <input
                id="editEmail"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.invalid"
              />
              @if (usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.errors?.['required']) {
                <div class="invalid-feedback">El correo electrónico es obligatorio.</div>
              } @else if (usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.errors?.['email']) {
                <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
              }
            </div>

            <div class="row g-3">
              <div class="col-md-6">
                <label for="editRol" class="form-label small fw-semibold">Rol</label>
                <select id="editRol" class="form-select" formControlName="rol">
                  <option value="USER">Opositor (USER)</option>
                  <option value="ADMIN">Tutor (ADMIN)</option>
                </select>
              </div>

              <div class="col-md-6 d-flex align-items-end">
                <div class="form-check form-switch mb-2">
                  <input
                    id="editActivo"
                    class="form-check-input"
                    type="checkbox"
                    role="switch"
                    formControlName="activo"
                  />
                  <label class="form-check-label small fw-semibold" for="editActivo">
                    {{ usuarioEditForm.controls.activo.value ? 'Usuario activo' : 'Usuario inactivo' }}
                  </label>
                </div>
              </div>
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              [disabled]="guardandoUsuario()"
              (click)="cerrarModalDetalle()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary btn-sm"
              [disabled]="guardandoUsuario()"
            >
              @if (guardandoUsuario()) {
                Guardando...
              } @else {
                Guardar cambios
              }
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

Con esto ambos flujos quedan conectados a los endpoints PUT /usuarios/me y PUT /usuarios/{id}, respetando los mismos estilos de Bootstrap y la estructura con Signals que ya usas en el proyecto
.

dame usuario page .ts y .html completo

Aquí tienes usuario-page.ts y usuario-page.html completos, listos para reemplazar, manteniendo tus KPIs dinámicos, filtros, paginación, estados de carga/error y añadiendo el botón Detalle con el modal de edición conectado a PUT /usuarios/{id}
.
1. usuario-page.ts
TypeScript

import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { RolUsuario, Usuario } from '../../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Opositora' | 'Tutor';
  estadoEtiqueta: 'Activa' | 'Activo' | 'Pendiente';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);

  // Estado de carga y error
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  // Listado de usuarios desde el backend
  readonly usuarios = signal<UsuarioVista[]>([]);

  // Filtros reactivos con Signals
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 6;

  // Estado del modal de detalle y edición (ADMIN)
  readonly mostrarModalDetalle = signal<boolean>(false);
  readonly usuarioSeleccionado = signal<UsuarioVista | null>(null);
  readonly guardandoUsuario = signal<boolean>(false);
  readonly errorEdicion = signal<string | null>(null);

  readonly usuarioEditForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    rol: ['USER' as RolUsuario, [Validators.required]],
    activo: [true, [Validators.required]],
  });

  // KPIs dinámicos
  readonly totalActivos = computed(
    () => this.usuarios().filter((u) => u.activo).length
  );
  readonly totalInactivos = computed(
    () => this.usuarios().filter((u) => !u.activo).length
  );
  readonly totalTutores = computed(
    () => this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );

  // Filtrado dinámico combinado
  readonly usuariosFiltrados = computed(() => {
    const termino = this.busqueda().toLowerCase().trim();
    const rol = this.rolSeleccionado();
    const estado = this.estadoSeleccionado();

    return this.usuarios().filter((u) => {
      const coincideTexto =
        !termino ||
        u.nombre.toLowerCase().includes(termino) ||
        u.email.toLowerCase().includes(termino);

      const coincideRol =
        rol === 'TODOS' ||
        (rol === 'TUTOR' && u.rol === 'ADMIN') ||
        (rol === 'OPOSITOR' && u.rol === 'USER');

      const coincideEstado =
        estado === 'TODOS' ||
        (estado === 'ACTIVO' && u.activo) ||
        (estado === 'PENDIENTE' && !u.activo);

      return coincideTexto && coincideRol && coincideEstado;
    });
  });

  // Usuarios visibles en la página actual
  readonly usuariosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;
    return this.usuariosFiltrados().slice(inicio, inicio + this.itemsPorPagina);
  });

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.usuariosFiltrados().length / this.itemsPorPagina))
  );

  readonly paginasArray = computed(() =>
    Array.from({ length: this.totalPaginas() }, (_, i) => i + 1)
  );

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (lista) => {
        this.usuarios.set(lista.map((u) => this.mapearAUsuarioVista(u)));
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error al cargar usuarios:', err);
        this.error.set('No se pudieron cargar los usuarios. Inténtalo de nuevo.');
        this.cargando.set(false);
      },
    });
  }

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  cambiarFiltroRol(rol: string): void {
    this.rolSeleccionado.set(rol);
    this.paginaActual.set(1);
  }

  cambiarFiltroEstado(estado: string): void {
    this.estadoSeleccionado.set(estado);
    this.paginaActual.set(1);
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  abrirModalDetalle(usuario: UsuarioVista): void {
    this.usuarioSeleccionado.set(usuario);
    this.errorEdicion.set(null);
    this.usuarioEditForm.reset({
      nombre: usuario.nombre,
      email: usuario.email,
      rol: usuario.rol,
      activo: usuario.activo,
    });
    this.mostrarModalDetalle.set(true);
  }

  cerrarModalDetalle(): void {
    this.mostrarModalDetalle.set(false);
    this.usuarioSeleccionado.set(null);
    this.errorEdicion.set(null);
  }

  guardarCambiosUsuario(): void {
    const actual = this.usuarioSeleccionado();
    if (!actual || this.usuarioEditForm.invalid) {
      this.usuarioEditForm.markAllAsTouched();
      return;
    }

    this.guardandoUsuario.set(true);
    this.errorEdicion.set(null);

    const payload = this.usuarioEditForm.getRawValue();

    this.usuarioService.update(actual.id, payload).subscribe({
      next: (actualizado) => {
        this.usuarios.update((lista) =>
          lista.map((u) =>
            u.id === actualizado.id ? this.mapearAUsuarioVista(actualizado) : u
          )
        );
        this.guardandoUsuario.set(false);
        this.cerrarModalDetalle();
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoUsuario.set(false);
        if (err.status === 409) {
          this.errorEdicion.set(
            err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.'
          );
        } else {
          this.errorEdicion.set(
            'No se pudo actualizar el usuario. Inténtalo de nuevo.'
          );
        }
      },
    });
  }

  private mapearAUsuarioVista(u: Usuario): UsuarioVista {
    const partes = u.nombre.trim().split(/\s+/);
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    return {
      ...u,
      iniciales,
      ultimoAcceso: u.fechaAlta
        ? `Alta: ${new Date(u.fechaAlta).toLocaleDateString('es-ES')}`
        : '—',
      convocatoria: 'General',
      rolEtiqueta: u.rol === 'ADMIN' ? 'Tutor' : 'Opositor',
      estadoEtiqueta: u.activo ? 'Activo' : 'Pendiente',
      avatarBgClass: u.rol === 'ADMIN' ? 'bg-success-subtle' : 'bg-primary-subtle',
      avatarTextClass: u.rol === 'ADMIN' ? 'text-success' : 'text-primary',
      rolBadgeClass:
        u.rol === 'ADMIN' ? 'badge-tutor' : 'bg-body-secondary text-secondary',
      estadoBadgeClass: u.activo
        ? 'bg-success-subtle text-success'
        : 'bg-warning-subtle text-warning-emphasis',
    };
  }
}

2. usuario-page.html
HTML

<div class="container-fluid py-4 px-3 px-md-4 bg-page-light min-vh-100">
  <!-- Cabecera -->
  <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 mb-4">
    <div>
      <h1 class="h4 fw-bold text-dark mb-1">Gestión de usuarios</h1>
      <p class="text-secondary small mb-0">
        Consulta, filtra y edita los perfiles de opositores y tutores de la plataforma.
      </p>
    </div>
  </div>

  <!-- Tarjetas KPI dinámicas -->
  <div class="row g-3 mb-4">
    <div class="col-12 col-sm-4">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body p-3 p-md-4">
          <div class="text-secondary small mb-1">Usuarios activos</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalActivos() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-sm-4">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body p-3 p-md-4">
          <div class="text-secondary small mb-1">Usuarios inactivos</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalInactivos() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-sm-4">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body p-3 p-md-4">
          <div class="text-secondary small mb-1">Tutores</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalTutores() }}</div>
        </div>
      </div>
    </div>
  </div>

  <!-- Tarjeta principal con filtros y tabla -->
  <div class="card border-0 shadow-sm rounded-4">
    <div class="card-body p-3 p-md-4">
      <!-- Barra de filtros -->
      <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 mb-4">
        <div class="w-100 search-filter-box">
          <input
            type="text"
            class="form-control form-control-sm rounded-3"
            placeholder="Buscar por nombre o correo..."
            [ngModel]="busqueda()"
            (ngModelChange)="actualizarBusqueda($event)"
          />
        </div>

        <div class="d-flex flex-wrap gap-2">
          <select
            class="form-select form-select-sm rounded-3 ps-3 pe-5 w-auto"
            [ngModel]="rolSeleccionado()"
            (ngModelChange)="cambiarFiltroRol($event)"
          >
            <option value="TODOS">Todos los roles</option>
            <option value="OPOSITOR">Opositores</option>
            <option value="TUTOR">Tutores</option>
          </select>

          <select
            class="form-select form-select-sm rounded-3 ps-3 pe-5 w-auto"
            [ngModel]="estadoSeleccionado()"
            (ngModelChange)="cambiarFiltroEstado($event)"
          >
            <option value="TODOS">Estado: todos</option>
            <option value="ACTIVO">Activos</option>
            <option value="PENDIENTE">Inactivos</option>
          </select>
        </div>
      </div>

      <!-- Tabla con estados -->
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0 tabla-fija">
          <thead class="table-light">
            <tr>
              <th class="small fw-semibold text-secondary py-3 ps-3 col-usuario">Usuario</th>
              <th class="small fw-semibold text-secondary py-3 col-correo">Correo</th>
              <th class="small fw-semibold text-secondary py-3 col-convocatoria">Convocatoria</th>
              <th class="small fw-semibold text-secondary py-3 col-rol">Rol</th>
              <th class="small fw-semibold text-secondary py-3 col-estado">Estado</th>
              <th class="small fw-semibold text-secondary py-3 pe-3 text-end">Acciones</th>
            </tr>
          </thead>
          <tbody>
            @if (cargando()) {
              <tr>
                <td colspan="6" class="text-center py-5 text-secondary small">
                  <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
                  Cargando usuarios...
                </td>
              </tr>
            } @else if (error()) {
              <tr>
                <td colspan="6" class="text-center py-5">
                  <div class="text-danger small mb-2">{{ error() }}</div>
                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger rounded-3"
                    (click)="cargarUsuarios()"
                  >
                    Reintentar
                  </button>
                </td>
              </tr>
            } @else {
              @for (usuario of usuariosPaginados(); track usuario.id) {
                <tr>
                  <td class="py-3 ps-3">
                    <div class="d-flex align-items-center gap-3">
                      <div
                        class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                        [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]"
                      >
                        {{ usuario.iniciales }}
                      </div>
                      <div class="min-w-0">
                        <div class="fw-semibold text-dark small text-truncate">{{ usuario.nombre }}</div>
                        <div class="x-small text-muted text-truncate">{{ usuario.ultimoAcceso }}</div>
                      </div>
                    </div>
                  </td>
                  <td class="py-3 text-secondary small text-truncate">{{ usuario.email }}</td>
                  <td class="py-3 fw-semibold text-dark small text-truncate">{{ usuario.convocatoria }}</td>
                  <td class="py-3">
                    <span class="badge rounded-pill fw-medium px-3 py-2" [ngClass]="usuario.rolBadgeClass">
                      {{ usuario.rolEtiqueta }}
                    </span>
                  </td>
                  <td class="py-3">
                    <span class="badge rounded-pill fw-medium px-3 py-2" [ngClass]="usuario.estadoBadgeClass">
                      {{ usuario.estadoEtiqueta }}
                    </span>
                  </td>
                  <td class="py-3 pe-3 text-end">
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-primary rounded-3"
                      (click)="abrirModalDetalle(usuario)"
                    >
                      Detalle
                    </button>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="6" class="text-center py-5 text-secondary small">
                    No se encontraron usuarios que coincidan con los filtros aplicados.
                  </td>
                </tr>
              }
            }
          </tbody>
        </table>
      </div>

      <!-- Paginación -->
      @if (!cargando() && !error() && totalPaginas() > 1) {
        <nav class="d-flex justify-content-between align-items-center pt-3 mt-2 border-top" aria-label="Paginación de usuarios">
          <span class="small text-secondary">
            Página {{ paginaActual() }} de {{ totalPaginas() }}
          </span>
          <ul class="pagination pagination-sm mb-0">
            <li class="page-item" [class.disabled]="paginaActual() === 1">
              <button
                type="button"
                class="page-link"
                (click)="irAPagina(paginaActual() - 1)"
              >
                Anterior
              </button>
            </li>
            @for (pagina of paginasArray(); track pagina) {
              <li class="page-item" [class.active]="pagina === paginaActual()">
                <button
                  type="button"
                  class="page-link"
                  (click)="irAPagina(pagina)"
                >
                  {{ pagina }}
                </button>
              </li>
            }
            <li class="page-item" [class.disabled]="paginaActual() === totalPaginas()">
              <button
                type="button"
                class="page-link"
                (click)="irAPagina(paginaActual() + 1)"
              >
                Siguiente
              </button>
            </li>
          </ul>
        </nav>
      }
    </div>
  </div>
</div>

<!-- Modal de detalle y edición de usuario (ADMIN) -->
@if (mostrarModalDetalle() && usuarioSeleccionado(); as detalle) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <div>
            <h2 class="modal-title h5 fw-bold mb-0">Detalle de usuario</h2>
            <p class="text-secondary small mb-0">
              ID #{{ detalle.id }} · Alta: {{ detalle.fechaAlta | date: 'dd/MM/yyyy' }}
            </p>
          </div>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            [disabled]="guardandoUsuario()"
            (click)="cerrarModalDetalle()"
          ></button>
        </div>

        <form [formGroup]="usuarioEditForm" (ngSubmit)="guardarCambiosUsuario()">
          <div class="modal-body pt-3">
            @if (errorEdicion()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorEdicion() }}
              </div>
            }

            <div class="mb-3">
              <label for="editNombre" class="form-label small fw-semibold">Nombre</label>
              <input
                id="editNombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="usuarioEditForm.controls.nombre.touched && usuarioEditForm.controls.nombre.invalid"
              />
              @if (usuarioEditForm.controls.nombre.touched && usuarioEditForm.controls.nombre.errors?.['required']) {
                <div class="invalid-feedback">El nombre es obligatorio.</div>
              }
            </div>

            <div class="mb-3">
              <label for="editEmail" class="form-label small fw-semibold">Correo electrónico</label>
              <input
                id="editEmail"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.invalid"
              />
              @if (usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.errors?.['required']) {
                <div class="invalid-feedback">El correo electrónico es obligatorio.</div>
              } @else if (usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.errors?.['email']) {
                <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
              }
            </div>

            <div class="row g-3">
              <div class="col-md-6">
                <label for="editRol" class="form-label small fw-semibold">Rol</label>
                <select id="editRol" class="form-select" formControlName="rol">
                  <option value="USER">Opositor (USER)</option>
                  <option value="ADMIN">Tutor (ADMIN)</option>
                </select>
              </div>

              <div class="col-md-6 d-flex align-items-end">
                <div class="form-check form-switch mb-2">
                  <input
                    id="editActivo"
                    class="form-check-input"
                    type="checkbox"
                    role="switch"
                    formControlName="activo"
                  />
                  <label class="form-check-label small fw-semibold" for="editActivo">
                    {{ usuarioEditForm.controls.activo.value ? 'Usuario activo' : 'Usuario inactivo' }}
                  </label>
                </div>
              </div>
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              [disabled]="guardandoUsuario()"
              (click)="cerrarModalDetalle()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary btn-sm"
              [disabled]="guardandoUsuario()"
            >
              @if (guardandoUsuario()) {
                Guardando...
              } @else {
                Guardar cambios
              }
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

El cambiar contraseña no debe estar en este modal, eso es en el trabajo de ayer.

Entendido, en el modal de detalle y edición de usuario (usuario-page.html / usuario-page.ts) y en el de editar mis datos (usuario-perfil-page.html / usuario-perfil-page.ts) que acabamos de crear no hemos incluido ningún campo ni botón de cambiar contraseña:

    usuario-page.html (ADMIN): el modal solo edita nombre, email, rol y activo.

    usuario-perfil-page.html (USER): el modal de Editar mis datos solo edita nombre y email; el botón Cambiar contraseña sigue en su propio modal independiente <app-cambiar-password />, tal como lo dejaste implementado
    .

(Si en algún punto de tu vista se ha colado el <app-cambiar-password /> dentro del modal de edición o quieres quitar también el bloque de contraseña de la página de perfil, pásame ese fragmento y te lo dejo limpio).

El estilo del perfil ha desaparecido por completo

Por la captura y el código de tu proyecto, el estilo del bloque inferior del perfil en navbar.html se ha roto porque al envolverlo en un enlace <a routerLink="/perfil">, el botón de cerrar sesión, el avatar y el texto han perdido la alineación flexbox horizontal (d-flex align-items-center gap-3) y las clases de tu CSS (avatar-sm, x-small, min-w-0, flex-grow-1)
.

Para solucionarlo sin perder el estilo original ni hacer que el botón de cerrar sesión navegue a /perfil, el truco es dejar el contenedor <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white"> como caja exterior y convertir solo el avatar y el texto en el <a routerLink="/perfil">
.
1. Reemplaza el bloque inferior del perfil en navbar.html
HTML

<!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
<div class="pt-3">
  <a
    href="javascript:void(0)"
    class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
  >
    Centro de ayuda
  </a>

  <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
    <a
      routerLink="/perfil"
      class="d-flex align-items-center gap-3 flex-grow-1 min-w-0 text-decoration-none"
    >
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        {{ iniciales() }}
      </div>
      <div class="min-w-0">
        <div class="fw-semibold text-dark small text-truncate">
          {{ usuarioActivo()?.nombre ?? 'Usuario' }}
        </div>
        <div class="text-secondary x-small text-truncate">
          {{ usuarioActivo()?.rol === 'ADMIN' ? 'Administradora' : 'Opositor' }}
        </div>
      </div>
    </a>

    <button
      type="button"
      class="btn btn-sm btn-link text-secondary p-1 logout-btn flex-shrink-0"
      (click)="cerrarSesion()"
      title="Cerrar sesión"
      aria-label="Cerrar sesión"
    >
      <svg
        width="18"
        height="18"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="1.8"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
        <polyline points="16 17 21 12 16 7" />
        <line x1="21" x2="9" y1="12" y2="12" />
      </svg>
    </button>
  </div>
</div>
```[cite: 1, 4]

### 2. Asegúrate de tener estas clases en `navbar.css`

Comprueba que tu `navbar.css` conserve las clases del avatar y el texto pequeño (si se borraron, vuelve a pegarlas):

```css
.avatar-sm {
  width: 36px;
  height: 36px;
  font-size: 0.8rem;
}

.x-small {
  font-size: 0.75rem;
}

.logout-btn:hover {
  color: #dc3545 !important;
}
```[cite: 2]

Con esto recuperas exactamente la caja redondeada blanca con el avatar circular azul a la izquierda, el nombre y rol truncados en el centro (que ahora abren `/perfil`), y el icono de cerrar sesión alineado a la derecha[cite: 1, 4].

@if (exitoPerfil()) {

<div class="alert alert-success py-2 small mb-3" role="alert">

{{ exitoPerfil() }}

</div>

}


<div class="row g-3">

<div class="col-md-6">

<label class="text-secondary small">Nombre</label>

<div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>

</div>

<div class="col-md-6">

<label class="text-secondary small">Correo electrónico</label>

<div class="fw-semibold text-dark">{{ usuario()?.email }}</div>

</div>

<div class="col-12">

<button type="button" class="btn btn-sm btn-outline-primary rounded-3" (click)="abrirModalEditar()">

Editar datos

</button>

</div>

<div class="col-12">

<label class="text-secondary small">Contraseña</label>

<div class="d-flex align-items-center justify-content-between gap-3 flex-wrap">

<div class="fw-semibold text-dark font-monospace">

{{ passwordEnmascarada() }}

</div>

<button type="button" class="btn btn-sm btn-outline-primary rounded-3" (click)="abrirModalPassword()">

Cambiar

</button>

</div>

</div>

</div>


<!-- Modal para editar datos del usuario logueado -->

@if (mostrarModalEditar()) {

<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">

<div class="modal-dialog modal-dialog-centered">

<div class="modal-content rounded-4 border-0 shadow">

<div class="modal-header border-bottom-0 pb-0">

<h2 class="modal-title h5 fw-bold">Editar mis datos</h2>

<button type="button" class="btn-close" aria-label="Cerrar" [disabled]="guardandoPerfil()"

(click)="cerrarModalEditar()"></button>

</div>


<form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">

<div class="modal-body pt-3">

@if (errorPerfil()) {

<div class="alert alert-danger py-2 small" role="alert">

{{ errorPerfil() }}

</div>

}


<div class="mb-3">

<label for="perfilNombre" class="form-label small fw-semibold">Nombre</label>

<input id="perfilNombre" type="text" class="form-control" formControlName="nombre"

[class.is-invalid]="perfilForm.controls.nombre.touched && perfilForm.controls.nombre.invalid" />

@if (perfilForm.controls.nombre.touched && perfilForm.controls.nombre.errors?.['required']) {

<div class="invalid-feedback">El nombre es obligatorio.</div>

}

</div>


<div class="mb-2">

<label for="perfilEmail" class="form-label small fw-semibold">Correo electrónico</label>

<input id="perfilEmail" type="email" class="form-control" formControlName="email"

[class.is-invalid]="perfilForm.controls.email.touched && perfilForm.controls.email.invalid" />

@if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['required']) {

<div class="invalid-feedback">El correo electrónico es obligatorio.</div>

} @else if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['email']) {

<div class="invalid-feedback">Introduce un correo electrónico válido.</div>

}

</div>

</div>


<div class="modal-footer border-top-0 pt-0">

<button type="button" class="btn btn-outline-secondary btn-sm" [disabled]="guardandoPerfil()"

(click)="cerrarModalEditar()">

Cancelar

</button>

<button type="submit" class="btn btn-primary btn-sm" [disabled]="guardandoPerfil()">

@if (guardandoPerfil()) {

Guardando...

} @else {

Guardar cambios

}

</button>

</div>

</form>

</div>

</div>

</div>

}

Ese bloque HTML que has pegado es solo el contenido interior de la pestaña "Datos" de usuario-perfil-page.html. Si reemplazaste todo el archivo por ese fragmento, se ha borrado la estructura completa de la página de perfil:

    El contenedor exterior (container-fluid, py-4, etc.).

    La cabecera con el nombre del usuario, el avatar/rol y las pestañas (ESTADISTICAS y DATOS).

    La tarjeta (card border-0 shadow-sm rounded-4) que envuelve los datos.

    El modal de cambiar contraseña (<app-cambiar-password />) al final del archivo.

Aquí tienes usuario-perfil-page.html completo, recuperando el diseño de tarjetas y pestañas de tu proyecto e integrando dentro de la pestaña Datos tanto el botón Editar datos con su modal como tu botón Cambiar contraseña existente:
HTML

<div class="container-fluid py-4 px-3 px-md-4 bg-page-light min-vh-100">
  <!-- Cabecera del perfil -->
  <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 mb-4">
    <div>
      <h1 class="h4 fw-bold text-dark mb-1">Mi perfil</h1>
      <p class="text-secondary small mb-0">
        Consulta tus estadísticas de progreso y gestiona los datos de tu cuenta.
      </p>
    </div>
  </div>

  <!-- Pestañas -->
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
        Datos de la cuenta
      </button>
    </li>
  </ul>

  <!-- Contenido según pestaña activa -->
  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
  } @else {
    <div class="card border-0 shadow-sm rounded-4">
      <div class="card-body p-3 p-md-4">
        @if (exitoPerfil()) {
          <div class="alert alert-success py-2 small mb-3" role="alert">
            {{ exitoPerfil() }}
          </div>
        }

        <div class="row g-3">
          <div class="col-md-6">
            <label class="text-secondary small">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
          <div class="col-12">
            <button
              type="button"
              class="btn btn-sm btn-outline-primary rounded-3"
              (click)="abrirModalEditar()"
            >
              Editar datos
            </button>
          </div>
          <div class="col-12 pt-2 border-top">
            <label class="text-secondary small">Contraseña</label>
            <div class="d-flex align-items-center justify-content-between gap-3 flex-wrap">
              <div class="fw-semibold text-dark font-monospace">
                {{ passwordEnmascarada() }}
              </div>
              <button
                type="button"
                class="btn btn-sm btn-outline-primary rounded-3"
                (click)="abrirModalPassword()"
              >
                Cambiar
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  }
</div>

<!-- Modal para editar datos del usuario logueado -->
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
            [disabled]="guardandoPerfil()"
            (click)="cerrarModalEditar()"
          ></button>
        </div>

        <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
          <div class="modal-body pt-3">
            @if (errorPerfil()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorPerfil() }}
              </div>
            }

            <div class="mb-3">
              <label for="perfilNombre" class="form-label small fw-semibold">Nombre</label>
              <input
                id="perfilNombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="perfilForm.controls.nombre.touched && perfilForm.controls.nombre.invalid"
              />
              @if (perfilForm.controls.nombre.touched && perfilForm.controls.nombre.errors?.['required']) {
                <div class="invalid-feedback">El nombre es obligatorio.</div>
              }
            </div>

            <div class="mb-2">
              <label for="perfilEmail" class="form-label small fw-semibold">Correo electrónico</label>
              <input
                id="perfilEmail"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="perfilForm.controls.email.touched && perfilForm.controls.email.invalid"
              />
              @if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['required']) {
                <div class="invalid-feedback">El correo electrónico es obligatorio.</div>
              } @else if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['email']) {
                <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
              }
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              [disabled]="guardandoPerfil()"
              (click)="cerrarModalEditar()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary btn-sm"
              [disabled]="guardandoPerfil()"
            >
              @if (guardandoPerfil()) {
                Guardando...
              } @else {
                Guardar cambios
              }
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

<!-- Modal existente de cambiar contraseña -->
@if (mostrarModalPassword()) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <h2 class="modal-title h5 fw-bold">Cambiar contraseña</h2>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            (click)="cerrarModalPassword()"
          ></button>
        </div>
        <div class="modal-body pt-3">
          <app-cambiar-password />
        </div>
      </div>
    </div>
  </div>
}
```[cite: 4]

Con esto recuperas el diseño completo de la página de perfil, sus pestañas, la tarjeta con sombras y bordes redondeados, y los dos modales separados (uno para **Editar mis datos** y el tuyo para **Cambiar contraseña**).

rreglado. Ahora surge el problema de cambiar el email

El problema viene de cómo funciona tu autenticación JWT: en tu CustomUserDetailsService y JwtAccessTokenService guardas el email como subject / username del token
. Cuando el usuario cambia su correo en PUT /usuarios/me, el token que sigue guardado en el navegador continúa llevando el email antiguo, así que en la siguiente petición Spring Security ya no encuentra al usuario y devuelve 401/403 o 404.

Tienes dos formas muy limpias de resolverlo. Elige la que mejor te encaje:
Opción 1: Cerrar sesión tras cambiar el email (la más rápida y estándar)

Si el usuario cambia su correo electrónico, en Angular le muestras un aviso y cierras sesión para que vuelva a iniciar sesión con el nuevo email y obtenga un JWT fresco.

En usuario-perfil-page.ts, dentro de guardarPerfil():
TypeScript

private readonly authService = inject(AuthService);
private readonly router = inject(Router);

guardarPerfil(): void {
  if (this.perfilForm.invalid) {
    this.perfilForm.markAllAsTouched();
    return;
  }

  const emailAnterior = this.usuario()?.email;
  const payload = this.perfilForm.getRawValue();
  const cambioEmail =
    emailAnterior?.trim().toLowerCase() !== payload.email.trim().toLowerCase();

  this.guardandoPerfil.set(true);
  this.errorPerfil.set(null);
  this.exitoPerfil.set(null);

  this.usuarioService.updateMe(payload).subscribe({
    next: (usuarioActualizado) => {
      this.usuario.set(usuarioActualizado);
      this.guardandoPerfil.set(false);
      this.cerrarModalEditar();

      if (cambioEmail) {
        this.authService.logout(); // usa el nombre real de tu método de cierre de sesión
        this.router.navigate(['/login']);
      } else {
        this.exitoPerfil.set('Tu nombre se ha actualizado correctamente.');
      }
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

Opción 2: Devolver un nuevo JWT en PUT /usuarios/me (mejor experiencia de usuario)

Si prefieres que el usuario no tenga que volver a hacer login al cambiar su correo, el backend puede generar un nuevo token JWT con el email actualizado y devolverlo junto con el usuario:

    DTO de respuesta en Spring Boot:

Java

public record PerfilUpdateResponse(
        UsuarioResponse usuario,
        String token
) {}

    En UsuarioController.java:
    Inyectas tu JwtAccessTokenService
     y devuelves el token nuevo:

Java

@PutMapping("/usuarios/me")
public ResponseEntity<PerfilUpdateResponse> actualizarPerfil(
        Authentication authentication,
        @Valid @RequestBody PerfilUpdateRequest request) {
    UsuarioResponse actualizado =
            usuarioService.actualizarPerfil(authentication.getName(), request);
    String nuevoToken = jwtService.generateAccessToken(actualizado.email());
    return ResponseEntity.ok(new PerfilUpdateResponse(actualizado, nuevoToken));
}

(Ajusta el nombre del método de tu JwtAccessTokenService
 si recibe Usuario o UserDetails en lugar de String.)

    En Angular (usuario-perfil-page.ts):
    Al recibir res.token, sobrescribes el token en localStorage (donde lo lea tu jwtInterceptor
    ) y actualizas this.usuario.set(res.usuario).

¿Prefieres dejarlo con cierre de sesión automático (Opción 1) o emitir un nuevo token desde Spring Boot (Opción 2)? Si me pasas tu JwtAccessTokenService te ajusto la Opción 2 al milímetro.

No me encuentra jwtService

En tu proyecto la clase se llama JwtAccessTokenService (en com.salesianos.dam.oposiciones.seguridad.jwt), no JwtService
. Además, su método generateAccessToken(...) recibe un Authentication, no un String
.
1. Inyéctalo en UsuarioController.java

Usa el nombre real de la clase (con @RequiredArgsConstructor o en el constructor):
Java

private final JwtAccessTokenService jwtAccessTokenService;

2. Añade un método sobrecargado en JwtAccessTokenService.java

Como el método actual recibe Authentication
, añade este método en JwtAccessTokenService para generar el token directamente a partir de un email y su rol (o UserDetails):
Java

public String generateAccessToken(String email, String role) {
    return Jwts.builder()
            .header()
            .add("type", TOKEN_TYPE)
            .and()
            .subject(email)
            .claim("role", role)
            .issuedAt(new Date())
            .expiration(Date.from(Instant.now()
                    .plusSeconds(jwtLifeInMinutes * 60)))
            .signWith(secretKey)
            .compact();
}
```[cite: 1]

### 3. Úsalo en `PUT /usuarios/me`
```java
@PutMapping("/usuarios/me")
public ResponseEntity<PerfilUpdateResponse> actualizarPerfil(
        Authentication authentication,
        @Valid @RequestBody PerfilUpdateRequest request) {
    UsuarioResponse actualizado =
            usuarioService.actualizarPerfil(authentication.getName(), request);
    String role = authentication.getAuthorities().iterator().next().toString();
    String nuevoToken = jwtAccessTokenService.generateAccessToken(actualizado.email(), role);
    return ResponseEntity.ok(new PerfilUpdateResponse(actualizado, nuevoToken));
}
```[cite: 1]

Así mantienes exactamente el mismo formato de claims (`type`, `subject`, `role`, `issuedAt`, `expiration`) que ya usas en el login[cite: 1].

Dame solo archivos completos para copiar y pegar
PerfilUpdateResponse.java
Java

package com.salesianos.dam.oposiciones.dto;

public record PerfilUpdateResponse(
        UsuarioResponse usuario,
        String token
) {}

JwtAccessTokenService.java
Java

package com.salesianos.dam.oposiciones.seguridad.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtAccessTokenService {

    public static final String TOKEN_TYPE = "JWT";
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.duration}")
    private long jwtLifeInMinutes;

    private JwtParser jwtParser;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        jwtParser = Jwts.parser()
                .verifyWith(secretKey)
                .build();
    }

    public String generateAccessToken(Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next().toString();
        return generateAccessToken(authentication.getName(), role);
    }

    public String generateAccessToken(String email, String role) {
        return Jwts.builder()
                .header()
                .add("type", TOKEN_TYPE)
                .and()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now()
                        .plusSeconds(jwtLifeInMinutes * 60)))
                .signWith(secretKey)
                .compact();
    }

    public String getEmailFromToken(String token) {
        Claims claims = jwtParser.parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }

    public boolean validateAccessToken(String token) {
        try {
            jwtParser.parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}

UsuarioController.java
Java

package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.CambiarPasswordRequest;
import com.salesianos.dam.oposiciones.dto.PerfilUpdateRequest;
import com.salesianos.dam.oposiciones.dto.PerfilUpdateResponse;
import com.salesianos.dam.oposiciones.dto.UsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.UsuarioResponse;
import com.salesianos.dam.oposiciones.dto.UsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtAccessTokenService jwtAccessTokenService;

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> getAll(
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(usuarioService.findAll(activo));
    }

    @GetMapping("/usuarios/me")
    public ResponseEntity<UsuarioResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.findByEmail(authentication.getName()));
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> create(@Valid @RequestBody UsuarioCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.create(request));
    }

    @PutMapping("/usuarios/me")
    public ResponseEntity<PerfilUpdateResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody PerfilUpdateRequest request) {
        UsuarioResponse actualizado =
                usuarioService.actualizarPerfil(authentication.getName(), request);
        String role = authentication.getAuthorities().iterator().next().toString();
        String nuevoToken = jwtAccessTokenService.generateAccessToken(actualizado.email(), role);
        return ResponseEntity.ok(new PerfilUpdateResponse(actualizado, nuevoToken));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
    }

    @PatchMapping("/usuarios/me/password")
    public ResponseEntity<Void> cambiarPassword(
            Authentication authentication,
            @Valid @RequestBody CambiarPasswordRequest request) {
        usuarioService.cambiarPassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
}

usuario.ts
TypeScript

export type RolUsuario = 'USER' | 'ADMIN';

/**
 * Representa la entidad Usuario recibida desde la API (DTO de respuesta).
 */
export interface Usuario {
  id: number;
  nombre: string;
  email: string;
  rol: RolUsuario;
  activo: boolean;
  fechaAlta: string; // Serialización ISO-8601 de java.time.Instant
}

/**
 * Payload para el registro o creación de un nuevo Usuario.
 */
export interface UsuarioCreateRequest {
  nombre: string;
  email: string;
  password: string;
  rol?: RolUsuario;
  activo?: boolean;
}

/**
 * Payload para la actualización de datos básicos del usuario autenticado.
 */
export interface PerfilUpdateRequest {
  nombre: string;
  email: string;
}

/**
 * Respuesta al actualizar el perfil propio, incluyendo el nuevo JWT.
 */
export interface PerfilUpdateResponse {
  usuario: Usuario;
  token: string;
}

/**
 * Payload para la actualización de un Usuario existente por parte de ADMIN.
 */
export interface UsuarioUpdateRequest {
  nombre: string;
  email: string;
  rol: RolUsuario;
  activo: boolean;
}
```[cite: 2]

---

### `usuario.service.ts`
```typescript
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  PerfilUpdateRequest,
  PerfilUpdateResponse,
  Usuario,
  UsuarioCreateRequest,
  UsuarioUpdateRequest,
} from '../interfaces/usuario';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/usuarios`;

  getAll(soloActivos?: boolean): Observable<Usuario[]> {
    let params = new HttpParams();
    if (soloActivos !== undefined) {
      params = params.set('activo', soloActivos);
    }
    return this.http.get<Usuario[]>(this.apiUrl, { params });
  }

  getMe(): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.apiUrl}/me`);
  }

  getById(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.apiUrl}/${id}`);
  }

  create(payload: UsuarioCreateRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.apiUrl, payload);
  }

  updateMe(payload: PerfilUpdateRequest): Observable<PerfilUpdateResponse> {
    return this.http.put<PerfilUpdateResponse>(`${this.apiUrl}/me`, payload);
  }

  update(id: number, payload: UsuarioUpdateRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.apiUrl}/${id}`, payload);
  }

  toggleActivo(id: number, activo: boolean): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.apiUrl}/${id}/estado`, { activo });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
```[cite: 2]

---

### `usuario-perfil-page.ts`
```typescript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { Usuario } from '../../../interfaces/usuario';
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

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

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
  }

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
```[cite: 3]

Quiero que tegas en cuenta que en esta ama no tengo lo de cambiar contraseña
UsuarioController.java
Java

package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.PerfilUpdateRequest;
import com.salesianos.dam.oposiciones.dto.PerfilUpdateResponse;
import com.salesianos.dam.oposiciones.dto.UsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.UsuarioResponse;
import com.salesianos.dam.oposiciones.dto.UsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtAccessTokenService jwtAccessTokenService;

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> getAll(
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(usuarioService.findAll(activo));
    }

    @GetMapping("/usuarios/me")
    public ResponseEntity<UsuarioResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.findByEmail(authentication.getName()));
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> create(@Valid @RequestBody UsuarioCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.create(request));
    }

    @PutMapping("/usuarios/me")
    public ResponseEntity<PerfilUpdateResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody PerfilUpdateRequest request) {
        UsuarioResponse actualizado =
                usuarioService.actualizarPerfil(authentication.getName(), request);
        String role = authentication.getAuthorities().iterator().next().toString();
        String nuevoToken = jwtAccessTokenService.generateAccessToken(actualizado.email(), role);
        return ResponseEntity.ok(new PerfilUpdateResponse(actualizado, nuevoToken));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
    }
}

usuario-perfil-page.ts
TypeScript

import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { Usuario } from '../../../interfaces/usuario';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';

@Component({
  selector: 'app-usuario-perfil-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, PanelEstadisticasPage],
  templateUrl: './usuario-perfil-page.html',
})
export class UsuarioPerfilPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuario.set(u),
      error: (err) => console.error('Error al cargar el perfil:', err),
    });
  }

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
}

usuario-perfil-page.html
HTML

<div class="container-fluid py-4 px-3 px-md-4 bg-page-light min-vh-100">
  <!-- Cabecera del perfil -->
  <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 mb-4">
    <div>
      <h1 class="h4 fw-bold text-dark mb-1">Mi perfil</h1>
      <p class="text-secondary small mb-0">
        Consulta tus estadísticas de progreso y gestiona los datos de tu cuenta.
      </p>
    </div>
  </div>

  <!-- Pestañas -->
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
        Datos de la cuenta
      </button>
    </li>
  </ul>

  <!-- Contenido según pestaña activa -->
  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
  } @else {
    <div class="card border-0 shadow-sm rounded-4">
      <div class="card-body p-3 p-md-4">
        @if (exitoPerfil()) {
          <div class="alert alert-success py-2 small mb-3" role="alert">
            {{ exitoPerfil() }}
          </div>
        }

        <div class="row g-3">
          <div class="col-md-6">
            <label class="text-secondary small">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
          <div class="col-12">
            <button
              type="button"
              class="btn btn-sm btn-outline-primary rounded-3"
              (click)="abrirModalEditar()"
            >
              Editar datos
            </button>
          </div>
        </div>
      </div>
    </div>
  }
</div>

<!-- Modal para editar datos del usuario logueado -->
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
            [disabled]="guardandoPerfil()"
            (click)="cerrarModalEditar()"
          ></button>
        </div>

        <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
          <div class="modal-body pt-3">
            @if (errorPerfil()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorPerfil() }}
              </div>
            }

            <div class="mb-3">
              <label for="perfilNombre" class="form-label small fw-semibold">Nombre</label>
              <input
                id="perfilNombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="perfilForm.controls.nombre.touched && perfilForm.controls.nombre.invalid"
              />
              @if (perfilForm.controls.nombre.touched && perfilForm.controls.nombre.errors?.['required']) {
                <div class="invalid-feedback">El nombre es obligatorio.</div>
              }
            </div>

            <div class="mb-2">
              <label for="perfilEmail" class="form-label small fw-semibold">Correo electrónico</label>
              <input
                id="perfilEmail"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="perfilForm.controls.email.touched && perfilForm.controls.email.invalid"
              />
              @if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['required']) {
                <div class="invalid-feedback">El correo electrónico es obligatorio.</div>
              } @else if (perfilForm.controls.email.touched && perfilForm.controls.email.errors?.['email']) {
                <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
              }
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              [disabled]="guardandoPerfil()"
              (click)="cerrarModalEditar()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary btn-sm"
              [disabled]="guardandoPerfil()"
            >
              @if (guardandoPerfil()) {
                Guardando...
              } @else {
                Guardar cambios
              }
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

package com.salesianos.dam.oposiciones.service;


import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;

import com.salesianos.dam.oposiciones.dto.usuario.RegisterRequest;

import com.salesianos.dam.oposiciones.dto.usuario.UsuarioResponse;

import com.salesianos.dam.oposiciones.dto.usuario.UsuarioUpdateRequest;

import com.salesianos.dam.oposiciones.model.Rol;

import com.salesianos.dam.oposiciones.model.Usuario;

import com.salesianos.dam.oposiciones.repo.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;


import java.util.List;


@Service

@RequiredArgsConstructor

public class UsuarioService {


private final UsuarioRepository usuarioRepository;

private final PasswordEncoder passwordEncoder;


@Transactional

public UsuarioResponse registrar(RegisterRequest request) {

String emailNormalizado = request.email().trim().toLowerCase();


if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {

throw new ResponseStatusException(

HttpStatus.CONFLICT,

"Ya existe un usuario registrado con el email '" + emailNormalizado + "'"

);

}


Usuario nuevoUsuario = Usuario.builder()

.nombre(request.nombre().trim())

.email(emailNormalizado)

.password(passwordEncoder.encode(request.password()))

.rol(Rol.USER)

.activo(true)

.build();


Usuario guardado = usuarioRepository.save(nuevoUsuario);

return UsuarioResponse.fromEntity(guardado);

}


@Transactional(readOnly = true)

public List<UsuarioResponse> listar(Boolean activo) {

List<Usuario> usuarios = (activo != null)

? usuarioRepository.findByActivoOrderByNombreAsc(activo)

: usuarioRepository.findAllByOrderByNombreAsc();


return usuarios.stream()

.map(UsuarioResponse::fromEntity)

.toList();

}


@Transactional(readOnly = true)

public UsuarioResponse buscarPorId(Long id) {

return usuarioRepository.findById(id)

.map(UsuarioResponse::fromEntity)

.orElseThrow(() -> new ResponseStatusException(

HttpStatus.NOT_FOUND,

"No se ha encontrado ningún usuario con el id " + id

));

}


@Transactional(readOnly = true)

public UsuarioResponse buscarPorEmail(String email) {

return usuarioRepository.findByEmail(email)

.map(UsuarioResponse::fromEntity)

.orElseThrow(() -> new ResponseStatusException(

HttpStatus.NOT_FOUND,

"No se ha encontrado el usuario autenticado: " + email

));

}


@Transactional

public UsuarioResponse actualizarPerfil(String emailAutenticado, PerfilUpdateRequest request) {

Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)

.orElseThrow(() -> new ResponseStatusException(

HttpStatus.NOT_FOUND,

"Usuario no encontrado"

));


String emailNormalizado = validarYNormalizarEmail(request.email(), usuario.getId());


usuario.setNombre(request.nombre().trim());

usuario.setEmail(emailNormalizado);


return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));

}


@Transactional

public UsuarioResponse actualizarUsuario(Long id, UsuarioUpdateRequest request) {

Usuario usuario = usuarioRepository.findById(id)

.orElseThrow(() -> new ResponseStatusException(

HttpStatus.NOT_FOUND,

"No se ha encontrado ningún usuario con el id " + id

));


String emailNormalizado = validarYNormalizarEmail(request.email(), id);


usuario.setNombre(request.nombre().trim());

usuario.setEmail(emailNormalizado);

usuario.setRol(request.rol());

usuario.setActivo(request.activo());


return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));

}


private String validarYNormalizarEmail(String email, Long idActual) {

String emailNormalizado = email.trim().toLowerCase();

if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, idActual)) {

throw new ResponseStatusException(

HttpStatus.CONFLICT,

"Ya existe otro usuario registrado con el email '" + emailNormalizado + "'"

);

}

return emailNormalizado;

}

}

Tu UsuarioService está correcto y listo para funcionar tal como lo has pegado:

    Normaliza el email (trim().toLowerCase()) tanto al registrar como al actualizar.

    Evita falsos conflictos de email duplicado mediante existsByEmailIgnoreCaseAndIdNot(emailNormalizado, idActual) al editar el perfil propio o un usuario desde ADMIN.

    Mantiene rol y activo protegidos en actualizarPerfil(...) para que un usuario estándar no pueda modificarlos, y sí permite editarlos en actualizarUsuario(...).

    Lanza ResponseStatusException con los códigos HTTP adecuados (404 NOT_FOUND y 409 CONFLICT) y no incluye ningún método de cambiar contraseña.

Solo verifica un detalle menor para que sea 100% consistente con el resto de la clase: en buscarPorEmail(String email) estás usando usuarioRepository.findByEmail(email), mientras que en actualizarPerfil(...) usas usuarioRepository.findByEmailIgnoreCase(emailAutenticado). Mientras los emails se guarden siempre en minúsculas y normalizados, ambos funcionarán bien, aunque usar findByEmailIgnoreCase en los dos sitios te protege frente a cualquier dato insertado en mayúsculas desde el DataSeed o H2.

Si quieres, pégame el siguiente archivo que necesites revisar o ajustar (UsuarioController, SecurityConfig, etc.).

en el controller varios metodos como findbyid, findbyemail, o findall no se encuentran

En tu UsuarioService los métodos están en español (listar, buscarPorEmail, buscarPorId, registrar), pero en el UsuarioController que te pasé se estaban llamando en inglés (findAll, findByEmail, findById, create). Además, tus DTOs están en el paquete com.salesianos.dam.oposiciones.dto.usuario.

Aquí tienes tu UsuarioController.java completo y corregido para que coincida exactamente con tu UsuarioService:
Java

package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;
import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateResponse;
import com.salesianos.dam.oposiciones.dto.usuario.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioResponse;
import com.salesianos.dam.oposiciones.dto.usuario.UsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtAccessTokenService jwtAccessTokenService;

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> getAll(
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(usuarioService.listar(activo));
    }

    @GetMapping("/usuarios/me")
    public ResponseEntity<UsuarioResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.buscarPorEmail(authentication.getName()));
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> create(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.registrar(request));
    }

    @PutMapping("/usuarios/me")
    public ResponseEntity<PerfilUpdateResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody PerfilUpdateRequest request) {
        UsuarioResponse actualizado =
                usuarioService.actualizarPerfil(authentication.getName(), request);
        String role = authentication.getAuthorities().iterator().next().toString();
        String nuevoToken = jwtAccessTokenService.generateAccessToken(actualizado.email(), role);
        return ResponseEntity.ok(new PerfilUpdateResponse(actualizado, nuevoToken));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
    }
}

Asegúrate de que PerfilUpdateResponse.java también esté en el mismo paquete que tus otros DTOs de usuario (package com.salesianos.dam.oposiciones.dto.usuario;). Si lo dejaste en dto sin .usuario, cambia su línea de package o el import en el controller.

Error: Property 'token' does not exist on type 'Usuario'.

Ese error ocurre porque en tu usuario.service.ts, el método updateMe(...) todavía está tipado para devolver Observable<Usuario> en lugar de Observable<PerfilUpdateResponse>.

Cambia el tipo de retorno en usuario.service.ts (y asegúrate de haber añadido PerfilUpdateResponse en usuario.ts):
TypeScript

// src/app/interfaces/usuario.ts
export interface PerfilUpdateResponse {
  usuario: Usuario;
  token: string;
}

TypeScript

// src/app/services/usuario.service.ts
import {
  PerfilUpdateRequest,
  PerfilUpdateResponse,
  Usuario,
  UsuarioCreateRequest,
  UsuarioUpdateRequest,
} from '../interfaces/usuario';

updateMe(payload: PerfilUpdateRequest): Observable<PerfilUpdateResponse> {
  return this.http.put<PerfilUpdateResponse>(`${this.apiUrl}/me`, payload);
}

Con ese cambio, res en usuario-perfil-page.ts ya tendrá res.token y res.usuario, y el error desaparecerá.

java: cannot find symbol

symbol: method validateToken(java.lang.String)

location: variable jwtAccessTokenService of type com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService

Ese error ocurre porque en el JwtAccessTokenService.java que te pasé el método se llamaba validateAccessToken(String token), pero en tu JwtAuthenticationFilter lo estás llamando como validateToken(token)
.

(Además, en tu proyecto el método para extraer el usuario se llama getUsernameFromToken, no getEmailFromToken, y la propiedad de duración en application-dev.properties es jwt.access.duration, no jwt.duration
).

Sustituye tu JwtAccessTokenService.java completo por este, que respeta exactamente los nombres de tu filtro y tu application-dev.properties:
Java

package com.salesianos.dam.oposiciones.seguridad.jwt;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Log
@Service
public class JwtAccessTokenService {

    public static final String TOKEN_TYPE = "JWT";
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access.duration}")
    private Long jwtLifeInMinutes;

    private JwtParser jwtParser;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());

        jwtParser = Jwts.parser()
                .verifyWith(secretKey)
                .build();

        log.info("Duración: %d".formatted(jwtLifeInMinutes * 60));
    }

    public String generateAccessToken(Authentication authentication) {
        UserDetails user = (UserDetails) authentication.getPrincipal();
        String username = user.getUsername();
        String role = user.getAuthorities().iterator().next().getAuthority();

        return generateAccessToken(username, role);
    }

    public String generateAccessToken(String email, String role) {
        return Jwts.builder()
                .header()
                .add("type", TOKEN_TYPE)
                .and()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now()
                        .plusSeconds(jwtLifeInMinutes * 60)))
                .signWith(secretKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            jwtParser.parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            System.err.println(ex.getMessage());
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            return jwtParser.parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (JwtException ex) {
            System.err.println(ex.getMessage());
            throw ex;
        }
    }
}
```[cite: 1]

Ahora se debe incluir lafuncionalidad en la vista de la lista de usuarios como administrador, con un boton de cambiar datos

Aquí tienes usuario-page.ts y usuario-page.html completos, con el botón Cambiar datos en la tabla (visible para ADMIN) y el modal de edición conectado a PUT /usuarios/{id}, manteniendo tus KPIs dinámicos, filtros, paginación y estados de carga/error
.
usuario-page.ts
TypeScript

import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { RolUsuario, Usuario } from '../../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Opositora' | 'Tutor';
  estadoEtiqueta: 'Activa' | 'Activo' | 'Pendiente';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);

  // Estado de carga y error
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  // Usuario autenticado para comprobar rol ADMIN
  readonly esAdmin = signal<boolean>(false);

  // Listado de usuarios desde el backend
  readonly usuarios = signal<UsuarioVista[]>([]);

  // Filtros reactivos con Signals
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 6;

  // Estado del modal de edición (ADMIN)
  readonly mostrarModalEditar = signal<boolean>(false);
  readonly usuarioSeleccionado = signal<UsuarioVista | null>(null);
  readonly guardandoUsuario = signal<boolean>(false);
  readonly errorEdicion = signal<string | null>(null);
  readonly exitoEdicion = signal<string | null>(null);

  readonly usuarioEditForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    rol: ['USER' as RolUsuario, [Validators.required]],
    activo: [true, [Validators.required]],
  });

  // KPIs dinámicos
  readonly totalActivos = computed(
    () => this.usuarios().filter((u) => u.activo).length
  );
  readonly totalInactivos = computed(
    () => this.usuarios().filter((u) => !u.activo).length
  );
  readonly totalTutores = computed(
    () => this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );

  // Filtrado dinámico combinado
  readonly usuariosFiltrados = computed(() => {
    const termino = this.busqueda().toLowerCase().trim();
    const rol = this.rolSeleccionado();
    const estado = this.estadoSeleccionado();

    return this.usuarios().filter((u) => {
      const coincideTexto =
        !termino ||
        u.nombre.toLowerCase().includes(termino) ||
        u.email.toLowerCase().includes(termino);

      const coincideRol =
        rol === 'TODOS' ||
        (rol === 'TUTOR' && u.rol === 'ADMIN') ||
        (rol === 'OPOSITOR' && u.rol === 'USER');

      const coincideEstado =
        estado === 'TODOS' ||
        (estado === 'ACTIVO' && u.activo) ||
        (estado === 'PENDIENTE' && !u.activo);

      return coincideTexto && coincideRol && coincideEstado;
    });
  });

  // Usuarios visibles en la página actual
  readonly usuariosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;
    return this.usuariosFiltrados().slice(inicio, inicio + this.itemsPorPagina);
  });

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.usuariosFiltrados().length / this.itemsPorPagina))
  );

  readonly paginasArray = computed(() =>
    Array.from({ length: this.totalPaginas() }, (_, i) => i + 1)
  );

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.esAdmin.set(u.rol === 'ADMIN'),
      error: () => this.esAdmin.set(false),
    });
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (lista) => {
        this.usuarios.set(lista.map((u) => this.mapearAUsuarioVista(u)));
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error al cargar usuarios:', err);
        this.error.set('No se pudieron cargar los usuarios. Inténtalo de nuevo.');
        this.cargando.set(false);
      },
    });
  }

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  cambiarFiltroRol(rol: string): void {
    this.rolSeleccionado.set(rol);
    this.paginaActual.set(1);
  }

  cambiarFiltroEstado(estado: string): void {
    this.estadoSeleccionado.set(estado);
    this.paginaActual.set(1);
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  abrirModalEditar(usuario: UsuarioVista): void {
    this.usuarioSeleccionado.set(usuario);
    this.errorEdicion.set(null);
    this.exitoEdicion.set(null);
    this.usuarioEditForm.reset({
      nombre: usuario.nombre,
      email: usuario.email,
      rol: usuario.rol,
      activo: usuario.activo,
    });
    this.mostrarModalEditar.set(true);
  }

  cerrarModalEditar(): void {
    this.mostrarModalEditar.set(false);
    this.usuarioSeleccionado.set(null);
    this.errorEdicion.set(null);
  }

  guardarCambiosUsuario(): void {
    const actual = this.usuarioSeleccionado();
    if (!actual || this.usuarioEditForm.invalid) {
      this.usuarioEditForm.markAllAsTouched();
      return;
    }

    this.guardandoUsuario.set(true);
    this.errorEdicion.set(null);
    this.exitoEdicion.set(null);

    const payload = this.usuarioEditForm.getRawValue();

    this.usuarioService.update(actual.id, payload).subscribe({
      next: (actualizado) => {
        this.usuarios.update((lista) =>
          lista.map((u) =>
            u.id === actualizado.id ? this.mapearAUsuarioVista(actualizado) : u
          )
        );
        this.guardandoUsuario.set(false);
        this.exitoEdicion.set('Los datos del usuario se han actualizado correctamente.');
        this.cerrarModalEditar();
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoUsuario.set(false);
        if (err.status === 409) {
          this.errorEdicion.set(
            err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.'
          );
        } else {
          this.errorEdicion.set(
            'No se pudo actualizar el usuario. Inténtalo de nuevo.'
          );
        }
      },
    });
  }

  private mapearAUsuarioVista(u: Usuario): UsuarioVista {
    const partes = u.nombre.trim().split(/\s+/);
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    return {
      ...u,
      iniciales,
      ultimoAcceso: u.fechaAlta
        ? `Alta: ${new Date(u.fechaAlta).toLocaleDateString('es-ES')}`
        : '—',
      convocatoria: 'General',
      rolEtiqueta: u.rol === 'ADMIN' ? 'Tutor' : 'Opositor',
      estadoEtiqueta: u.activo ? 'Activo' : 'Pendiente',
      avatarBgClass: u.rol === 'ADMIN' ? 'bg-success-subtle' : 'bg-primary-subtle',
      avatarTextClass: u.rol === 'ADMIN' ? 'text-success' : 'text-primary',
      rolBadgeClass:
        u.rol === 'ADMIN' ? 'badge-tutor' : 'bg-body-secondary text-secondary',
      estadoBadgeClass: u.activo
        ? 'bg-success-subtle text-success'
        : 'bg-warning-subtle text-warning-emphasis',
    };
  }
}

usuario-page.html
HTML

<div class="container-fluid py-4 px-3 px-md-4 bg-page-light min-vh-100">
  <!-- Cabecera -->
  <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 mb-4">
    <div>
      <h1 class="h4 fw-bold text-dark mb-1">Gestión de usuarios</h1>
      <p class="text-secondary small mb-0">
        Consulta, filtra y edita los perfiles de opositores y tutores de la plataforma.
      </p>
    </div>
  </div>

  @if (exitoEdicion()) {
    <div class="alert alert-success py-2 small mb-4" role="alert">
      {{ exitoEdicion() }}
    </div>
  }

  <!-- Tarjetas KPI dinámicas -->
  <div class="row g-3 mb-4">
    <div class="col-12 col-sm-4">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body p-3 p-md-4">
          <div class="text-secondary small mb-1">Usuarios activos</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalActivos() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-sm-4">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body p-3 p-md-4">
          <div class="text-secondary small mb-1">Usuarios inactivos</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalInactivos() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-sm-4">
      <div class="card border-0 shadow-sm rounded-4 h-100">
        <div class="card-body p-3 p-md-4">
          <div class="text-secondary small mb-1">Tutores</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalTutores() }}</div>
        </div>
      </div>
    </div>
  </div>

  <!-- Tarjeta principal con filtros y tabla -->
  <div class="card border-0 shadow-sm rounded-4">
    <div class="card-body p-3 p-md-4">
      <!-- Barra de filtros -->
      <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 mb-4">
        <div class="w-100 search-filter-box">
          <input
            type="text"
            class="form-control form-control-sm rounded-3"
            placeholder="Buscar por nombre o correo..."
            [ngModel]="busqueda()"
            (ngModelChange)="actualizarBusqueda($event)"
          />
        </div>

        <div class="d-flex flex-wrap gap-2">
          <select
            class="form-select form-select-sm rounded-3 ps-3 pe-5 w-auto"
            [ngModel]="rolSeleccionado()"
            (ngModelChange)="cambiarFiltroRol($event)"
          >
            <option value="TODOS">Todos los roles</option>
            <option value="OPOSITOR">Opositores</option>
            <option value="TUTOR">Tutores</option>
          </select>

          <select
            class="form-select form-select-sm rounded-3 ps-3 pe-5 w-auto"
            [ngModel]="estadoSeleccionado()"
            (ngModelChange)="cambiarFiltroEstado($event)"
          >
            <option value="TODOS">Estado: todos</option>
            <option value="ACTIVO">Activos</option>
            <option value="PENDIENTE">Inactivos</option>
          </select>
        </div>
      </div>

      <!-- Tabla con estados -->
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0 tabla-fija">
          <thead class="table-light">
            <tr>
              <th class="small fw-semibold text-secondary py-3 ps-3 col-usuario">Usuario</th>
              <th class="small fw-semibold text-secondary py-3 col-correo">Correo</th>
              <th class="small fw-semibold text-secondary py-3 col-convocatoria">Convocatoria</th>
              <th class="small fw-semibold text-secondary py-3 col-rol">Rol</th>
              <th class="small fw-semibold text-secondary py-3 col-estado">Estado</th>
              @if (esAdmin()) {
                <th class="small fw-semibold text-secondary py-3 pe-3 text-end">Acciones</th>
              }
            </tr>
          </thead>
          <tbody>
            @if (cargando()) {
              <tr>
                <td [attr.colspan]="esAdmin() ? 6 : 5" class="text-center py-5 text-secondary small">
                  <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
                  Cargando usuarios...
                </td>
              </tr>
            } @else if (error()) {
              <tr>
                <td [attr.colspan]="esAdmin() ? 6 : 5" class="text-center py-5">
                  <div class="text-danger small mb-2">{{ error() }}</div>
                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger rounded-3"
                    (click)="cargarUsuarios()"
                  >
                    Reintentar
                  </button>
                </td>
              </tr>
            } @else {
              @for (usuario of usuariosPaginados(); track usuario.id) {
                <tr>
                  <td class="py-3 ps-3">
                    <div class="d-flex align-items-center gap-3">
                      <div
                        class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                        [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]"
                      >
                        {{ usuario.iniciales }}
                      </div>
                      <div class="min-w-0">
                        <div class="fw-semibold text-dark small text-truncate">{{ usuario.nombre }}</div>
                        <div class="x-small text-muted text-truncate">{{ usuario.ultimoAcceso }}</div>
                      </div>
                    </div>
                  </td>
                  <td class="py-3 text-secondary small text-truncate">{{ usuario.email }}</td>
                  <td class="py-3 fw-semibold text-dark small text-truncate">{{ usuario.convocatoria }}</td>
                  <td class="py-3">
                    <span class="badge rounded-pill fw-medium px-3 py-2" [ngClass]="usuario.rolBadgeClass">
                      {{ usuario.rolEtiqueta }}
                    </span>
                  </td>
                  <td class="py-3">
                    <span class="badge rounded-pill fw-medium px-3 py-2" [ngClass]="usuario.estadoBadgeClass">
                      {{ usuario.estadoEtiqueta }}
                    </span>
                  </td>
                  @if (esAdmin()) {
                    <td class="py-3 pe-3 text-end">
                      <button
                        type="button"
                        class="btn btn-sm btn-outline-primary rounded-3"
                        (click)="abrirModalEditar(usuario)"
                      >
                        Cambiar datos
                      </button>
                    </td>
                  }
                </tr>
              } @empty {
                <tr>
                  <td [attr.colspan]="esAdmin() ? 6 : 5" class="text-center py-5 text-secondary small">
                    No se encontraron usuarios que coincidan con los filtros aplicados.
                  </td>
                </tr>
              }
            }
          </tbody>
        </table>
      </div>

      <!-- Paginación -->
      @if (!cargando() && !error() && totalPaginas() > 1) {
        <nav class="d-flex justify-content-between align-items-center pt-3 mt-2 border-top" aria-label="Paginación de usuarios">
          <span class="small text-secondary">
            Página {{ paginaActual() }} de {{ totalPaginas() }}
          </span>
          <ul class="pagination pagination-sm mb-0">
            <li class="page-item" [class.disabled]="paginaActual() === 1">
              <button
                type="button"
                class="page-link"
                (click)="irAPagina(paginaActual() - 1)"
              >
                Anterior
              </button>
            </li>
            @for (pagina of paginasArray(); track pagina) {
              <li class="page-item" [class.active]="pagina === paginaActual()">
                <button
                  type="button"
                  class="page-link"
                  (click)="irAPagina(pagina)"
                >
                  {{ pagina }}
                </button>
              </li>
            }
            <li class="page-item" [class.disabled]="paginaActual() === totalPaginas()">
              <button
                type="button"
                class="page-link"
                (click)="irAPagina(paginaActual() + 1)"
              >
                Siguiente
              </button>
            </li>
          </ul>
        </nav>
      }
    </div>
  </div>
</div>

<!-- Modal para cambiar datos de usuario (ADMIN) -->
@if (mostrarModalEditar() && usuarioSeleccionado(); as detalle) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <div>
            <h2 class="modal-title h5 fw-bold mb-0">Cambiar datos del usuario</h2>
            <p class="text-secondary small mb-0">
              ID #{{ detalle.id }} · Alta: {{ detalle.fechaAlta | date: 'dd/MM/yyyy' }}
            </p>
          </div>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            [disabled]="guardandoUsuario()"
            (click)="cerrarModalEditar()"
          ></button>
        </div>

        <form [formGroup]="usuarioEditForm" (ngSubmit)="guardarCambiosUsuario()">
          <div class="modal-body pt-3">
            @if (errorEdicion()) {
              <div class="alert alert-danger py-2 small" role="alert">
                {{ errorEdicion() }}
              </div>
            }

            <div class="mb-3">
              <label for="editNombre" class="form-label small fw-semibold">Nombre</label>
              <input
                id="editNombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="usuarioEditForm.controls.nombre.touched && usuarioEditForm.controls.nombre.invalid"
              />
              @if (usuarioEditForm.controls.nombre.touched && usuarioEditForm.controls.nombre.errors?.['required']) {
                <div class="invalid-feedback">El nombre es obligatorio.</div>
              }
            </div>

            <div class="mb-3">
              <label for="editEmail" class="form-label small fw-semibold">Correo electrónico</label>
              <input
                id="editEmail"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.invalid"
              />
              @if (usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.errors?.['required']) {
                <div class="invalid-feedback">El correo electrónico es obligatorio.</div>
              } @else if (usuarioEditForm.controls.email.touched && usuarioEditForm.controls.email.errors?.['email']) {
                <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
              }
            </div>

            <div class="row g-3">
              <div class="col-md-6">
                <label for="editRol" class="form-label small fw-semibold">Rol</label>
                <select id="editRol" class="form-select" formControlName="rol">
                  <option value="USER">Opositor (USER)</option>
                  <option value="ADMIN">Tutor (ADMIN)</option>
                </select>
              </div>

              <div class="col-md-6 d-flex align-items-end">
                <div class="form-check form-switch mb-2">
                  <input
                    id="editActivo"
                    class="form-check-input"
                    type="checkbox"
                    role="switch"
                    formControlName="activo"
                  />
                  <label class="form-check-label small fw-semibold" for="editActivo">
                    {{ usuarioEditForm.controls.activo.value ? 'Usuario activo' : 'Usuario inactivo' }}
                  </label>
                </div>
              </div>
            </div>
          </div>

          <div class="modal-footer border-top-0 pt-0">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              [disabled]="guardandoUsuario()"
              (click)="cerrarModalEditar()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary btn-sm"
              [disabled]="guardandoUsuario()"
            >
              @if (guardandoUsuario()) {
                Guardando...
              } @else {
                Guardar cambios
              }
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
}

Aparece desconfigurado

Ese problema ocurre porque tu tabla tiene table-layout: fixed (.tabla-fija)
 y las 5 primeras columnas tienen anchos porcentuales fijos que suman el 100% (o casi el 100%) en tu usuario-page.css. Al añadir la nueva columna Acciones, se queda sin espacio horizontal y el navegador la aplasta letra por letra (A / c / c / i / o / n / e / s) y parte el botón Cambiar datos en dos líneas.

Tienes dos formas muy rápidas de arreglarlo:
1. En usuario-page.css: reajusta los anchos para que sumen 100% incluyendo .col-acciones
CSS

.tabla-fija {
  table-layout: fixed;
  width: 100%;
  min-width: 760px; /* Evita que se aplaste en pantallas estrechas; table-responsive hará scroll suave */
}

.col-usuario {
  width: 24%;
}

.col-correo {
  width: 24%;
}

.col-convocatoria {
  width: 13%;
}

.col-rol {
  width: 12%;
}

.col-estado {
  width: 12%;
}

.col-acciones {
  width: 15%;
  white-space: nowrap;
}

2. En usuario-page.html: añade col-acciones al <th> y text-nowrap al botón

Sustituye la cabecera y la celda de Acciones por esto:
HTML

<!-- En el <thead> -->
@if (esAdmin()) {
  <th class="small fw-semibold text-secondary py-3 pe-3 text-end col-acciones text-nowrap">
    Acciones
  </th>
}

<!-- En el <tbody> -->
@if (esAdmin()) {
  <td class="py-3 pe-3 text-end col-acciones text-nowrap">
    <button
      type="button"
      class="btn btn-sm btn-outline-primary rounded-3 text-nowrap"
      (click)="abrirModalEditar(usuario)"
    >
      Cambiar datos
    </button>
  </td>
}

Con col-acciones a 15%, min-width: 760px en .tabla-fija y text-nowrap en el botón, tanto el título Acciones como el botón Cambiar datos se quedarán en una sola línea y bien alineados.

.bg-page-light {

background-color: #f8fafc;

}


.global-search {

width: 220px;

}


.search-filter-box {

max-width: 280px;

}


.status-dot {

width: 8px;

height: 8px;

}


.avatar-sm {

width: 34px;

height: 34px;

font-size: 0.75rem;

}


.avatar-md {

width: 38px;

height: 38px;

font-size: 0.8rem;

}


.x-small {

font-size: 0.75rem;

}


/* Badges personalizados */

.badge-tutor {

background-color: #f3e8ff;

color: #7e22ce;

}


.text-purple {

color: #7e22ce;

}


/* Bloqueo de geometría de tabla para evitar desplazamientos al filtrar */

.tabla-fija {

table-layout: fixed;

min-width: 760px;

}


.col-usuario {

width: 28%;

}


.col-correo {

width: 25%;

}


.col-convocatoria {

width: 23%;

}


.col-rol {

width: 12%;

}


.col-estado {

width: 12%;

}

Aquí tienes tu usuario-page.css completo y corregido, con los anchos reajustados para sumar el 100% e incluir la nueva columna .col-acciones:
CSS

.bg-page-light {
    background-color: #f8fafc;
}

.global-search {
    width: 220px;
}

.search-filter-box {
    max-width: 280px;
}

.status-dot {
    width: 8px;
    height: 8px;
}

.avatar-sm {
    width: 34px;
    height: 34px;
    font-size: 0.75rem;
}

.avatar-md {
    width: 38px;
    height: 38px;
    font-size: 0.8rem;
}

.x-small {
    font-size: 0.75rem;
}

/* Badges personalizados */
.badge-tutor {
    background-color: #f3e8ff;
    color: #7e22ce;
}

.text-purple {
    color: #7e22ce;
}

/* Bloqueo de geometría de tabla para evitar desplazamientos al filtrar */
.tabla-fija {
    table-layout: fixed;
    min-width: 780px;
}

.col-usuario {
    width: 24%;
}

.col-correo {
    width: 24%;
}

.col-convocatoria {
    width: 13%;
}

.col-rol {
    width: 12%;
}

.col-estado {
    width: 12%;
}

.col-acciones {
    width: 15%;
    white-space: nowrap;
}

Recuerda añadir la clase col-acciones y text-nowrap al <th> y <td> de Acciones en usuario-page.html para que ni el encabezado ni el botón Cambiar datos se partan en varias líneas.