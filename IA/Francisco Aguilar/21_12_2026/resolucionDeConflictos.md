Toma el rol de un experto en angular y ayudame a resolver este conflicto tras el merge. Ten en cuenta las conversaciones pasadas de este cuaderno, el archivo es usuario-perfil-page.html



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

<button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"

(click)="pestanaActiva.set('ESTADISTICAS')">

Estadísticas

</button>

</li>

<li class="nav-item">

<button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"

(click)="pestanaActiva.set('DATOS')">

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

<button type="button" class="btn btn-sm btn-outline-primary rounded-3" (click)="abrirModalEditar()">

Editar datos

</button>

<label class="text-secondary small">Contraseña</label>

<div class="d-flex align-items-center gap-3">

<div class="fw-semibold text-dark font-monospace">

{{ passwordEnmascarada() }}

</div>

<button type="button" class="btn btn-sm btn-outline-primary rounded-3"

(click)="abrirModalPassword()">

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



<!-- Modal para cambiar contraseña -->

@if (mostrarModalPassword()) {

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

<h2 class="modal-title h5 fw-bold">Cambiar contraseña</h2>

<button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModalPassword()"></button>

</div>

<div class="modal-body pt-2">

<app-cambiar-password />

</div>

</div>

</div>

</div>

}

El merge dejó dos bloques rotos porque combinó en el mismo sitio las dos ramas (la de actualizar usuario y la de cambiar contraseña), tal y como estaba previsto:

En la tarjeta de "Datos de la cuenta": metió el botón Editar datos y el bloque de Contraseña pegados dentro del mismo <div class="col-12">. Lo más limpio es separar cada uno en su propia fila/columna (y añadir un <hr class="my-1 opacity-10" /> o col-12 distintos para que respire bien).

En los modales (parte inferior): anidó @if (mostrarModalPassword()) dentro de @if (mostrarModalEditar()) y mezcló la cabecera de "Cambiar contraseña" (<h2...>Cambiar contraseña</h2> y <app-cambiar-password />) dentro del <div class="modal-content"> del modal de editar datos, rompiendo el cierre de los <div> y del @if.

Aquí tienes el usuario-perfil-page.html completamente corregido y limpio, manteniendo ambas funcionalidades (editar datos y cambiar contraseña) con sus modales independientes:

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
            <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'ESTADISTICAS'"
                (click)="pestanaActiva.set('ESTADISTICAS')">
                Estadísticas
            </button>
        </li>
        <li class="nav-item">
            <button type="button" class="nav-link" [class.active]="pestanaActiva() === 'DATOS'"
                (click)="pestanaActiva.set('DATOS')">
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
                    <button type="button" class="btn btn-sm btn-outline-primary rounded-3" (click)="abrirModalEditar()">
                        Editar datos
                    </button>
                </div>

                <div class="col-12">
                    <hr class="my-1 opacity-10" />
                </div>

                <div class="col-12">
                    <label class="text-secondary small d-block mb-1">Contraseña</label>
                    <div class="d-flex align-items-center gap-3">
                        <div class="fw-semibold text-dark font-monospace">
                            {{ passwordEnmascarada() }}
                        </div>
                        <button type="button" class="btn btn-sm btn-outline-primary rounded-3"
                            (click)="abrirModalPassword()">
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

<!-- Modal para cambiar contraseña -->
@if (mostrarModalPassword()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">Cambiar contraseña</h2>
                <button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModalPassword()"></button>
            </div>
            <div class="modal-body pt-2">
                <app-cambiar-password />
            </div>
        </div>
    </div>
</div>
}
Checklist rápido por si también te saltó conflicto en usuario-perfil-page.ts
Asegúrate de que en el .ts del componente estén presentes los imports y signals de las dos ramas:

En imports: ReactiveFormsModule, PanelEstadisticasPage y CambiarPassword (o el nombre exacto de tu componente <app-cambiar-password />).

Las signals y métodos de editar perfil: mostrarModalEditar, guardandoPerfil, errorPerfil, exitoPerfil, perfilForm, abrirModalEditar(), cerrarModalEditar(), guardarPerfil().

Las signals y métodos de contraseña: mostrarModalPassword, passwordEnmascarada, abrirModalPassword(), cerrarModalPassword().

Si también tienes conflicto en el .ts o en usuario.service.ts, pégamelo aquí y lo dejamos igual de limpio.

Este es el .ts import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { CommonModule } from '@angular/common';

import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { HttpErrorResponse } from '@angular/common/http';

import { UsuarioService } from '../../../services/usuario';

import { Usuario } from '../../../interfaces/usuario';

import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';

import { CambiarPassword } from '../cambiar-password';



@Component({

selector: 'app-usuario-perfil-page',

standalone: true,

imports: [CommonModule, PanelEstadisticasPage, CambiarPassword, PanelEstadisticasPage],

templateUrl: './usuario-perfil-page.html',

})

export class UsuarioPerfilPage implements OnInit {

private readonly fb = inject(FormBuilder);

private readonly usuarioService = inject(UsuarioService);



readonly usuario = signal<Usuario | null>(null);

readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');

readonly mostrarModalPassword = signal(false);



// Como el backend no devuelve la contraseña por seguridad,

// mostramos el primer carácter si existe (o '*' por defecto) seguido de asteriscos.

readonly passwordEnmascarada = computed(() => {

const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';

return `${primeraLetra}**********`;

});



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

abrirModalPassword(): void {

this.mostrarModalPassword.set(true);

}



cerrarModalPassword(): void {

this.mostrarModalPassword.set(false);

}

}

En el usuario-perfil-page.ts también se colaron 3 fallos típicos de merge:

Falta ReactiveFormsModule en imports (y está duplicado PanelEstadisticasPage):

TypeScript
imports: [CommonModule, PanelEstadisticasPage, CambiarPassword, PanelEstadisticasPage],
Sin ReactiveFormsModule, Angular te dará error en [formGroup]="perfilForm" y formControlName en el HTML.

Falta la llave de cierre } del método guardarPerfil() justo antes de abrirModalPassword(): void, por lo que abrirModalPassword y cerrarModalPassword quedaron metidos dentro de guardarPerfil().

Aquí tienes el usuario-perfil-page.ts completamente corregido y limpio:

TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario';
import { Usuario } from '../../../interfaces/usuario';
import { PanelEstadisticasPage } from '../../realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { CambiarPassword } from '../cambiar-password';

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

  // Como el backend no devuelve la contraseña por seguridad,
  // mostramos el primer carácter si existe (o '*' por defecto) seguido de asteriscos.
  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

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

  abrirModalPassword(): void {
    this.mostrarModalPassword.set(true);
  }

  cerrarModalPassword(): void {
    this.mostrarModalPassword.set(false);
  }
}
Detalle importante sobre res.token y res.usuario
En tu guardarPerfil(), asumes que updateMe(payload) devuelve { token, usuario }. Asegúrate de que en tu UsuarioService (services/usuario.ts) y en tu backend (PUT /usuarios/me), la respuesta sea efectivamente ese objeto y no solo Usuario directamente; si no, te dará un error de tipos en TypeScript.

En Spring esta esre usuarioservice package com.salesianos.dam.oposiciones.service;



import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;

import com.salesianos.dam.oposiciones.dto.usuario.CambiarPasswordRequest;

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

Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado);

}


public void cambiarPassword(String emailUsuarioAutenticado, CambiarPasswordRequest request) {

Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuarioAutenticado)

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

if (!passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {

throw new ResponseStatusException(

HttpStatus.BAD_REQUEST,

"La contraseña actual no es correcta"

);

}



if (passwordEncoder.matches(request.passwordNueva(), usuario.getPassword())) {

throw new ResponseStatusException(

HttpStatus.BAD_REQUEST,

"La nueva contraseña debe ser diferente de la actual"

);

}



usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));

usuarioRepository.save(usuario);

}

}

En UsuarioService.java el merge también mezcló los tres métodos de la parte inferior (actualizarPerfil, cambiarPassword y validarYNormalizarEmail):

actualizarPerfil(...) quedó cortado sin .orElseThrow(...) ni cuerpo.

La lógica de actualizarPerfil terminó dentro de cambiarPassword(...) (que además es void y tenía un return).

La lógica de cambiarPassword terminó pegada debajo del return dentro de validarYNormalizarEmail(...).

Aquí tienes UsuarioService.java completo, limpio y listo para copiar y pegar:

Java
package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.usuario.CambiarPasswordRequest;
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
        return usuarioRepository.findByEmailIgnoreCase(email)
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
    public void cambiarPassword(String emailUsuarioAutenticado, CambiarPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuarioAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña actual no es correcta"
            );
        }

        if (passwordEncoder.matches(request.passwordNueva(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La nueva contraseña debe ser diferente de la actual"
            );
        }

        usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));
        usuarioRepository.save(usuario);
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
También te he añadido @Transactional a cambiarPassword y he unificado buscarPorEmail para que use findByEmailIgnoreCase igual que el resto de métodos. Si también se te mezcló UsuarioController.java, pégamelo y te lo dejo igual de limpio.

package com.salesianos.dam.oposiciones.controller;



import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateRequest;

import com.salesianos.dam.oposiciones.dto.usuario.PerfilUpdateResponse;

import com.salesianos.dam.oposiciones.dto.usuario.CambiarPasswordRequest;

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

@PatchMapping("/usuarios/me/password")

public ResponseEntity<Void> cambiarPassword(

Authentication authentication,

@Valid @RequestBody CambiarPasswordRequest request) {

usuarioService.cambiarPassword(authentication.getName(), request);

return ResponseEntity.noContent().build();

}



}

UsuarioController.java está completamente bien y sin conflictos. Todos los métodos de ambas ramas (actualizarPerfil, actualizarUsuario y cambiarPassword) están bien cerrados, con las anotaciones correctas y los imports apuntando al paquete com.salesianos.dam.oposiciones.dto.usuario.

Solo un par de comprobaciones rápidas para asegurarte de que compila y funciona a la primera:

PerfilUpdateResponse: confirma que su package sea com.salesianos.dam.oposiciones.dto.usuario;.

SecurityConfig.java: asegúrate de tener permitidas PUT /usuarios/me y PATCH /usuarios/me/password para usuarios autenticados antes de la regla .requestMatchers("/usuarios/**").hasRole("ADMIN").

Solucionado. Adicionalmente el usuario de correo admin@admin.com deberia ser inalterable (solo la contraseña)

Para hacer que admin@admin.com sea inalterable en todo salvo en su contraseña, la protección principal debe ir en el backend (Spring Boot) —donde realmente se garantiza la seguridad— y opcionalmente un pequeño ajuste visual en Angular para mejorar la experiencia de usuario.

1. En Spring Boot (UsuarioService.java)
Añade una constante y un método de comprobación privado en UsuarioService:

Java
private static final String EMAIL_ADMIN_PROTEGIDO = "admin@admin.com";

private void validarUsuarioNoProtegido(Usuario usuario) {
    if (EMAIL_ADMIN_PROTEGIDO.equalsIgnoreCase(usuario.getEmail())) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El usuario administrador principal no puede ser modificado."
        );
    }
}
Ahora llámalo al principio de actualizarPerfil y actualizarUsuario (dejas cambiarPassword sin esta validación para que sí pueda cambiar su contraseña):

Java
@Transactional
public UsuarioResponse actualizarPerfil(String emailAutenticado, PerfilUpdateRequest request) {
    Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            ));

    validarUsuarioNoProtegido(usuario);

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

    validarUsuarioNoProtegido(usuario);

    String emailNormalizado = validarYNormalizarEmail(request.email(), id);

    usuario.setNombre(request.nombre().trim());
    usuario.setEmail(emailNormalizado);
    usuario.setRol(request.rol());
    usuario.setActivo(request.activo());

    return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
}
(Si tienes un método para borrar usuarios, llama también a validarUsuarioNoProtegido(usuario) ahí para evitar que nadie pueda eliminarlo).

2. En Angular (usuario-perfil-page.ts y .html)
Para que el usuario admin@admin.com ni siquiera vea el botón de Editar datos en su perfil (pero sí el de Cambiar contraseña):

En usuario-perfil-page.ts:

TypeScript
readonly esAdminProtegido = computed(
  () => this.usuario()?.email?.toLowerCase() === 'admin@admin.com'
);
En usuario-perfil-page.html, envuelve el botón de editar datos con un @if:

HTML
@if (!esAdminProtegido()) {
<div class="col-12">
    <button type="button" class="btn btn-sm btn-outline-primary rounded-3" (click)="abrirModalEditar()">
        Editar datos
    </button>
</div>
}
De este modo, en la interfaz queda limpio y sin botones que vayan a devolver error, y en el backend queda blindado frente a cualquier petición directa (Postman, DevTools, etc.).

me da error 2026-12-21T09:02:38.966+01:00 ERROR 11932 --- [oposiciones] [io-8080-exec-10] o.a.c.c.C.[.[.[/].[dispatcherServlet] : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception



org.springframework.security.core.userdetails.UsernameNotFoundException: Usuario no encontrado: user1@user.com

at com.salesianos.dam.oposiciones.seguridad.ConfigUserDetailsService.lambda$userDetailsService$2(ConfigUserDetailsService.java:26) ~[classes/:na]

at java.base/java.util.Optional.orElseThrow(Optional.java:403) ~[na:na]

at com.salesianos.dam.oposiciones.seguridad.ConfigUserDetailsService.lambda$userDetailsService$0(ConfigUserDetailsService.java:26) ~[classes/:na]

at com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:57) ~[classes/:na]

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

El error que te está saltando es:

Plaintext
org.springframework.security.core.userdetails.UsernameNotFoundException: Usuario no encontrado: user1@user.com
	at com.salesianos.dam.oposiciones.seguridad.ConfigUserDetailsService.lambda$userDetailsService$2(ConfigUserDetailsService.java:26)
	at com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:57)
Esto ocurre porque tu navegador todavía tiene guardado un token JWT antiguo en localStorage o sessionStorage que pertenece al usuario user1@user.com (por ejemplo, de antes de reiniciar el backend con H2 en memoria, o después de haberle cambiado el correo).

Cuando Angular hace cualquier petición, envía ese token en la cabecera Authorization: Bearer .... Tu JwtAuthenticationFilter lee el email user1@user.com del token, llama a userDetailsService.loadUserByUsername("user1@user.com") y, como ese usuario ya no existe en la base de datos, lanza UsernameNotFoundException antes de llegar al controlador.

Solución rápida (para desbloquearlo ahora mismo)
En el navegador, abre las DevTools (F12) -> pestaña Application (o Almacenamiento).

Ve a Local Storage y Session Storage de http://localhost:4200.

Borra jwt_token (o haz Clear All).

Vuelve a iniciar sesión con un usuario que sí exista en tu BD.

Solución definitiva en Spring Boot (JwtAuthenticationFilter.java)
En producción o desarrollo (si reinicias la BD o borras un usuario mientras tiene sesión abierta), el filtro no debería reventar con un 500 por una UsernameNotFoundException no capturada; debería delegarla al HandlerExceptionResolver (o ignorar el token para que Spring Security devuelva un 401 limpio y el frontend redirija al login).

En tu JwtAuthenticationFilter.java, amplía el catch para atrapar también UsernameNotFoundException:

Java
String token = getJwtAccessTokenFromRequest(request);

try {
    if (StringUtils.hasText(token) && jwtAccessTokenService.validateToken(token)) {
        String username = jwtAccessTokenService.getUsernameFromToken(token);
        UserDetails user = userDetailsService.loadUserByUsername(username);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities());

        authentication.setDetails(new WebAuthenticationDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
} catch (JwtException | UsernameNotFoundException ex) {
    SecurityContextHolder.clearContext();
    exceptionResolver.resolveException(request, response, null, ex);
    return;
}

filterChain.doFilter(request, response);
(Asegúrate de importar org.springframework.security.core.userdetails.UsernameNotFoundException;).

Con esto, si el correo de un token ya no existe en la base de datos, dejará de lanzarse una excepción no controlada en el servidor y se resolverá limpiamente como un error de autenticación.

En el listado de usuarios no debe aparecer directamente en la lista

Para que admin@admin.com no aparezca en el listado de usuarios (GET /usuarios), lo más limpio y seguro es filtrarlo directamente en el backend (Spring Boot) para que la API ni siquiera lo devuelva en la lista.

Puedes hacerlo en UsuarioService.java reutilizando la constante EMAIL_ADMIN_PROTEGIDO que ya tienes:

Opción 1: Filtrarlo en UsuarioService.listar (más rápida, sin tocar el repo)
Java
@Transactional(readOnly = true)
public List<UsuarioResponse> listar(Boolean activo) {
    List<Usuario> usuarios = (activo != null)
            ? usuarioRepository.findByActivoOrderByNombreAsc(activo)
            : usuarioRepository.findAllByOrderByNombreAsc();

    return usuarios.stream()
            .filter(u -> !EMAIL_ADMIN_PROTEGIDO.equalsIgnoreCase(u.getEmail()))
            .map(UsuarioResponse::fromEntity)
            .toList();
}
(No hace falta tocar nada más en Angular: como el backend ya no lo incluye en el JSON, desaparecerá automáticamente de la tabla de usuarios.)

Opción 2: Filtrarlo en la consulta SQL (UsuarioRepository.java)
Si prefieres que la propia base de datos excluya al administrador desde el principio (mejor si la tabla crece mucho):

En UsuarioRepository.java:

Java
List<Usuario> findByEmailNotIgnoreCaseOrderByNombreAsc(String email);
List<Usuario> findByActivoAndEmailNotIgnoreCaseOrderByNombreAsc(boolean activo, String email);
Y en UsuarioService.java:

Java
@Transactional(readOnly = true)
public List<UsuarioResponse> listar(Boolean activo) {
    List<Usuario> usuarios = (activo != null)
            ? usuarioRepository.findByActivoAndEmailNotIgnoreCaseOrderByNombreAsc(activo, EMAIL_ADMIN_PROTEGIDO)
            : usuarioRepository.findByEmailNotIgnoreCaseOrderByNombreAsc(EMAIL_ADMIN_PROTEGIDO);

    return usuarios.stream()
            .map(UsuarioResponse::fromEntity)
            .toList();
}
(Nota: el administrador seguirá pudiendo iniciar sesión y entrar en GET /usuarios/me para ver su perfil y cambiar su contraseña con normalidad, porque buscarPorEmail y cambiarPassword no aplican este filtro.)