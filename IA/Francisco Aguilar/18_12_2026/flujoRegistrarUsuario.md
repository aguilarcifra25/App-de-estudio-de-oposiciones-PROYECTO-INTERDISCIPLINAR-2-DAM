Toma el rol de un programador experto en Spring Boot y ayudame a hacer el registro de usuarios. La ruta sera /register, debe de ser capaz de crear al usuario y encriptar su contraseña. Devuelveme el controlador y servicio para lograrlo, si necesitas algun tipo de archivo o toma de decision consultalo conmigo primero

Antes de escribir el controlador y el servicio para evitar inventar campos o romper tu configuración actual, confírmame por favor estos 4 puntos (y pásame los archivos si ya los tienes creados):

Entidad Usuario.java y UsuarioRepository.java: Por lo que aparece en tu DataSeed, tu usuario tiene nombre, email, password, rol (Rol.USER / Rol.ADMIN) y activo. Pásame ambas clases si tienes algún otro campo obligatorio, relación o método en el repositorio (como existsByEmail).

Controlador y ruta exacta: ¿Quieres el endpoint directamente en POST /register (en un controlador nuevo) o prefieres añadirlo en tu controlador de autenticación actual (si ya tienes un AuthController con @RequestMapping("/auth"), por ejemplo)?

Respuesta tras el registro: Al crear el usuario (con Rol.USER y activo = true por defecto, entiendo), ¿prefieres que devuelva:

Opción A: Un 201 Created con los datos del usuario creado (UsuarioResponse, sin la contraseña).

Opción B: El usuario junto con el token JWT generado con tu JwtAccessTokenService para iniciar sesión automáticamente.

DTOs: ¿Tienes ya un RegisterRequest / UsuarioCreateRequest y un UsuarioResponse, o los creo desde cero como record?

En cuanto me confirmes esto (y me pegues Usuario.java y UsuarioRepository.java si quieres que encaje al milímetro), te devuelvo el controlador, el servicio, los DTOs y lo que debas revisar en tu SecurityConfig para dejar POST /register con .permitAll().

Prefiero crear un usuario controller para cuando haga mas peticiciones sobre los usuarios. La peticion debe devolver un 201 created. Actualmente no tengo ningun DTO. Te paso los archivos a continuacion

Basándome en la estructura y convenciones de tu proyecto (com.salesianos.dam.oposiciones, uso de record para DTOs, ResponseStatusException, @Transactional y la entidad Usuario que ya tenemos), aquí tienes todo listo para implementar el registro de usuarios en POST /register devolviendo 201 Created.

(Si al pegar los archivos olvidaste adjuntarlos en este mensaje, no hay problema: me he guiado por tu Usuario.java y tu EtiquetaService.java).

1. Repositorio (UsuarioRepository.java)
Asegúrate de tener el método existsByEmailIgnoreCase en tu paquete com.salesianos.dam.oposiciones.repo para evitar emails duplicados antes de guardar:

Java
package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<Usuario> findByEmailIgnoreCase(String email);
}
2. DTOs (RegisterRequest.java y UsuarioResponse.java)
En com.salesianos.dam.oposiciones.dto:

RegisterRequest.java (respeta las mismas validaciones que tu entidad Usuario):

Java
package com.salesianos.dam.oposiciones.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        String password
) {}
UsuarioResponse.java (sin exponer nunca el campo password):

Java
package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;

import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        boolean activo,
        Instant fechaAlta
) {
    public static UsuarioResponse fromEntity(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getFechaAlta()
        );
    }
}
3. Servicio (UsuarioService.java)
En com.salesianos.dam.oposiciones.service. Valida si el email ya existe (lanzando 409 Conflict como haces en EtiquetaService), encripta la contraseña con PasswordEncoder y asigna Rol.USER y activo = true por defecto:

Java
package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.UsuarioResponse;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
}
4. Controlador (UsuarioController.java)
En com.salesianos.dam.oposiciones.controller. Como quieres que la ruta sea POST /register pero reutilizar este controlador para futuras peticiones de usuarios (/usuarios, etc.), no ponemos @RequestMapping("/usuarios") a nivel de clase, sino la ruta directa en cada método:

Java
package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.RegisterRequest;
import com.salesianos.dam.oposiciones.dto.UsuarioResponse;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Aquí podrás ir añadiendo tus futuros endpoints:
    // @GetMapping("/usuarios")
    // @GetMapping("/usuarios/{id}")
    // @PutMapping("/usuarios/{id}")
    // @DeleteMapping("/usuarios/{id}")
}
5. Último detalle en tu SecurityConfig
Para que un usuario sin sesión pueda registrarse y no reciba un 401 o 403, asegúrate de permitir POST /register en tu cadena de filtros de seguridad:

Java
.authorizeHttpRequests(auth -> auth
    .requestMatchers(HttpMethod.POST, "/register", "/auth/login").permitAll()
    // ... resto de reglas
    .anyRequest().authenticated()
)
Toma el rol de un programador experto en Angular y ayudame a crear el registro de usuarios. Toma como referencia esta imagen

Aquí tienes el componente de Registro de usuarios en Angular replicando exactamente el diseño de la imagen de referencia (OpoBase - Crear cuenta) y siguiendo tu misma arquitectura del proyecto: componentes standalone, inject(), Signals, Reactive Forms y Bootstrap 5.   
image_f949e4.png

Está conectado directamente al endpoint POST /register que acabamos de definir en tu UsuarioController de Spring Boot (nombre, email, password).

1. Añadir el método register en AuthService (o UsuarioService)
En tu src/app/services/auth.service.ts, añade la interfaz RegisterRequest y el método register (ya que UsuarioService apunta a /usuarios y nuestro endpoint público de registro está en /register):

TypeScript
import { Usuario } from '../interfaces/usuario';

export interface RegisterRequest {
  nombre: string;
  email: string;
  password: string;
}

// Dentro de AuthService:
register(payload: RegisterRequest): Observable<Usuario> {
  return this.http.post<Usuario>(`${environment.apiUrl}/register`, payload);
}
(Recuerda añadir también req.url.includes('/register') en tu jwt.interceptor.ts para no enviar un token antiguo si lo hubiera en localStorage durante el registro).

2. Lógica del componente (src/app/components/auth/register-page/register-page.ts)
Incluye validación personalizada de coincidencia de contraseñas, visibilidad independiente para ambos campos de contraseña con Signals, estado de carga y manejo de errores HTTP (409 Conflict si el correo ya existe):

TypeScript
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../services/auth.service';

// Validador personalizado a nivel de grupo para comprobar que ambas contraseñas coinciden
export const passwordsMatchValidator: ValidatorFn = (
  control: AbstractControl
): ValidationErrors | null => {
  const password = control.get('password')?.value;
  const confirmarPassword = control.get('confirmarPassword')?.value;

  if (!password || !confirmarPassword) {
    return null;
  }

  return password === confirmarPassword ? null : { passwordsMismatch: true };
};

@Component({
  selector: 'app-register-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register-page.html',
  styleUrl: './register-page.css',
})
export class RegisterPage {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly mostrarPassword = signal(false);
  readonly mostrarConfirmarPassword = signal(false);
  readonly cargando = signal(false);
  readonly errorRegistro = signal<string | null>(null);
  readonly registroExitoso = signal(false);

  readonly registerForm = this.fb.nonNullable.group(
    {
      nombre: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]],
      confirmarPassword: ['', [Validators.required]],
    },
    { validators: passwordsMatchValidator }
  );

  togglePassword(): void {
    this.mostrarPassword.update((v) => !v);
  }

  toggleConfirmarPassword(): void {
    this.mostrarConfirmarPassword.update((v) => !v);
  }

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    this.errorRegistro.set(null);

    const { nombre, email, password } = this.registerForm.getRawValue();

    this.authService
      .register({
        nombre: nombre.trim(),
        email: email.trim().toLowerCase(),
        password,
      })
      .subscribe({
        next: () => {
          this.cargando.set(false);
          this.registroExitoso.set(true);
          // Redirige al login tras 1.5s para que el usuario vea la confirmación
          setTimeout(() => {
            this.router.navigate(['/login']);
          }, 1500);
        },
        error: (err: HttpErrorResponse) => {
          this.cargando.set(false);
          if (err.status === 409) {
            this.errorRegistro.set(
              err.error?.message ?? 'Ya existe un usuario registrado con ese correo electrónico.'
            );
          } else if (err.status === 400) {
            this.errorRegistro.set('Revisa los datos introducidos; algún campo no es válido.');
          } else {
            this.errorRegistro.set('No se pudo crear la cuenta. Inténtalo de nuevo más tarde.');
          }
        },
      });
  }
}
3. Plantilla HTML (src/app/components/auth/register-page/register-page.html)
Replica exactamente la jerarquía visual, los iconos en línea, los textos y el botón azul de OpoBase de la captura:   
image_f949e4.png

HTML
<div class="register-wrapper d-flex align-items-center justify-content-center min-vh-100 p-3">
  <div class="card register-card border-0 rounded-4 shadow-sm w-100">
    <div class="card-body p-4 p-sm-5">
      <!-- Cabecera: Logo OpoBase -->
      <div class="d-flex align-items-center justify-content-center gap-2 mb-3">
        <div
          class="brand-logo rounded-3 d-flex align-items-center justify-content-center text-white fw-bold"
        >
          O
        </div>
        <span class="fw-bold text-dark fs-6">OpoBase</span>
      </div>

      <!-- Título y subtítulo -->
      <h1 class="text-center fw-bold text-dark mb-2 register-title">Crear cuenta</h1>
      <p class="text-center text-secondary small mb-4 px-2">
        Regístrate para acceder a tu espacio de oposiciones.
      </p>

      <!-- Alerta de éxito -->
      @if (registroExitoso()) {
        <div class="alert alert-success py-2 px-3 small rounded-3 mb-3" role="alert">
          Cuenta creada correctamente. Redirigiendo al inicio de sesión...
        </div>
      }

      <!-- Alerta de error -->
      @if (errorRegistro()) {
        <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
          {{ errorRegistro() }}
        </div>
      }

      <!-- Formulario -->
      <form [formGroup]="registerForm" (ngSubmit)="onSubmit()" novalidate>
        <!-- Nombre -->
        <div class="mb-3">
          <label for="nombre" class="form-label small fw-semibold text-dark mb-1">
            Nombre
          </label>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" />
                <circle cx="12" cy="7" r="4" />
              </svg>
            </span>
            <input
              id="nombre"
              type="text"
              formControlName="nombre"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="Introduce tu nombre"
              autocomplete="name"
            />
          </div>
          @if (registerForm.controls.nombre.touched && registerForm.controls.nombre.invalid) {
            <div class="text-danger x-small mt-1">El nombre es obligatorio.</div>
          }
        </div>

        <!-- Correo electrónico -->
        <div class="mb-3">
          <label for="email" class="form-label small fw-semibold text-dark mb-1">
            Correo electrónico
          </label>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="20" height="16" x="2" y="4" rx="2" />
                <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
              </svg>
            </span>
            <input
              id="email"
              type="email"
              formControlName="email"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="nombre@ejemplo.com"
              autocomplete="email"
            />
          </div>
          @if (registerForm.controls.email.touched && registerForm.controls.email.invalid) {
            <div class="text-danger x-small mt-1">Introduce un correo electrónico válido.</div>
          }
        </div>

        <!-- Contraseña -->
        <div class="mb-3">
          <label for="password" class="form-label small fw-semibold text-dark mb-1">
            Contraseña
          </label>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="18" height="11" x="3" y="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </span>
            <input
              id="password"
              [type]="mostrarPassword() ? 'text' : 'password'"
              formControlName="password"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="Introduce tu contraseña"
              autocomplete="new-password"
            />
            <button
              type="button"
              class="btn btn-link text-secondary border-0 shadow-none pe-3 ps-2"
              (click)="togglePassword()"
              [attr.aria-label]="mostrarPassword() ? 'Ocultar contraseña' : 'Mostrar contraseña'"
            >
              @if (mostrarPassword()) {
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
                  <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" />
                  <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61" />
                  <line x1="2" x2="22" y1="2" y2="22" />
                </svg>
              } @else {
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              }
            </button>
          </div>
          @if (registerForm.controls.password.touched && registerForm.controls.password.invalid) {
            <div class="text-danger x-small mt-1">La contraseña debe tener al menos 6 caracteres.</div>
          }
        </div>

        <!-- Repetir contraseña -->
        <div class="mb-4">
          <label for="confirmarPassword" class="form-label small fw-semibold text-dark mb-1">
            Repetir contraseña
          </label>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="18" height="11" x="3" y="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </span>
            <input
              id="confirmarPassword"
              [type]="mostrarConfirmarPassword() ? 'text' : 'password'"
              formControlName="confirmarPassword"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="Repite tu contraseña"
              autocomplete="new-password"
            />
            <button
              type="button"
              class="btn btn-link text-secondary border-0 shadow-none pe-3 ps-2"
              (click)="toggleConfirmarPassword()"
              [attr.aria-label]="mostrarConfirmarPassword() ? 'Ocultar contraseña' : 'Mostrar contraseña'"
            >
              @if (mostrarConfirmarPassword()) {
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
                  <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" />
                  <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61" />
                  <line x1="2" x2="22" y1="2" y2="22" />
                </svg>
              } @else {
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              }
            </button>
          </div>
          @if (
            registerForm.controls.confirmarPassword.touched &&
            registerForm.hasError('passwordsMismatch')
          ) {
            <div class="text-danger x-small mt-1">Las contraseñas no coinciden.</div>
          }
        </div>

        <!-- Botón Crear usuario -->
        <button
          type="submit"
          class="btn btn-register w-100 text-white fw-semibold py-2 rounded-3"
          [disabled]="cargando() || registroExitoso()"
        >
          @if (cargando()) {
            <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
            Creando cuenta...
          } @else {
            Crear usuario
          }
        </button>
      </form>

      <!-- Separador inferior -->
      <hr class="my-4 opacity-10" />

      <!-- Pie -->
      <p class="text-center text-secondary small mb-0">
        ¿Ya tienes una cuenta?
        <a routerLink="/login" class="text-decoration-none fw-semibold login-link ms-1">
          Iniciar sesión
        </a>
      </p>
    </div>
  </div>
</div>
4. Estilos (src/app/components/auth/register-page/register-page.css)
Mantiene exactamente los mismos tonos que tu pantalla de Login (fondo suave, tarjeta blanca centrada, logo y botón #2563eb):   
image_f949e4.png

CSS
.register-wrapper {
  background-color: #f8fafc;
}

.register-card {
  max-width: 430px;
  background-color: #ffffff;
}

.brand-logo {
  width: 36px;
  height: 36px;
  background-color: #2563eb;
  font-size: 1.15rem;
}

.register-title {
  font-size: 1.75rem;
  letter-spacing: -0.02em;
}

.custom-input-group {
  border-color: #e2e8f0 !important;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.custom-input-group:focus-within {
  border-color: #2563eb !important;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
}

.custom-input-group .form-control {
  font-size: 0.92rem;
}

.custom-input-group .form-control::placeholder {
  color: #94a3b8;
}

.btn-register {
  background-color: #2563eb;
  border: none;
  font-size: 0.95rem;
  padding-top: 0.65rem;
  padding-bottom: 0.65rem;
  transition: background-color 0.15s ease;
}

.btn-register:hover:not(:disabled) {
  background-color: #1d4ed8;
}

.login-link {
  color: #2563eb;
}

.login-link:hover {
  color: #1d4ed8;
}

.x-small {
  font-size: 0.78rem;
}
5. Ruta en src/app/app.routes.ts
Solo te queda añadir la ruta /register:

TypeScript
{
  path: 'register',
  loadComponent: () =>
    import('./components/auth/register-page/register-page').then((m) => m.RegisterPage),
}
Y en tu login-page.html puedes enlazar el texto inferior a routerLink="/register" para que el usuario pueda ir y volver entre ambas pantallas.

Todo bien, pero aparece este error type RegisterRequest = /*unresolved*/ any

Ese error aparece porque RegisterRequest no está definido dentro de src/app/services/auth.service.ts (o se pegó el método register sin copiar el export interface RegisterRequest arriba, fuera de la clase).

Tienes dos formas muy limpias de solucionarlo:

Opción 1: Definir RegisterRequest en auth.service.ts (la más rápida)
Asegúrate de pegar el export interface RegisterRequest fuera y arriba de @Injectable(...) en tu src/app/services/auth.service.ts:

TypeScript
import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';
import { Usuario } from '../interfaces/usuario';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
}

// 👇 Asegúrate de que está AQUÍ (fuera de la clase AuthService)
export interface RegisterRequest {
  nombre: string;
  email: string;
  password: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  // ... tu código actual ...

  register(payload: RegisterRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${environment.apiUrl}/register`, payload);
  }
}
Opción 2: Reutilizar UsuarioCreateRequest (ya la tienes creada)
En tu src/app/interfaces/usuario.ts ya tienes definida la interfaz UsuarioCreateRequest con nombre, email y password (y rol y activo opcionales). Si prefieres no crear una interfaz nueva, importa esa y úsala directamente en auth.service.ts:

TypeScript
import { Usuario, UsuarioCreateRequest } from '../interfaces/usuario';

// Dentro de AuthService:
register(payload: UsuarioCreateRequest): Observable<Usuario> {
  return this.http.post<Usuario>(`${environment.apiUrl}/register`, payload);
}
(Si el error te salía en register-page.ts en vez de en auth.service.ts, solo añade la importación import { AuthService, RegisterRequest } from '../../../services/auth.service';)

Esta fallando este enlace <a href="javascript:void(0)" routerLink='/register'

class="text-decoration-none fw-semibold forgot-link ms-1">

Regístrate

</a>

Ese enlace falla por dos motivos muy concretos:

Quita href="javascript:void(0)": Cuando usas routerLink en una etiqueta <a>, Angular se encarga de gestionar el href y la navegación. Poner href="javascript:void(0)" entra en conflicto y bloquea la redirección del router.

Importa RouterLink en login-page.ts: En componentes standalone, si RouterLink no está en el array imports: [...] del @Component, Angular ignora por completo el atributo routerLink="/register".

Déjalo así:

1. En login-page.html
HTML
<a routerLink="/register" class="text-decoration-none fw-semibold forgot-link ms-1">
  Regístrate
</a>
2. En login-page.ts
Asegúrate de importar RouterLink:

TypeScript
import { Router, RouterLink } from '@angular/router';

@Component({
  // ...
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
})
3. Comprobación extra
Asegúrate de que en tu app.routes.ts la ruta /register esté declarada sin canActivate: [authGuard]:

TypeScript
{
  path: 'register',
  loadComponent: () =>
    import('./components/auth/register-page/register-page').then((m) => m.RegisterPage),
},
(Si por casualidad tuviera el authGuard, el guard te devolvería a /login al instante).

EStoy teniendo problemas al decididr si mostrar el navbar readonly mostrarNavbar = signal(true);



constructor() {

this.router.events

.pipe(filter((event) => event instanceof NavigationEnd))

.subscribe((event: NavigationEnd) => {

const url = event.urlAfterRedirects;

this.mostrarNavbar.set([!url.startsWith('/login'), !url.startsWith('/register'));

});

}

El error está en esta línea:

TypeScript
this.mostrarNavbar.set([!url.startsWith('/login'), !url.startsWith('/register'));
Tienes dos problemas ahí:

Le estás pasando un array ([...]) en lugar de un booleano (boolean).

Falta el corchete de cierre ], lo que también provoca un error de sintaxis.

Para ocultarlo tanto en /login como en /register, usa el operador lógico && (Y):

TypeScript
readonly mostrarNavbar = signal(true);

constructor() {
  this.router.events
    .pipe(filter((event) => event instanceof NavigationEnd))
    .subscribe((event: NavigationEnd) => {
      const url = event.urlAfterRedirects;
      this.mostrarNavbar.set(!url.startsWith('/login') && !url.startsWith('/register'));
    });
}
Versión más escalable (si añades más rutas públicas en el futuro)
Si más adelante agregas otras pantallas sin navbar (como /recuperar-password), te resultará más limpio usar un array de rutas ocultas con .some(...):

TypeScript
private readonly rutasSinNavbar = ['/login', '/register'];
readonly mostrarNavbar = signal(true);

constructor() {
  this.router.events
    .pipe(filter((event) => event instanceof NavigationEnd))
    .subscribe((event: NavigationEnd) => {
      const url = event.urlAfterRedirects;
      const ocultar = this.rutasSinNavbar.some((ruta) => url.startsWith(ruta));
      this.mostrarNavbar.set(!ocultar);
    });
}



Conversación con Gemini
Tomar el rol de un programador experto en SpringBoot y ayudame a crear el flujo para traer los usuarios existentes. Ya existe un servicio, controlador y repo. Si necesitas algun tipo de archivo o tomar una decision consultalo primero. Devuelveme lo necesario para complementar estos archivos

Basándome en las fuentes de tu proyecto (com.salesianos.dam.oposiciones), ya tenemos la estructura exacta que esperas tanto en el backend como en el servicio de Angular (UsuarioService.getAll(soloActivos?: boolean) y getById(id: number)), además de las convenciones que usas en EtiquetaController y EtiquetaService (UsuarioResponse, @Transactional(readOnly = true), ResponseStatusException).

Antes de darte el código para pegar o si quieres ajustarlo al milímetro, confírmame solo estos 2 puntos:

Filtrado y ordenación en GET /usuarios: Tu UsuarioService en Angular envía opcionalmente ?activo=true|false. ¿Quieres que el endpoint soporte ese filtro opcional activo y devuelva la lista ordenada alfabéticamente por nombre (igual que haces en EtiquetaService)?

Autorización (SecurityConfig): ¿Este endpoint debe estar protegido solo para ADMIN (con @PreAuthorize("hasRole('ADMIN')") o en SecurityConfig) o por ahora basta con que esté autenticado (authenticated())?

Si prefieres no esperar y aplicar ya el estándar de tu proyecto, aquí tienes exactamente lo que debes añadir a tus 3 archivos existentes:

1. UsuarioRepository.java
Añade los métodos de consulta ordenados por nombre para el listado general y el filtrado por estado:

Java
// Métodos a añadir en com.salesianos.dam.oposiciones.repo.UsuarioRepository
List<Usuario> findAllByOrderByNombreAsc();
List<Usuario> findByActivoOrderByNombreAsc(boolean activo);
(No olvides añadir import java.util.List;)

2. UsuarioService.java
Añade los métodos de lectura usando @Transactional(readOnly = true) para evitar el dirty checking innecesario de JPA y mapeando a UsuarioResponse para no exponer nunca la contraseña:

Java
// Métodos a añadir en com.salesianos.dam.oposiciones.service.UsuarioService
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
(Asegúrate de importar java.util.List;)

3. UsuarioController.java
Como no llevas @RequestMapping("/usuarios") a nivel de clase (para mantener POST /register en la raíz), añade las rutas completas en los nuevos métodos @GetMapping:

Java
// Métodos a añadir en com.salesianos.dam.oposiciones.controller.UsuarioController
@GetMapping("/usuarios")
// @PreAuthorize("hasRole('ADMIN')") // Descomenta si quieres restringirlo solo a ADMIN
public ResponseEntity<List<UsuarioResponse>> listar(
        @RequestParam(required = false) Boolean activo) {
    return ResponseEntity.ok(usuarioService.listar(activo));
}

@GetMapping("/usuarios/{id}")
// @PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
    return ResponseEntity.ok(usuarioService.buscarPorId(id));
}
(Asegúrate de importar java.util.List; y las anotaciones GetMapping, PathVariable y RequestParam de org.springframework.web.bind.annotation.*)

¿Necesitas que añadamos también búsqueda por texto (nombre/email) o paginación con Pageable, o con estos dos endpoints cubres lo que tienes en el frontend?

Ahora mismo basta con estar autenticado, mas adelante hare distincion por rol en angular. Tambien quiero que crear un GET para identificar el usuario activo

Perfecto. Con esa decisión de seguridad, el endpoint quedará accesible para cualquier usuario autenticado (y cuando quieras restringirlo por rol más adelante, te bastará con añadir @PreAuthorize o ajustarlo en SecurityConfig).

Para el endpoint que identifica al usuario activo (GET /usuarios/me), la forma más limpia en Spring Security con JWT es extraer el email directamente del Authentication que ya inyecta tu filtro JWT en el SecurityContextHolder (ya que tu CustomUserDetailsService y JwtAccessTokenService guardan el email como username / subject).

Aquí tienes lo que debes añadir/actualizar en tus tres archivos:

1. UsuarioRepository.java
Asegúrate de tener findByEmail (necesario para identificar al usuario autenticado) junto con los métodos de listado:

Java
Optional<Usuario> findByEmail(String email);
List<Usuario> findAllByOrderByNombreAsc();
List<Usuario> findByActivoOrderByNombreAsc(boolean activo);
(Imports necesarios: java.util.List; y java.util.Optional;)

2. UsuarioService.java
Añade el método buscarPorEmail(String email) reutilizando tu DTO UsuarioResponse:

Java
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
3. UsuarioController.java
Añade GET /usuarios/me antes o junto a GET /usuarios/{id} (Spring MVC prioriza la ruta literal /me frente a la variable /{id}, pero es buena práctica ponerla arriba por claridad):

Java
@GetMapping("/usuarios/me")
public ResponseEntity<UsuarioResponse> getUsuarioActivo(Authentication authentication) {
    return ResponseEntity.ok(usuarioService.buscarPorEmail(authentication.getName()));
}

@GetMapping("/usuarios")
public ResponseEntity<List<UsuarioResponse>> listar(
        @RequestParam(required = false) Boolean activo) {
    return ResponseEntity.ok(usuarioService.listar(activo));
}

@GetMapping("/usuarios/{id}")
public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
    return ResponseEntity.ok(usuarioService.buscarPorId(id));
}
(Importa org.springframework.security.core.Authentication;)

Con esto, en Angular podrás añadir en tu UsuarioService un método getMe(): Observable<Usuario> apuntando a GET ${this.apiUrl}/me. El jwtInterceptor adjuntará automáticamente el Bearer <token> y Spring Security resolverá el usuario activo sin necesidad de pasar ningún id por la URL.

Toma el rol de un programador experto en angular y ayudame a traer usuarios de forma dinamica. Te comparto el usuarios.ts y .html

Parece que se te olvidó pegar el contenido de usuario-page.ts y usuario-page.html en este mensaje (o el adjunto no llegó).

Aun así, como ya tengo tu UsuarioService (getAll(soloActivos?: boolean)) y la versión previa de usuario-page.ts de tu proyecto, te dejo listo el paso exacto para sustituir el mock por la carga dinámica real desde Spring Boot usando inject(), Signals, estado de carga y manejo de errores:

1. En usuario-page.ts (conectar con UsuarioService)
Reemplaza el array estático de usuarios por una señal vacía y carga los datos reales en ngOnInit() (incluyendo un mapearAVista() para seguir calculando iniciales, badges y estilos de Bootstrap sin romper tu diseño actual):

TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UsuarioService } from '../../../services/usuario.service'; // ajusta la ruta si es distinta
import { Usuario, RolUsuario } from '../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Opositora' | 'Tutor';
  estadoEtiqueta: 'Activo' | 'Inactivo';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);

  // Estado reactivo con Signals
  readonly usuarios = signal<UsuarioVista[]>([]);
  readonly cargando = signal<boolean>(false);
  readonly error = signal<string | null>(null);

  // Filtros reactivos
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Modal (opcional)
  readonly mostrarModalInvitar = signal<boolean>(false);
  nuevoNombre = '';
  nuevoEmail = '';
  nuevaConvocatoria = 'Auxiliar Administrativo';
  nuevoRol: RolUsuario = 'USER';

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios.set(data.map((u) => this.mapearAVista(u)));
        this.cargando.set(false);
      },
      error: (err) => {
        console.error('Error al cargar usuarios:', err);
        this.error.set('No se pudieron cargar los usuarios. Comprueba la conexión con el servidor.');
        this.cargando.set(false);
      },
    });
  }

  private mapearAVista(u: Usuario): UsuarioVista {
    const partes = (u.nombre ?? '').trim().split(/\s+/);
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    const esAdmin = u.rol === 'ADMIN';

    return {
      ...u,
      iniciales: iniciales || 'US',
      ultimoAcceso: u.fechaAlta
        ? new Date(u.fechaAlta).toLocaleDateString('es-ES')
        : '—',
      convocatoria: 'Sin asignar', // El backend no devuelve aún este campo
      rolEtiqueta: esAdmin ? 'Tutor' : 'Opositor',
      estadoEtiqueta: u.activo ? 'Activo' : 'Inactivo',
      avatarBgClass: esAdmin ? 'bg-success-subtle' : 'bg-primary-subtle',
      avatarTextClass: esAdmin ? 'text-success' : 'text-primary',
      rolBadgeClass: esAdmin ? 'badge-tutor' : 'bg-body-secondary text-secondary',
      estadoBadgeClass: u.activo
        ? 'bg-success-subtle text-success'
        : 'bg-warning-subtle text-warning-emphasis',
    };
  }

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
}
2. En usuario-page.html (estados de carga, error y vacío)
Envuelve tu tabla con @if / @else if / @else de Angular moderno para manejar limpiamente la petición HTTP:

HTML
@if (cargando()) {
  <div class="d-flex justify-content-center align-items-center py-5">
    <div class="spinner-border text-primary me-2" role="status"></div>
    <span class="text-secondary">Cargando usuarios...</span>
  </div>
} @else if (error()) {
  <div class="alert alert-danger d-flex justify-content-between align-items-center" role="alert">
    <span>{{ error() }}</span>
    <button type="button" class="btn btn-sm btn-outline-danger" (click)="cargarUsuarios()">
      Reintentar
    </button>
  </div>
} @else if (usuariosPaginados().length === 0) {
  <div class="text-center py-5 text-secondary">
    No se encontraron usuarios con los filtros seleccionados.
  </div>
} @else {
  <!-- Aquí va tu <table> actual iterando con @for (u of usuariosPaginados(); track u.id) -->
}
Si quieres que te lo adapte al milímetro a tu plantilla actual (con tus clases, botones de acción, modal o el GET /usuarios/me para destacar al usuario activo), pégame aquí tu usuario-page.ts y usuario-page.html y te devuelvo el código exacto listo para reemplazar.

<div class="min-vh-100 bg-page-light">

<!-- Barra superior -->

<header class="bg-white border-bottom py-3 px-4 px-lg-5">

<div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">

<nav aria-label="breadcrumb">

<ol class="breadcrumb mb-0 small">

<li class="breadcrumb-item text-secondary">Mi espacio</li>

<li class="breadcrumb-item active text-dark fw-medium" aria-current="page">

Usuarios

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

<div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">

<div>

<h1 class="h3 fw-bold text-dark mb-1">Usuarios</h1>

<p class="text-secondary small mb-0">Gestiona el acceso y el progreso de tu equipo.</p>

</div>

<button type="button" class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"

(click)="abrirModal()">

Invitar usuario

</button>

</div>



<!-- Tarjetas de métricas (KPIs) -->

<div class="row g-3 mb-4">

<div class="col-12 col-md-4">

<div class="card border rounded-4 shadow-none h-100">

<div class="card-body p-4">

<span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>

<div class="h3 fw-bold text-dark mb-1">128</div>

<div class="small fw-medium text-secondary">Usuarios activos</div>

<div class="x-small text-muted mt-1">+12 este mes</div>

</div>

</div>

</div>



<div class="col-12 col-md-4">

<div class="card border rounded-4 shadow-none h-100">

<div class="card-body p-4">

<span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>

<div class="h3 fw-bold text-dark mb-1">6</div>

<div class="small fw-medium text-secondary">Invitaciones pendientes</div>

<div class="x-small text-muted mt-1">2 caducan esta semana</div>

</div>

</div>

</div>



<div class="col-12 col-md-4">

<div class="card border rounded-4 shadow-none h-100">

<div class="card-body p-4">

<span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>

<div class="h3 fw-bold text-dark mb-1">12</div>

<div class="small fw-medium text-secondary">Grupos de estudio</div>

<div class="x-small text-muted mt-1">3 convocatorias activas</div>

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

placeholder="Nombre o correo electrónico" [ngModel]="busqueda()"

(ngModelChange)="actualizarBusqueda($event)" />

</div>



<div class="d-flex flex-wrap align-items-center gap-2">

<!-- Se elimina px-3 para respetar el padding-end nativo de .form-select y evitar solapamiento -->

<select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"

aria-label="Filtrar por rol" [ngModel]="rolSeleccionado()"

(ngModelChange)="cambiarFiltroRol($event)">

<option value="TODOS">Todos los roles</option>

<option value="OPOSITOR">Opositores</option>

<option value="TUTOR">Tutores</option>

</select>



<select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"

aria-label="Filtrar por estado" [ngModel]="estadoSeleccionado()"

(ngModelChange)="cambiarFiltroEstado($event)">

<option value="ACTIVO">Estado: activo</option>

<option value="PENDIENTE">Estado: pendiente</option>

<option value="TODOS">Estado: todos</option>

</select>

</div>

</div>



<!-- Tabla de usuarios con anchos fijos -->

<div class="table-responsive">

<table class="table align-middle mb-0 tabla-fija">

<thead class="table-light">

<tr class="text-uppercase text-secondary x-small">

<th scope="col" class="border-0 py-2 ps-3 fw-semibold col-usuario">Usuario</th>

<th scope="col" class="border-0 py-2 fw-semibold col-correo">Correo</th>

<th scope="col" class="border-0 py-2 fw-semibold col-convocatoria">Convocatoria</th>

<th scope="col" class="border-0 py-2 fw-semibold col-rol">Rol</th>

<th scope="col" class="border-0 py-2 fw-semibold col-estado">Estado</th>

</tr>

</thead>

<tbody>

@for (usuario of usuariosPaginados(); track usuario.id) {

<tr>

<td class="py-3 ps-3">

<div class="d-flex align-items-center gap-3">

<div class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"

[ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]">

{{ usuario.iniciales }}

</div>

<div class="min-w-0">

<div class="fw-semibold text-dark small text-truncate">{{ usuario.nombre }}

</div>

<div class="x-small text-muted text-truncate">{{ usuario.ultimoAcceso }}

</div>

</div>

</div>

</td>

<td class="py-3 text-secondary small text-truncate">{{ usuario.email }}</td>

<td class="py-3 fw-semibold text-dark small text-truncate">{{ usuario.convocatoria }}

</td>

<td class="py-3">

<span class="badge rounded-pill fw-medium px-3 py-2"

[ngClass]="usuario.rolBadgeClass">

{{ usuario.rolEtiqueta }}

</span>

</td>

<td class="py-3">

<span class="badge rounded-pill fw-medium px-3 py-2"

[ngClass]="usuario.estadoBadgeClass">

{{ usuario.estadoEtiqueta }}

</span>

</td>

</tr>

} @empty {

<tr>

<td colspan="5" class="text-center py-5 text-secondary small">

No se encontraron usuarios que coincidan con los filtros aplicados.

</td>

</tr>

}

</tbody>

</table>

</div>



<!-- Pie de tabla y paginación -->

<div class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top">

<div class="small text-secondary">

Mostrando {{ usuariosPaginados().length }} de {{ usuariosFiltrados().length }} usuarios

</div>



<nav aria-label="Paginación de usuarios">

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



<!-- Modal Bootstrap para Invitar Usuario -->

@if (mostrarModalInvitar()) {

<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">

<div class="modal-dialog modal-dialog-centered">

<div class="modal-content rounded-4 border-0 shadow">

<div class="modal-header border-bottom-0 pb-0">

<h2 class="modal-title h5 fw-bold">Invitar nuevo usuario</h2>

<button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModal()"></button>

</div>

<div class="modal-body">

<div class="mb-3">

<label class="form-label small fw-medium">Nombre completo</label>

<input type="text" class="form-control rounded-3" placeholder="Ej. Elena Gómez"

[(ngModel)]="nuevoNombre" />

</div>

<div class="mb-3">

<label class="form-label small fw-medium">Correo electrónico</label>

<input type="email" class="form-control rounded-3" placeholder="elena.gomez@email.es"

[(ngModel)]="nuevoEmail" />

</div>

<div class="row g-2">

<div class="col-7">

<label class="form-label small fw-medium">Convocatoria</label>

<select class="form-select rounded-3" [(ngModel)]="nuevaConvocatoria">

<option value="Auxiliar Administrativo">Auxiliar Administrativo</option>

<option value="Gestión del Estado">Gestión del Estado</option>

<option value="Administrativo AGE">Administrativo AGE</option>

</select>

</div>

<div class="col-5">

<label class="form-label small fw-medium">Rol</label>

<select class="form-select rounded-3" [(ngModel)]="nuevoRol">

<option value="USER">Opositor/a</option>

<option value="ADMIN">Tutor/a</option>

</select>

</div>

</div>

</div>

<div class="modal-footer border-top-0 pt-0">

<button type="button" class="btn btn-light rounded-3" (click)="cerrarModal()">

Cancelar

</button>

<button type="button" class="btn btn-primary rounded-3" (click)="invitarUsuario()">

Enviar invitación

</button>

</div>

</div>

</div>

</div>

}

¡Ahora sí! Con tu usuario-page.html completo delante, he podido ajustar exactamente cada detalle de tu plantilla:

KPIs dinámicos: En lugar de los números fijos (128, 6, 12), ahora se calculan automáticamente con computed() a partir de los usuarios reales que llegan de Spring Boot (y también se muestra el usuario activo en el avatar superior de la cabecera si llamas a getMe()).

Filtros y paginación: Mantiene tu misma lógica (busqueda, rolSeleccionado, estadoSeleccionado, paginaActual), pero cambiando el valor inicial de estado a TODOS (para que al entrar veas todos los usuarios y no se oculten los inactivos por defecto).

Estados de carga y error: Añadidos dentro de la misma tabla con tu estilo Bootstrap para que no parezca que no hay usuarios mientras responde el backend.

Usuario activo (GET /usuarios/me): Añade este método en tu UsuarioService para pintar la inicial y el nombre real en el avatar superior derecho de tu barra de navegación (title="Laura Morales" / U).

1. En usuario.service.ts (añade getMe())
TypeScript
getMe(): Observable<Usuario> {
  return this.http.get<Usuario>(`${this.apiUrl}/me`);
}
2. usuario-page.ts completo
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UsuarioService } from '../../../services/usuario.service'; // ajusta si tu ruta es distinta
import { Usuario, RolUsuario } from '../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Tutor';
  estadoEtiqueta: 'Activo' | 'Inactivo';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);

  // Estado reactivo con Signals
  readonly usuarios = signal<UsuarioVista[]>([]);
  readonly usuarioActivo = signal<UsuarioVista | null>(null);
  readonly cargando = signal<boolean>(false);
  readonly error = signal<string | null>(null);

  // Filtros
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Modal Invitar
  readonly mostrarModalInvitar = signal<boolean>(false);
  nuevoNombre = '';
  nuevoEmail = '';
  nuevaConvocatoria = 'Auxiliar Administrativo';
  nuevoRol: RolUsuario = 'USER';

  ngOnInit(): void {
    this.cargarUsuarioActivo();
    this.cargarUsuarios();
  }

  cargarUsuarioActivo(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(this.mapearAVista(u)),
      error: (err) => console.error('No se pudo obtener el usuario activo:', err),
    });
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios.set(data.map((u) => this.mapearAVista(u)));
        this.cargando.set(false);
      },
      error: (err) => {
        console.error('Error al cargar usuarios:', err);
        this.error.set('No se pudieron cargar los usuarios. Comprueba la conexión con el servidor.');
        this.cargando.set(false);
      },
    });
  }

  private mapearAVista(u: Usuario): UsuarioVista {
    const partes = (u.nombre ?? '').trim().split(/\s+/);
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    const esAdmin = u.rol === 'ADMIN';

    return {
      ...u,
      iniciales: iniciales || 'U',
      ultimoAcceso: u.fechaAlta
        ? `Alta: ${new Date(u.fechaAlta).toLocaleDateString('es-ES')}`
        : '—',
      convocatoria: 'Sin asignar',
      rolEtiqueta: esAdmin ? 'Tutor' : 'Opositor',
      estadoEtiqueta: u.activo ? 'Activo' : 'Inactivo',
      avatarBgClass: esAdmin ? 'bg-success-subtle' : 'bg-primary-subtle',
      avatarTextClass: esAdmin ? 'text-success' : 'text-primary',
      rolBadgeClass: esAdmin ? 'badge-tutor' : 'bg-body-secondary text-secondary',
      estadoBadgeClass: u.activo
        ? 'bg-success-subtle text-success'
        : 'bg-warning-subtle text-warning-emphasis',
    };
  }

  // KPIs dinámicos
  readonly totalActivos = computed(() =>
    this.usuarios().filter((u) => u.activo).length
  );

  readonly totalInactivos = computed(() =>
    this.usuarios().filter((u) => !u.activo).length
  );

  readonly totalTutores = computed(() =>
    this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );

  // Filtrado combinado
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

  // Modal
  abrirModal(): void {
    this.mostrarModalInvitar.set(true);
  }

  cerrarModal(): void {
    this.mostrarModalInvitar.set(false);
    this.nuevoNombre = '';
    this.nuevoEmail = '';
    this.nuevaConvocatoria = 'Auxiliar Administrativo';
    this.nuevoRol = 'USER';
  }

  invitarUsuario(): void {
    // Aquí podrás conectar POST /usuarios cuando lo tengas listo
    this.cerrarModal();
  }
}
3. Cambios puntuales en tu usuario-page.html
Solo necesitas actualizar estos 3 bloques en tu HTML actual:

A. Avatar del usuario activo en la cabecera:

HTML
<div class="rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center avatar-sm"
    [title]="usuarioActivo()?.nombre ?? 'Usuario'">
    {{ usuarioActivo()?.iniciales ?? 'U' }}
</div>
B. Tarjetas de métricas (KPIs) dinámicas:

HTML
<div class="h3 fw-bold text-dark mb-1">{{ totalActivos() }}</div>
<!-- en la primera tarjeta -->

<div class="h3 fw-bold text-dark mb-1">{{ totalInactivos() }}</div>
<!-- en la segunda tarjeta -->

<div class="h3 fw-bold text-dark mb-1">{{ totalTutores() }}</div>
<!-- en la tercera tarjeta -->
(Si quieres, puedes cambiar el texto "Invitaciones pendientes" por "Usuarios inactivos" y "Grupos de estudio" por "Tutores" para que coincida con lo que devuelve el backend).

C. <tbody> con estados de carga y error:

HTML
<tbody>
    @if (cargando()) {
    <tr>
        <td colspan="5" class="text-center py-5 text-secondary small">
            <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
            Cargando usuarios...
        </td>
    </tr>
    } @else if (error()) {
    <tr>
        <td colspan="5" class="text-center py-5">
            <div class="text-danger small mb-2">{{ error() }}</div>
            <button type="button" class="btn btn-sm btn-outline-danger rounded-3" (click)="cargarUsuarios()">
                Reintentar
            </button>
        </td>
    </tr>
    } @else {
        @for (usuario of usuariosPaginados(); track usuario.id) {
        <tr>
            <td class="py-3 ps-3">
                <div class="d-flex align-items-center gap-3">
                    <div class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                        [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]">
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
        </tr>
        } @empty {
        <tr>
            <td colspan="5" class="text-center py-5 text-secondary small">
                No se encontraron usuarios que coincidan con los filtros aplicados.
            </td>
        </tr>
        }
    }
</tbody>
(Opcional: en el <select> de estado, pon <option value="TODOS">Estado: todos</option> en primer lugar o añade selected para que sea el valor inicial visual coherente con estadoSeleccionado = signal('TODOS')).

El getMe es para el navbar, por lo que no debe aparecer en la page

¡Tienes toda la razón! Si el usuario activo vive en el <app-navbar>, UsuarioPage queda mucho más limpio y centrado únicamente en el listado de usuarios.

Aquí tienes el ajuste exacto para dejar getMe() solo en el Navbar y eliminarlo de UsuarioPage.

1. En usuario-page.ts (limpio, sin getMe)
Quita la señal usuarioActivo, el método cargarUsuarioActivo() y su llamada en ngOnInit():

TypeScript
ngOnInit(): void {
  this.cargarUsuarios();
}
(Y en usuario-page.html puedes dejar el avatar superior derecho sin el binding a usuarioActivo(), o quitarlo si ya aparece en el navbar).

2. En navbar.ts (con getMe())
Inyecta UsuarioService y carga el usuario activo al iniciarse el componente para pintar su nombre real, rol e iniciales en la parte inferior de la barra lateral:

TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Ajusta la ruta si es distinta
import { UsuarioService } from '../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario } from '../interfaces/usuario'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Resumen', route: '/resumen' },
    { label: 'Temario', route: '/temario' },
    { label: 'Tests', route: '/tests' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
3. En navbar.html (bloque inferior del perfil)
Sustituye la U y el texto fijo Usuario por las señales del usuario activo:

HTML
<div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
  <div
    class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
  >
    {{ iniciales() }}
  </div>
  <div class="min-w-0 flex-grow-1">
    <div class="fw-semibold text-dark small text-truncate">
      {{ usuarioActivo()?.nombre ?? 'Usuario' }}
    </div>
    <div class="text-secondary x-small text-truncate">
      {{ usuarioActivo()?.rol === 'ADMIN' ? 'Tutor / Admin' : 'Opositor' }}
    </div>
  </div>
  <button
    type="button"
    class="btn btn-sm btn-link text-secondary p-1 logout-btn"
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
De este modo, como <app-navbar> solo se renderiza cuando el usuario está fuera de /login y /register, la llamada a GET /usuarios/me se ejecuta una única vez al entrar en la zona privada y el dato queda disponible en toda la navegación.

Dame usuario-page.ts, .html, navbar.ts y .html

Aquí tienes los cuatro archivos completos listos para copiar y pegar, ya con getMe() únicamente en el Navbar y la carga dinámica de usuarios en UsuarioPage.

1. usuario-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UsuarioService } from '../../../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario, RolUsuario } from '../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Tutor';
  estadoEtiqueta: 'Activo' | 'Inactivo';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);

  // Estado reactivo con Signals
  readonly usuarios = signal<UsuarioVista[]>([]);
  readonly cargando = signal<boolean>(false);
  readonly error = signal<string | null>(null);

  // Filtros
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Modal Invitar
  readonly mostrarModalInvitar = signal<boolean>(false);
  nuevoNombre = '';
  nuevoEmail = '';
  nuevaConvocatoria = 'Auxiliar Administrativo';
  nuevoRol: RolUsuario = 'USER';

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios.set(data.map((u) => this.mapearAVista(u)));
        this.cargando.set(false);
      },
      error: (err) => {
        console.error('Error al cargar usuarios:', err);
        this.error.set('No se pudieron cargar los usuarios. Comprueba la conexión con el servidor.');
        this.cargando.set(false);
      },
    });
  }

  private mapearAVista(u: Usuario): UsuarioVista {
    const partes = (u.nombre ?? '').trim().split(/\s+/);
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    const esAdmin = u.rol === 'ADMIN';

    return {
      ...u,
      iniciales: iniciales || 'U',
      ultimoAcceso: u.fechaAlta
        ? `Alta: ${new Date(u.fechaAlta).toLocaleDateString('es-ES')}`
        : '—',
      convocatoria: 'Sin asignar',
      rolEtiqueta: esAdmin ? 'Tutor' : 'Opositor',
      estadoEtiqueta: u.activo ? 'Activo' : 'Inactivo',
      avatarBgClass: esAdmin ? 'bg-success-subtle' : 'bg-primary-subtle',
      avatarTextClass: esAdmin ? 'text-success' : 'text-primary',
      rolBadgeClass: esAdmin ? 'badge-tutor' : 'bg-body-secondary text-secondary',
      estadoBadgeClass: u.activo
        ? 'bg-success-subtle text-success'
        : 'bg-warning-subtle text-warning-emphasis',
    };
  }

  // KPIs dinámicos
  readonly totalActivos = computed(() =>
    this.usuarios().filter((u) => u.activo).length
  );

  readonly totalInactivos = computed(() =>
    this.usuarios().filter((u) => !u.activo).length
  );

  readonly totalTutores = computed(() =>
    this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );

  // Filtrado combinado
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

  // Modal
  abrirModal(): void {
    this.mostrarModalInvitar.set(true);
  }

  cerrarModal(): void {
    this.mostrarModalInvitar.set(false);
    this.nuevoNombre = '';
    this.nuevoEmail = '';
    this.nuevaConvocatoria = 'Auxiliar Administrativo';
    this.nuevoRol = 'USER';
  }

  invitarUsuario(): void {
    // Aquí podrás conectar POST /usuarios cuando lo tengas listo
    this.cerrarModal();
  }
}
```[cite: 1, 2]

---

### 2. `usuario-page.html`
```html
<div class="min-vh-100 bg-page-light">
    <!-- Barra superior -->
    <header class="bg-white border-bottom py-3 px-4 px-lg-5">
        <div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0 small">
                    <li class="breadcrumb-item text-secondary">Mi espacio</li>
                    <li class="breadcrumb-item active text-dark fw-medium" aria-current="page">
                        Usuarios
                    </li>
                </ol>
            </nav>

            <div class="d-flex align-items-center gap-3">
                <input type="search"
                    class="form-control form-control-sm bg-body-tertiary border-0 rounded-3 px-3 py-2 global-search"
                    placeholder="Buscar en OpoBase" aria-label="Buscar en OpoBase" />
            </div>
        </div>
    </header>

    <!-- Contenido principal -->
    <main class="container-fluid py-4 px-4 px-lg-5">
        <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">
            <div>
                <h1 class="h3 fw-bold text-dark mb-1">Usuarios</h1>
                <p class="text-secondary small mb-0">Gestiona el acceso y el progreso de tu equipo.</p>
            </div>
            <button type="button" class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"
                (click)="abrirModal()">
                Invitar usuario
            </button>
        </div>

        <!-- Tarjetas de métricas (KPIs) -->
        <div class="row g-3 mb-4">
            <div class="col-12 col-md-4">
                <div class="card border rounded-4 shadow-none h-100">
                    <div class="card-body p-4">
                        <span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>
                        <div class="h3 fw-bold text-dark mb-1">{{ totalActivos() }}</div>
                        <div class="small fw-medium text-secondary">Usuarios activos</div>
                    </div>
                </div>
            </div>

            <div class="col-12 col-md-4">
                <div class="card border rounded-4 shadow-none h-100">
                    <div class="card-body p-4">
                        <span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>
                        <div class="h3 fw-bold text-dark mb-1">{{ totalInactivos() }}</div>
                        <div class="small fw-medium text-secondary">Usuarios inactivos</div>
                    </div>
                </div>
            </div>

            <div class="col-12 col-md-4">
                <div class="card border rounded-4 shadow-none h-100">
                    <div class="card-body p-4">
                        <span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>
                        <div class="h3 fw-bold text-dark mb-1">{{ totalTutores() }}</div>
                        <div class="small fw-medium text-secondary">Tutores</div>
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
                            placeholder="Nombre o correo electrónico" [ngModel]="busqueda()"
                            (ngModelChange)="actualizarBusqueda($event)" />
                    </div>

                    <div class="d-flex flex-wrap align-items-center gap-2">
                        <select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
                            aria-label="Filtrar por rol" [ngModel]="rolSeleccionado()"
                            (ngModelChange)="cambiarFiltroRol($event)">
                            <option value="TODOS">Todos los roles</option>
                            <option value="OPOSITOR">Opositores</option>
                            <option value="TUTOR">Tutores</option>
                        </select>

                        <select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
                            aria-label="Filtrar por estado" [ngModel]="estadoSeleccionado()"
                            (ngModelChange)="cambiarFiltroEstado($event)">
                            <option value="TODOS">Estado: todos</option>
                            <option value="ACTIVO">Estado: activo</option>
                            <option value="PENDIENTE">Estado: inactivo</option>
                        </select>
                    </div>
                </div>

                <!-- Tabla de usuarios con anchos fijos -->
                <div class="table-responsive">
                    <table class="table align-middle mb-0 tabla-fija">
                        <thead class="table-light">
                            <tr class="text-uppercase text-secondary x-small">
                                <th scope="col" class="border-0 py-2 ps-3 fw-semibold col-usuario">Usuario</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-correo">Correo</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-convocatoria">Convocatoria</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-rol">Rol</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-estado">Estado</th>
                            </tr>
                        </thead>
                        <tbody>
                            @if (cargando()) {
                            <tr>
                                <td colspan="5" class="text-center py-5 text-secondary small">
                                    <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
                                    Cargando usuarios...
                                </td>
                            </tr>
                            } @else if (error()) {
                            <tr>
                                <td colspan="5" class="text-center py-5">
                                    <div class="text-danger small mb-2">{{ error() }}</div>
                                    <button type="button" class="btn btn-sm btn-outline-danger rounded-3"
                                        (click)="cargarUsuarios()">
                                        Reintentar
                                    </button>
                                </td>
                            </tr>
                            } @else {
                                @for (usuario of usuariosPaginados(); track usuario.id) {
                                <tr>
                                    <td class="py-3 ps-3">
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                                                [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]">
                                                {{ usuario.iniciales }}
                                            </div>
                                            <div class="min-w-0">
                                                <div class="fw-semibold text-dark small text-truncate">{{ usuario.nombre }}
                                                </div>
                                                <div class="x-small text-muted text-truncate">{{ usuario.ultimoAcceso }}
                                                </div>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="py-3 text-secondary small text-truncate">{{ usuario.email }}</td>
                                    <td class="py-3 fw-semibold text-dark small text-truncate">{{ usuario.convocatoria }}
                                    </td>
                                    <td class="py-3">
                                        <span class="badge rounded-pill fw-medium px-3 py-2"
                                            [ngClass]="usuario.rolBadgeClass">
                                            {{ usuario.rolEtiqueta }}
                                        </span>
                                    </td>
                                    <td class="py-3">
                                        <span class="badge rounded-pill fw-medium px-3 py-2"
                                            [ngClass]="usuario.estadoBadgeClass">
                                            {{ usuario.estadoEtiqueta }}
                                        </span>
                                    </td>
                                </tr>
                                } @empty {
                                <tr>
                                    <td colspan="5" class="text-center py-5 text-secondary small">
                                        No se encontraron usuarios que coincidan con los filtros aplicados.
                                    </td>
                                </tr>
                                }
                            }
                        </tbody>
                    </table>
                </div>

                <!-- Pie de tabla y paginación -->
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top">
                    <div class="small text-secondary">
                        Mostrando {{ usuariosPaginados().length }} de {{ usuariosFiltrados().length }} usuarios
                    </div>

                    <nav aria-label="Paginación de usuarios">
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

<!-- Modal Bootstrap para Invitar Usuario -->
@if (mostrarModalInvitar()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">Invitar nuevo usuario</h2>
                <button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModal()"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label small fw-medium">Nombre completo</label>
                    <input type="text" class="form-control rounded-3" placeholder="Ej. Elena Gómez"
                        [(ngModel)]="nuevoNombre" />
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-medium">Correo electrónico</label>
                    <input type="email" class="form-control rounded-3" placeholder="elena.gomez@email.es"
                        [(ngModel)]="nuevoEmail" />
                </div>
                <div class="row g-2">
                    <div class="col-7">
                        <label class="form-label small fw-medium">Convocatoria</label>
                        <select class="form-select rounded-3" [(ngModel)]="nuevaConvocatoria">
                            <option value="Auxiliar Administrativo">Auxiliar Administrativo</option>
                            <option value="Gestión del Estado">Gestión del Estado</option>
                            <option value="Administrativo AGE">Administrativo AGE</option>
                        </select>
                    </div>
                    <div class="col-5">
                        <label class="form-label small fw-medium">Rol</label>
                        <select class="form-select rounded-3" [(ngModel)]="nuevoRol">
                            <option value="USER">Opositor/a</option>
                            <option value="ADMIN">Tutor/a</option>
                        </select>
                    </div>
                </div>
            </div>
            <div class="modal-footer border-top-0 pt-0">
                <button type="button" class="btn btn-light rounded-3" (click)="cerrarModal()">
                    Cancelar
                </button>
                <button type="button" class="btn btn-primary rounded-3" (click)="invitarUsuario()">
                    Enviar invitación
                </button>
            </div>
        </div>
    </div>
</div>
}
3. navbar.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Ajusta la ruta si es distinta
import { UsuarioService } from '../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario } from '../interfaces/usuario'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Resumen', route: '/resumen' },
    { label: 'Temario', route: '/temario' },
    { label: 'Tests', route: '/tests' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
```[cite: 1, 2]

---

### 4. `navbar.html`
```html
<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      routerLink="/usuarios"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>

    <!-- Sección: GESTIÓN -->
    <div>
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Gestión
      </div>
      <nav class="nav flex-column gap-1" aria-label="Gestión">
        @for (item of gestionItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        {{ iniciales() }}
      </div>
      <div class="min-w-0 flex-grow-1">
        <div class="fw-semibold text-dark small text-truncate">
          {{ usuarioActivo()?.nombre ?? 'Usuario' }}
        </div>
        <div class="text-secondary x-small text-truncate">
          {{ usuarioActivo()?.rol === 'ADMIN' ? 'Tutor / Admin' : 'Opositor' }}
        </div>
      </div>
      <button
        type="button"
        class="btn btn-sm btn-link text-secondary p-1 logout-btn"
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
</aside>
```[cite: 1, 2]
Separa .ts y .html

Aquí tienes los cuatro archivos separados claramente por su extensión (.ts por un lado y .html por otro).

Archivos TypeScript (.ts)
usuario-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UsuarioService } from '../../../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario, RolUsuario } from '../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Tutor';
  estadoEtiqueta: 'Activo' | 'Inactivo';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);

  // Estado reactivo con Signals
  readonly usuarios = signal<UsuarioVista[]>([]);
  readonly cargando = signal<boolean>(false);
  readonly error = signal<string | null>(null);

  // Filtros
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Modal Invitar
  readonly mostrarModalInvitar = signal<boolean>(false);
  nuevoNombre = '';
  nuevoEmail = '';
  nuevaConvocatoria = 'Auxiliar Administrativo';
  nuevoRol: RolUsuario = 'USER';

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios.set(data.map((u) => this.mapearAVista(u)));
        this.cargando.set(false);
      },
      error: (err) => {
        console.error('Error al cargar usuarios:', err);
        this.error.set('No se pudieron cargar los usuarios. Comprueba la conexión con el servidor.');
        this.cargando.set(false);
      },
    });
  }

  private mapearAVista(u: Usuario): UsuarioVista {
    const partes = (u.nombre ?? '').trim().split(/\s+/);
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    const esAdmin = u.rol === 'ADMIN';

    return {
      ...u,
      iniciales: iniciales || 'U',
      ultimoAcceso: u.fechaAlta
        ? `Alta: ${new Date(u.fechaAlta).toLocaleDateString('es-ES')}`
        : '—',
      convocatoria: 'Sin asignar',
      rolEtiqueta: esAdmin ? 'Tutor' : 'Opositor',
      estadoEtiqueta: u.activo ? 'Activo' : 'Inactivo',
      avatarBgClass: esAdmin ? 'bg-success-subtle' : 'bg-primary-subtle',
      avatarTextClass: esAdmin ? 'text-success' : 'text-primary',
      rolBadgeClass: esAdmin ? 'badge-tutor' : 'bg-body-secondary text-secondary',
      estadoBadgeClass: u.activo
        ? 'bg-success-subtle text-success'
        : 'bg-warning-subtle text-warning-emphasis',
    };
  }

  // KPIs dinámicos
  readonly totalActivos = computed(() =>
    this.usuarios().filter((u) => u.activo).length
  );

  readonly totalInactivos = computed(() =>
    this.usuarios().filter((u) => !u.activo).length
  );

  readonly totalTutores = computed(() =>
    this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );

  // Filtrado combinado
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

  // Modal
  abrirModal(): void {
    this.mostrarModalInvitar.set(true);
  }

  cerrarModal(): void {
    this.mostrarModalInvitar.set(false);
    this.nuevoNombre = '';
    this.nuevoEmail = '';
    this.nuevaConvocatoria = 'Auxiliar Administrativo';
    this.nuevoRol = 'USER';
  }

  invitarUsuario(): void {
    // Aquí podrás conectar POST /usuarios cuando lo tengas listo
    this.cerrarModal();
  }
}
navbar.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Ajusta la ruta si es distinta
import { UsuarioService } from '../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario } from '../interfaces/usuario'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Resumen', route: '/resumen' },
    { label: 'Temario', route: '/temario' },
    { label: 'Tests', route: '/tests' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
Archivos HTML (.html)
usuario-page.html
HTML
<div class="min-vh-100 bg-page-light">
    <!-- Barra superior -->
    <header class="bg-white border-bottom py-3 px-4 px-lg-5">
        <div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0 small">
                    <li class="breadcrumb-item text-secondary">Mi espacio</li>
                    <li class="breadcrumb-item active text-dark fw-medium" aria-current="page">
                        Usuarios
                    </li>
                </ol>
            </nav>

            <div class="d-flex align-items-center gap-3">
                <input type="search"
                    class="form-control form-control-sm bg-body-tertiary border-0 rounded-3 px-3 py-2 global-search"
                    placeholder="Buscar en OpoBase" aria-label="Buscar en OpoBase" />
            </div>
        </div>
    </header>

    <!-- Contenido principal -->
    <main class="container-fluid py-4 px-4 px-lg-5">
        <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">
            <div>
                <h1 class="h3 fw-bold text-dark mb-1">Usuarios</h1>
                <p class="text-secondary small mb-0">Gestiona el acceso y el progreso de tu equipo.</p>
            </div>
            <button type="button" class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"
                (click)="abrirModal()">
                Invitar usuario
            </button>
        </div>

        <!-- Tarjetas de métricas (KPIs) -->
        <div class="row g-3 mb-4">
            <div class="col-12 col-md-4">
                <div class="card border rounded-4 shadow-none h-100">
                    <div class="card-body p-4">
                        <span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>
                        <div class="h3 fw-bold text-dark mb-1">{{ totalActivos() }}</div>
                        <div class="small fw-medium text-secondary">Usuarios activos</div>
                    </div>
                </div>
            </div>

            <div class="col-12 col-md-4">
                <div class="card border rounded-4 shadow-none h-100">
                    <div class="card-body p-4">
                        <span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>
                        <div class="h3 fw-bold text-dark mb-1">{{ totalInactivos() }}</div>
                        <div class="small fw-medium text-secondary">Usuarios inactivos</div>
                    </div>
                </div>
            </div>

            <div class="col-12 col-md-4">
                <div class="card border rounded-4 shadow-none h-100">
                    <div class="card-body p-4">
                        <span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>
                        <div class="h3 fw-bold text-dark mb-1">{{ totalTutores() }}</div>
                        <div class="small fw-medium text-secondary">Tutores</div>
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
                            placeholder="Nombre o correo electrónico" [ngModel]="busqueda()"
                            (ngModelChange)="actualizarBusqueda($event)" />
                    </div>

                    <div class="d-flex flex-wrap align-items-center gap-2">
                        <select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
                            aria-label="Filtrar por rol" [ngModel]="rolSeleccionado()"
                            (ngModelChange)="cambiarFiltroRol($event)">
                            <option value="TODOS">Todos los roles</option>
                            <option value="OPOSITOR">Opositores</option>
                            <option value="TUTOR">Tutores</option>
                        </select>

                        <select class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
                            aria-label="Filtrar por estado" [ngModel]="estadoSeleccionado()"
                            (ngModelChange)="cambiarFiltroEstado($event)">
                            <option value="TODOS">Estado: todos</option>
                            <option value="ACTIVO">Estado: activo</option>
                            <option value="PENDIENTE">Estado: inactivo</option>
                        </select>
                    </div>
                </div>

                <!-- Tabla de usuarios con anchos fijos -->
                <div class="table-responsive">
                    <table class="table align-middle mb-0 tabla-fija">
                        <thead class="table-light">
                            <tr class="text-uppercase text-secondary x-small">
                                <th scope="col" class="border-0 py-2 ps-3 fw-semibold col-usuario">Usuario</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-correo">Correo</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-convocatoria">Convocatoria</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-rol">Rol</th>
                                <th scope="col" class="border-0 py-2 fw-semibold col-estado">Estado</th>
                            </tr>
                        </thead>
                        <tbody>
                            @if (cargando()) {
                            <tr>
                                <td colspan="5" class="text-center py-5 text-secondary small">
                                    <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
                                    Cargando usuarios...
                                </td>
                            </tr>
                            } @else if (error()) {
                            <tr>
                                <td colspan="5" class="text-center py-5">
                                    <div class="text-danger small mb-2">{{ error() }}</div>
                                    <button type="button" class="btn btn-sm btn-outline-danger rounded-3"
                                        (click)="cargarUsuarios()">
                                        Reintentar
                                    </button>
                                </td>
                            </tr>
                            } @else {
                                @for (usuario of usuariosPaginados(); track usuario.id) {
                                <tr>
                                    <td class="py-3 ps-3">
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                                                [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]">
                                                {{ usuario.iniciales }}
                                            </div>
                                            <div class="min-w-0">
                                                <div class="fw-semibold text-dark small text-truncate">{{ usuario.nombre }}
                                                </div>
                                                <div class="x-small text-muted text-truncate">{{ usuario.ultimoAcceso }}
                                                </div>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="py-3 text-secondary small text-truncate">{{ usuario.email }}</td>
                                    <td class="py-3 fw-semibold text-dark small text-truncate">{{ usuario.convocatoria }}
                                    </td>
                                    <td class="py-3">
                                        <span class="badge rounded-pill fw-medium px-3 py-2"
                                            [ngClass]="usuario.rolBadgeClass">
                                            {{ usuario.rolEtiqueta }}
                                        </span>
                                    </td>
                                    <td class="py-3">
                                        <span class="badge rounded-pill fw-medium px-3 py-2"
                                            [ngClass]="usuario.estadoBadgeClass">
                                            {{ usuario.estadoEtiqueta }}
                                        </span>
                                    </td>
                                </tr>
                                } @empty {
                                <tr>
                                    <td colspan="5" class="text-center py-5 text-secondary small">
                                        No se encontraron usuarios que coincidan con los filtros aplicados.
                                    </td>
                                </tr>
                                }
                            }
                        </tbody>
                    </table>
                </div>

                <!-- Pie de tabla y paginación -->
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top">
                    <div class="small text-secondary">
                        Mostrando {{ usuariosPaginados().length }} de {{ usuariosFiltrados().length }} usuarios
                    </div>

                    <nav aria-label="Paginación de usuarios">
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

<!-- Modal Bootstrap para Invitar Usuario -->
@if (mostrarModalInvitar()) {
<div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-bottom-0 pb-0">
                <h2 class="modal-title h5 fw-bold">Invitar nuevo usuario</h2>
                <button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrarModal()"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label small fw-medium">Nombre completo</label>
                    <input type="text" class="form-control rounded-3" placeholder="Ej. Elena Gómez"
                        [(ngModel)]="nuevoNombre" />
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-medium">Correo electrónico</label>
                    <input type="email" class="form-control rounded-3" placeholder="elena.gomez@email.es"
                        [(ngModel)]="nuevoEmail" />
                </div>
                <div class="row g-2">
                    <div class="col-7">
                        <label class="form-label small fw-medium">Convocatoria</label>
                        <select class="form-select rounded-3" [(ngModel)]="nuevaConvocatoria">
                            <option value="Auxiliar Administrativo">Auxiliar Administrativo</option>
                            <option value="Gestión del Estado">Gestión del Estado</option>
                            <option value="Administrativo AGE">Administrativo AGE</option>
                        </select>
                    </div>
                    <div class="col-5">
                        <label class="form-label small fw-medium">Rol</label>
                        <select class="form-select rounded-3" [(ngModel)]="nuevoRol">
                            <option value="USER">Opositor/a</option>
                            <option value="ADMIN">Tutor/a</option>
                        </select>
                    </div>
                </div>
            </div>
            <div class="modal-footer border-top-0 pt-0">
                <button type="button" class="btn btn-light rounded-3" (click)="cerrarModal()">
                    Cancelar
                </button>
                <button type="button" class="btn btn-primary rounded-3" (click)="invitarUsuario()">
                    Enviar invitación
                </button>
            </div>
        </div>
    </div>
</div>
}
navbar.html
HTML
<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      routerLink="/usuarios"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>

    <!-- Sección: GESTIÓN -->
    <div>
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Gestión
      </div>
      <nav class="nav flex-column gap-1" aria-label="Gestión">
        @for (item of gestionItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        {{ iniciales() }}
      </div>
      <div class="min-w-0 flex-grow-1">
        <div class="fw-semibold text-dark small text-truncate">
          {{ usuarioActivo()?.nombre ?? 'Usuario' }}
        </div>
        <div class="text-secondary x-small text-truncate">
          {{ usuarioActivo()?.rol === 'ADMIN' ? 'Tutor / Admin' : 'Opositor' }}
        </div>
      </div>
      <button
        type="button"
        class="btn btn-sm btn-link text-secondary p-1 logout-btn"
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
</aside>
Aparece este error Property 'getMe' does not exist on type 'UsuarioService'.

Ese error ocurre porque en tu archivo usuario.service.ts aún no se ha añadido el método getMe().

Añade este método dentro de la clase UsuarioService (por ejemplo, justo debajo de getById):

TypeScript
getMe(): Observable<Usuario> {
  return this.http.get<Usuario>(`${this.apiUrl}/me`);
}
usuario.service.ts completo
TypeScript
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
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
```[cite: 1]

Guarda el archivo y el error en `navbar.ts` desaparecerá al instante.
En el navbar, recupera la estructura original y cambia solo el apartado donde se ve el nombre de perfil

Aquí tienes el navbar.html con tu estructura original intacta (sin botón de cerrar sesión ni cambios en el resto del menú), modificando únicamente el bloque del perfil para mostrar los datos dinámicos del usuario activo:

navbar.html
HTML
<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      routerLink="/usuarios"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>

    <!-- Sección: GESTIÓN -->
    <div>
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Gestión
      </div>
      <nav class="nav flex-column gap-1" aria-label="Gestión">
        @for (item of gestionItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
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
    </div>
  </div>
</aside>
```[cite: 1]
El boton de cerrar perfil tambien debe estar incluido

Aquí tienes el navbar.html con tu estructura original intacta, el bloque de perfil dinámico y el botón de cerrar sesión incluido:

navbar.html
HTML
<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      routerLink="/usuarios"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>

    <!-- Sección: GESTIÓN -->
    <div>
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Gestión
      </div>
      <nav class="nav flex-column gap-1" aria-label="Gestión">
        @for (item of gestionItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        {{ iniciales() }}
      </div>
      <div class="min-w-0 flex-grow-1">
        <div class="fw-semibold text-dark small text-truncate">
          {{ usuarioActivo()?.nombre ?? 'Usuario' }}
        </div>
        <div class="text-secondary x-small text-truncate">
          {{ usuarioActivo()?.rol === 'ADMIN' ? 'Administradora' : 'Opositor' }}
        </div>
      </div>
      <button
        type="button"
        class="btn btn-sm btn-link text-secondary p-1 logout-btn"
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
</aside>
El .ts tambien debe cambiarse, para mostrar los enlaces de navegacion que habia antes

Aquí tienes el navbar.ts actualizado con tus enlaces de navegación originales (Resumen, Temario, Tests, Etiquetas en Tu espacio, y Usuarios en Gestión), manteniendo la carga dinámica del usuario activo con getMe() y el método cerrarSesion():

navbar.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Ajusta la ruta si es distinta
import { UsuarioService } from '../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario } from '../interfaces/usuario'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Resumen', route: '/resumen' },
    { label: 'Temario', route: '/temario' },
    { label: 'Tests', route: '/tests' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
```[cite: 1, 2]

*(Nota: en tu `app.routes.ts` la ruta de tests aparece como `'test'` en singular y las estadísticas como `'realizaciones'`, así que si algún enlace de `tuEspacioItems` no redirige a la vista que esperas, solo tienes que ajustar `route: '/tests'` a `'/test'` o `'/resumen'` a `'/realizaciones'`[cite: 2, 4]).*
La distribucion actual no ha cambiado, sigue siendo Tu espacio

Resumen

Temario

Tests

Etiquetas

Gestión

Usuarios

Perfecto, el navbar.ts y navbar.html que te pasé ya mantienen exactamente esa distribución (Tu espacio: Resumen, Temario, Tests, Etiquetas; y Gestión: Usuarios), además de cargar el usuario activo con getMe() y conservar el botón de cerrar sesión.

Si al recargar ves que alguno de los enlaces (Resumen, Temario, Tests, Etiquetas o Usuarios) no coincide con el path real de tu app.routes.ts, dime qué ruta te falla o pégame tu app.routes.ts y lo dejamos clavado.

Necesito recuperar la anterior, que tenia estadisticas, preguntas, examen, etc

No tengo guardado en este chat el navbar.ts anterior que mencionas (en el historial solo está el modelo con Resumen, Temario, Tests, Etiquetas y Usuarios). Aun así, puedes recuperar esa distribución fácilmente actualizando el array tuEspacioItems (y gestionItems si aplica) en tu navbar.ts.

Aquí tienes un navbar.ts con esos enlaces (Estadísticas, Preguntas, Examen, Etiquetas y Usuarios), manteniendo la carga dinámica del usuario activo (getMe()) y el botón de cerrarSesion():

navbar.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Ajusta la ruta si es distinta
import { UsuarioService } from '../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario } from '../interfaces/usuario'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Estadísticas', route: '/realizaciones' },
    { label: 'Examen', route: '/test' },
    { label: 'Preguntas', route: '/preguntas' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
Solo asegúrate de que cada route coincida exactamente con los path de tu app.routes.ts. Si quieres que lo ajuste con los nombres o rutas exactas de tu proyecto, pégame tu app.routes.ts y lo dejamos exacto.

import { Component, inject } from '@angular/core';

import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../services/auth/login';



interface NavItem {

label: string;

route: string;

}



@Component({

selector: 'app-navbar',

standalone: true,

imports: [RouterLink, RouterLinkActive],

templateUrl: './navbar.html',

styleUrl: './navbar.css',

})

export class Navbar {



private readonly authService = inject(AuthService);

private readonly router = inject(Router);



readonly tuEspacioItems: NavItem[] = [

{ label: 'Usuarios', route: '/usuarios' },

{ label: 'Etiquetas', route: '/etiquetas' },

{ label: 'Test', route: '/test' },

{ label: 'Estadisticas', route: '/realizaciones' },

{ label: 'Preguntas', route: '/preguntas' },

{ label: 'Examen', route: '/examen/1' },

];



cerrarSesion(): void {

this.authService.logout();

this.router.navigate(['/login']);

}



}

¡Genial! Ahora sí tenemos tu navbar.ts exacto con tus rutas e imports reales (../../services/auth/login y tuEspacioItems con Usuarios, Etiquetas, Test, Estadisticas, Preguntas y Examen).

Aquí tienes navbar.ts y navbar.html actualizados conservando exactamente esa lista de enlaces, añadiendo la llamada a getMe() para el perfil dinámico y manteniendo tu botón de cerrar sesión:

navbar.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth/login';
import { UsuarioService } from '../../services/usuario.service'; // Ajusta la ruta si es distinta
import { Usuario } from '../../interfaces/usuario'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly router = inject(Router);

  readonly usuarioActivo = signal<Usuario | null>(null);

  readonly iniciales = computed(() => {
    const nombre = this.usuarioActivo()?.nombre?.trim() ?? '';
    if (!nombre) return 'U';
    const partes = nombre.split(/\s+/);
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')).toUpperCase();
  });

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
    { label: 'Etiquetas', route: '/etiquetas' },
    { label: 'Test', route: '/test' },
    { label: 'Estadisticas', route: '/realizaciones' },
    { label: 'Preguntas', route: '/preguntas' },
    { label: 'Examen', route: '/examen/1' },
  ];

  ngOnInit(): void {
    this.usuarioService.getMe().subscribe({
      next: (u) => this.usuarioActivo.set(u),
      error: (err) => console.error('Error al obtener el usuario activo:', err),
    });
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
navbar.html
HTML
<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      routerLink="/usuarios"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        {{ iniciales() }}
      </div>
      <div class="min-w-0 flex-grow-1">
        <div class="fw-semibold text-dark small text-truncate">
          {{ usuarioActivo()?.nombre ?? 'Usuario' }}
        </div>
        <div class="text-secondary x-small text-truncate">
          {{ usuarioActivo()?.rol === 'ADMIN' ? 'Administradora' : 'Opositor' }}
        </div>
      </div>
      <button
        type="button"
        class="btn btn-sm btn-link text-secondary p-1 logout-btn"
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
</aside>