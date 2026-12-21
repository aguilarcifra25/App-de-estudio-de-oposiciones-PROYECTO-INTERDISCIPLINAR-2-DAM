Toma el rol de un experto en Spring Bot y ayudame a crear el Controller y Service para borrar un usuario

Siguiendo las convenciones de tu proyecto (com.salesianos.dam.oposiciones, ResponseStatusException, @Transactional, rutas completas en UsuarioController sin @RequestMapping a nivel de clase y respuesta 204 No Content), aquí tienes lo que debes añadir para el borrado de usuarios (DELETE /usuarios/{id}), que ya encaja con el método delete(id) de tu UsuarioService en Angular.

1. Método en UsuarioService.java
Añade este método en com.salesianos.dam.oposiciones.service.UsuarioService. Comprueba primero si el usuario existe para devolver un 404 Not Found claro si el id no es válido, y luego lo elimina:

Java
@Transactional
public void eliminar(Long id) {
    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se ha encontrado ningún usuario con el id " + id
            ));

    usuarioRepository.delete(usuario);
}
2. Endpoint en UsuarioController.java
Añade el método @DeleteMapping en com.salesianos.dam.oposiciones.controller.UsuarioController devolviendo 204 No Content (el estándar REST para borrados sin cuerpo de respuesta):

Java
@DeleteMapping("/usuarios/{id}")
// @PreAuthorize("hasRole('ADMIN')") // Si también usas seguridad a nivel de método
public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    usuarioService.eliminar(id);
    return ResponseEntity.noContent().build();
}
(Asegúrate de importar org.springframework.web.bind.annotation.DeleteMapping;)

3. Seguridad y consideraciones
Permisos en SecurityConfig.java: Si ya tienes la regla general .requestMatchers("/usuarios/**").hasRole("ADMIN"), DELETE /usuarios/{id} quedará automáticamente restringido solo para administradores.

Evitar que un ADMIN se borre a sí mismo: Si quieres añadir esa protección extra, puedes pasar Authentication authentication al endpoint y validar en el servicio que usuario.getEmail().equalsIgnoreCase(authentication.getName()) no se cumpla, lanzando un HttpStatus.CONFLICT o HttpStatus.BAD_REQUEST.

Borrado físico vs. lógico: Como tu entidad Usuario ya tiene el campo activo, el código de arriba hace un borrado físico (delete). Si en el futuro el usuario tiene relaciones en base de datos (por ejemplo, preguntas, intentos o etiquetas creadas), cambiar usuarioRepository.delete(usuario) por un borrado lógico (usuario.setActivo(false)) evitará errores de integridad referencial.

Necesito que un usuario solo se pueda borrar a el mismo, que el admin@admin.com sea imborrable y que un admin pueda borrar a cualquiera

Siguiendo exactamente las convenciones y la protección EMAIL_ADMIN_PROTEGIDO que ya tienes en UsuarioService, lo más limpio y seguro es separar los dos casos (DELETE /usuarios/me y DELETE /usuarios/{id}), igual que hiciste con la actualización de perfil y usuarios:

1. En UsuarioService.java
Reutilizamos tu método privado validarUsuarioNoProtegido(usuario) para blindar admin@admin.com en ambos borrados:

Java
@Transactional
public void eliminarMiCuenta(String emailAutenticado) {
    Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            ));

    validarUsuarioNoProtegido(usuario);

    usuarioRepository.delete(usuario);
}

@Transactional
public void eliminarUsuario(Long id) {
    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se ha encontrado ningún usuario con el id " + id
            ));

    validarUsuarioNoProtegido(usuario);

    usuarioRepository.delete(usuario);
}
(Si admin@admin.com intenta borrarse a sí mismo o otro administrador intenta borrarlo por id, validarUsuarioNoProtegido(usuario) lanzará automáticamente un 403 Forbidden).

2. En UsuarioController.java
Añade los dos endpoints con ruta completa (sin @RequestMapping en la clase) devolviendo 204 No Content:

Java
@DeleteMapping("/usuarios/me")
public ResponseEntity<Void> eliminarMiCuenta(Authentication authentication) {
    usuarioService.eliminarMiCuenta(authentication.getName());
    return ResponseEntity.noContent().build();
}

@DeleteMapping("/usuarios/{id}")
public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
    usuarioService.eliminarUsuario(id);
    return ResponseEntity.noContent().build();
}
3. Regla en SecurityConfig.java
Añade la regla para DELETE /usuarios/me antes de .requestMatchers("/usuarios/**").hasRole("ADMIN"), igual que con GET, PUT y PATCH:

Java
.requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()
.requestMatchers(HttpMethod.PUT, "/usuarios/me").authenticated()
.requestMatchers(HttpMethod.PATCH, "/usuarios/me/password").authenticated()
.requestMatchers(HttpMethod.DELETE, "/usuarios/me").authenticated()
.requestMatchers("/usuarios/**").hasRole("ADMIN")
Detalle importante al probar en Angular
Cuando un usuario borre su propia cuenta (DELETE /usuarios/me), en Angular debes hacer logout (borrar el JWT de localStorage/sessionStorage) y redirigir a /login para no seguir enviando un token de un usuario que ya no existe en la base de datos.

Además, en usuario-perfil-page.html puedes envolver el botón de Eliminar cuenta con @if (!esAdminProtegido()) (reutilizando el computed que ya creaste) para que admin@admin.com ni siquiera vea esa opción en su perfil.

Ahora toma el rol de un experto en Angular y ayudame a implementar los nuevos cambios del back

Para conectar los dos nuevos endpoints del backend (DELETE /usuarios/me y DELETE /usuarios/{id}) manteniendo exactamente la arquitectura de tu proyecto (standalone, Signals, HttpErrorResponse, AuthService, Router y modales de Bootstrap 5 con @if), aquí tienes los cambios divididos por archivo.

1. En usuario.service.ts
Ya tienes delete(id: number) para que un ADMIN borre a cualquier usuario. Añade deleteMe() justo debajo de updateMe (o getMe):

TypeScript
deleteMe(): Observable<void> {
  return this.http.delete<void>(`${this.apiUrl}/me`);
}

delete(id: number): Observable<void> {
  return this.http.delete<void>(`${this.apiUrl}/${id}`);
}
2. En /perfil (UsuarioPerfilPage) — Borrar mi propia cuenta
Cuando un usuario borra su propia cuenta, además de confirmar con un modal, es clave ejecutar authService.logout() y redirigir a /login para limpiar el JWT.

En usuario-perfil-page.ts
Inyecta AuthService y Router (si no los tienes ya) y añade estas señales y métodos:

TypeScript
private readonly authService = inject(AuthService);
private readonly router = inject(Router);

// Señales para el modal de borrado
readonly mostrarModalEliminar = signal<boolean>(false);
readonly eliminando = signal<boolean>(false);
readonly errorEliminar = signal<string | null>(null);

// Oculta el botón si el usuario es el admin protegido
readonly esAdminProtegido = computed(
  () => this.usuario()?.email?.toLowerCase() === 'admin@admin.com'
);

abrirModalEliminar(): void {
  this.errorEliminar.set(null);
  this.mostrarModalEliminar.set(true);
}

cerrarModalEliminar(): void {
  if (this.eliminando()) return;
  this.mostrarModalEliminar.set(false);
  this.errorEliminar.set(null);
}

confirmarEliminarCuenta(): void {
  this.eliminando.set(true);
  this.errorEliminar.set(null);

  this.usuarioService.deleteMe().subscribe({
    next: () => {
      this.eliminando.set(false);
      this.mostrarModalEliminar.set(false);
      this.authService.logout();
      this.router.navigate(['/login']);
    },
    error: (err: HttpErrorResponse) => {
      this.eliminando.set(false);
      if (err.status === 403) {
        this.errorEliminar.set('Esta cuenta está protegida y no puede eliminarse.');
      } else {
        this.errorEliminar.set(
          err.error?.message ?? 'No se pudo eliminar tu cuenta. Inténtalo de nuevo.'
        );
      }
    },
  });
}
En usuario-perfil-page.html
Añade el botón (oculto para admin@admin.com) y el modal de confirmación:

HTML
@if (!esAdminProtegido()) {
  <button
    type="button"
    class="btn btn-outline-danger"
    (click)="abrirModalEliminar()"
  >
    Eliminar mi cuenta
  </button>
}

<!-- Modal de confirmación -->
@if (mostrarModalEliminar()) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title text-danger">Eliminar cuenta</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
            aria-label="Cerrar"
          ></button>
        </div>
        <div class="modal-body">
          <p class="mb-2">
            ¿Estás seguro de que quieres eliminar tu cuenta? Esta acción es permanente y cerrará tu sesión inmediatamente.
          </p>
          @if (errorEliminar()) {
            <div class="alert alert-danger py-2 mb-0 small">
              {{ errorEliminar() }}
            </div>
          }
        </div>
        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-outline-secondary"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-danger"
            (click)="confirmarEliminarCuenta()"
            [disabled]="eliminando()"
          >
            @if (eliminando()) {
              Eliminando...
            } @else {
              Sí, eliminar cuenta
            }
          </button>
        </div>
      </div>
    </div>
  </div>
}
3. En /usuarios (UsuarioPage) — Admin borra a cualquier usuario
En la tabla de administración, el ADMIN puede eliminar cualquier usuario excepto admin@admin.com.

En usuario-page.ts
Añade el estado y la lógica de borrado (actualizando la señal usuarios en memoria para no tener que recargar toda la lista si no quieres):

TypeScript
readonly usuarioAEliminar = signal<Usuario | null>(null);
readonly eliminando = signal<boolean>(false);
readonly errorEliminar = signal<string | null>(null);

esAdminProtegido(usuario: Usuario): boolean {
  return usuario.email.toLowerCase() === 'admin@admin.com';
}

abrirModalEliminar(usuario: Usuario): void {
  this.errorEliminar.set(null);
  this.usuarioAEliminar.set(usuario);
}

cerrarModalEliminar(): void {
  if (this.eliminando()) return;
  this.usuarioAEliminar.set(null);
  this.errorEliminar.set(null);
}

confirmarEliminarUsuario(): void {
  const usuario = this.usuarioAEliminar();
  if (!usuario) return;

  this.eliminando.set(true);
  this.errorEliminar.set(null);

  this.usuarioService.delete(usuario.id).subscribe({
    next: () => {
      this.usuarios.update((lista) => lista.filter((u) => u.id !== usuario.id));
      this.eliminando.set(false);
      this.usuarioAEliminar.set(null);
    },
    error: (err: HttpErrorResponse) => {
      this.eliminando.set(false);
      if (err.status === 403) {
        this.errorEliminar.set('El administrador principal no puede ser eliminado.');
      } else if (err.status === 404) {
        this.errorEliminar.set('El usuario ya no existe.');
      } else {
        this.errorEliminar.set(
          err.error?.message ?? 'No se pudo eliminar el usuario. Inténtalo de nuevo.'
        );
      }
    },
  });
}
En usuario-page.html
En la columna de acciones de cada fila de la tabla, muestra el botón Eliminar solo si no es admin@admin.com:

HTML
@if (!esAdminProtegido(usuario)) {
  <button
    type="button"
    class="btn btn-sm btn-outline-danger"
    (click)="abrirModalEliminar(usuario)"
  >
    Eliminar
  </button>
}
Y añade el modal al final de la plantilla:

HTML
@if (usuarioAEliminar(); as usuario) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title text-danger">Eliminar usuario</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
            aria-label="Cerrar"
          ></button>
        </div>
        <div class="modal-body">
          <p class="mb-2">
            ¿Estás seguro de que deseas eliminar al usuario
            <strong>{{ usuario.nombre }}</strong> ({{ usuario.email }})?
          </p>
          @if (errorEliminar()) {
            <div class="alert alert-danger py-2 mb-0 small">
              {{ errorEliminar() }}
            </div>
          }
        </div>
        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-outline-secondary"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-danger"
            (click)="confirmarEliminarUsuario()"
            [disabled]="eliminando()"
          >
            @if (eliminando()) {
              Eliminando...
            } @else {
              Eliminar usuario
            }
          </button>
        </div>
      </div>
    </div>
  </div>
}
¿Prefieres que el botón Eliminar en /usuarios esté directamente en la fila de la tabla o dentro del modal de Detalle que ya tienes?

dame solo archivos enteros

src/app/services/usuario.service.ts
TypeScript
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

  deleteMe(): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/me`);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
```[cite: 2]

---

### `src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.ts`

```typescript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { UsuarioService } from '../../../services/usuario.service';
import { AuthService } from '../../../services/auth.service';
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
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  // Estado del modal de eliminación de cuenta
  readonly mostrarModalEliminar = signal(false);
  readonly eliminando = signal(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  readonly esAdminProtegido = computed(
    () => this.usuario()?.email?.toLowerCase() === 'admin@admin.com'
  );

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

  abrirModalEliminar(): void {
    this.errorEliminar.set(null);
    this.mostrarModalEliminar.set(true);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.mostrarModalEliminar.set(false);
    this.errorEliminar.set(null);
  }

  confirmarEliminarCuenta(): void {
    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.usuarioService.deleteMe().subscribe({
      next: () => {
        this.eliminando.set(false);
        this.mostrarModalEliminar.set(false);
        this.authService.logout();
        this.router.navigate(['/login']);
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        if (err.status === 403) {
          this.errorEliminar.set('Esta cuenta está protegida y no puede eliminarse.');
        } else {
          this.errorEliminar.set(
            err.error?.message ?? 'No se pudo eliminar tu cuenta. Inténtalo de nuevo.'
          );
        }
      },
    });
  }
}
```[cite: 2, 7]
dame los archivos de usuario page

src/app/components/usuario/usuario-page/usuario-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { Usuario } from '../../../interfaces/usuario';

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);

  readonly usuarios = signal<Usuario[]>([]);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  // Filtros y búsqueda
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<'TODOS' | 'ADMIN' | 'USER'>('TODOS');
  readonly estadoSeleccionado = signal<'TODOS' | 'ACTIVOS' | 'INACTIVOS'>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly tamanoPagina = 10;

  // Modal editar usuario
  readonly usuarioAEditar = signal<Usuario | null>(null);
  readonly guardandoEdicion = signal<boolean>(false);
  readonly errorEdicion = signal<string | null>(null);

  // Modal eliminar usuario
  readonly usuarioAEliminar = signal<Usuario | null>(null);
  readonly eliminando = signal<boolean>(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly editarForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    rol: ['USER' as 'ADMIN' | 'USER', [Validators.required]],
  });

  // KPIs dinámicos
  readonly totalUsuarios = computed(() => this.usuarios().length);
  readonly totalAdmins = computed(
    () => this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );
  readonly totalActivos = computed(
    () => this.usuarios().filter((u) => u.activo).length
  );

  // Filtrado
  readonly usuariosFiltrados = computed(() => {
    const term = this.busqueda().trim().toLowerCase();
    const rol = this.rolSeleccionado();
    const estado = this.estadoSeleccionado();

    return this.usuarios().filter((u) => {
      const coincideTexto =
        !term ||
        u.nombre.toLowerCase().includes(term) ||
        u.email.toLowerCase().includes(term);
      const coincideRol = rol === 'TODOS' || u.rol === rol;
      const coincideEstado =
        estado === 'TODOS' ||
        (estado === 'ACTIVOS' && u.activo) ||
        (estado === 'INACTIVOS' && !u.activo);

      return coincideTexto && coincideRol && coincideEstado;
    });
  });

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.usuariosFiltrados().length / this.tamanoPagina))
  );

  readonly usuariosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.tamanoPagina;
    return this.usuariosFiltrados().slice(inicio, inicio + this.tamanoPagina);
  });

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.cargando.set(false);
        this.error.set(
          err.error?.message ?? 'No se pudo cargar la lista de usuarios.'
        );
      },
    });
  }

  esAdminProtegido(usuario: Usuario): boolean {
    return usuario.email.toLowerCase() === 'admin@admin.com';
  }

  obtenerIniciales(nombre: string): string {
    return (nombre || 'U')
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((p) => p[0].toUpperCase())
      .join('');
  }

  onBusquedaChange(event: Event): void {
    const valor = (event.target as HTMLInputElement).value;
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  onRolChange(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value as 'TODOS' | 'ADMIN' | 'USER';
    this.rolSeleccionado.set(valor);
    this.paginaActual.set(1);
  }

  onEstadoChange(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value as
      | 'TODOS'
      | 'ACTIVOS'
      | 'INACTIVOS';
    this.estadoSeleccionado.set(valor);
    this.paginaActual.set(1);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 1 || pagina > this.totalPaginas()) return;
    this.paginaActual.set(pagina);
  }

  toggleEstado(usuario: Usuario): void {
    if (this.esAdminProtegido(usuario)) return;

    this.usuarioService.toggleActivo(usuario.id, !usuario.activo).subscribe({
      next: (actualizado) => {
        this.usuarios.update((lista) =>
          lista.map((u) => (u.id === actualizado.id ? actualizado : u))
        );
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(
          err.error?.message ?? 'No se pudo cambiar el estado del usuario.'
        );
      },
    });
  }

  // --- Editar usuario ---
  abrirModalEditar(usuario: Usuario): void {
    this.errorEdicion.set(null);
    this.usuarioAEditar.set(usuario);
    this.editarForm.reset({
      nombre: usuario.nombre,
      email: usuario.email,
      rol: usuario.rol,
    });
  }

  cerrarModalEditar(): void {
    if (this.guardandoEdicion()) return;
    this.usuarioAEditar.set(null);
    this.errorEdicion.set(null);
  }

  guardarEdicion(): void {
    const usuario = this.usuarioAEditar();
    if (!usuario || this.editarForm.invalid) {
      this.editarForm.markAllAsTouched();
      return;
    }

    this.guardandoEdicion.set(true);
    this.errorEdicion.set(null);

    const payload = this.editarForm.getRawValue();

    this.usuarioService.update(usuario.id, payload).subscribe({
      next: (actualizado) => {
        this.usuarios.update((lista) =>
          lista.map((u) => (u.id === actualizado.id ? actualizado : u))
        );
        this.guardandoEdicion.set(false);
        this.usuarioAEditar.set(null);
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoEdicion.set(false);
        if (err.status === 403) {
          this.errorEdicion.set('El administrador principal no puede ser modificado.');
        } else if (err.status === 409) {
          this.errorEdicion.set(
            err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.'
          );
        } else {
          this.errorEdicion.set(
            err.error?.message ?? 'No se pudieron actualizar los datos del usuario.'
          );
        }
      },
    });
  }

  // --- Eliminar usuario ---
  abrirModalEliminar(usuario: Usuario): void {
    this.errorEliminar.set(null);
    this.usuarioAEliminar.set(usuario);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.usuarioAEliminar.set(null);
    this.errorEliminar.set(null);
  }

  confirmarEliminarUsuario(): void {
    const usuario = this.usuarioAEliminar();
    if (!usuario) return;

    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.usuarioService.delete(usuario.id).subscribe({
      next: () => {
        this.usuarios.update((lista) => lista.filter((u) => u.id !== usuario.id));
        this.eliminando.set(false);
        this.usuarioAEliminar.set(null);
        if (this.paginaActual() > this.totalPaginas()) {
          this.paginaActual.set(this.totalPaginas());
        }
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        if (err.status === 403) {
          this.errorEliminar.set('El administrador principal no puede ser eliminado.');
        } else if (err.status === 404) {
          this.errorEliminar.set('El usuario ya no existe.');
        } else {
          this.errorEliminar.set(
            err.error?.message ?? 'No se pudo eliminar el usuario. Inténtalo de nuevo.'
          );
        }
      },
    });
  }
}
```[cite: 3, 5, 6]

---

### `src/app/components/usuario/usuario-page/usuario-page.html`

```html
<div class="container py-4">
  <!-- Cabecera -->
  <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
    <div>
      <h1 class="h3 fw-bold text-dark mb-1">Gestión de usuarios</h1>
      <p class="text-secondary small mb-0">
        Administra las cuentas, roles y estados de acceso de la plataforma.
      </p>
    </div>
    <button
      type="button"
      class="btn btn-outline-secondary btn-sm"
      (click)="cargarUsuarios()"
      [disabled]="cargando()"
    >
      Actualizar
    </button>
  </div>

  <!-- KPIs -->
  <div class="row g-3 mb-4">
    <div class="col-12 col-md-4">
      <div class="card border-0 shadow-sm rounded-3 h-100">
        <div class="card-body">
          <div class="text-secondary small mb-1">Total usuarios</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalUsuarios() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-md-4">
      <div class="card border-0 shadow-sm rounded-3 h-100">
        <div class="card-body">
          <div class="text-secondary small mb-1">Administradores</div>
          <div class="h3 fw-bold text-primary mb-0">{{ totalAdmins() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-md-4">
      <div class="card border-0 shadow-sm rounded-3 h-100">
        <div class="card-body">
          <div class="text-secondary small mb-1">Usuarios activos</div>
          <div class="h3 fw-bold text-success mb-0">{{ totalActivos() }}</div>
        </div>
      </div>
    </div>
  </div>

  <!-- Filtros -->
  <div class="card border-0 shadow-sm rounded-3 mb-4">
    <div class="card-body">
      <div class="row g-3">
        <div class="col-12 col-md-6">
          <input
            type="text"
            class="form-control"
            placeholder="Buscar por nombre o correo..."
            [value]="busqueda()"
            (input)="onBusquedaChange($event)"
          />
        </div>
        <div class="col-6 col-md-3">
          <select
            class="form-select"
            [value]="rolSeleccionado()"
            (change)="onRolChange($event)"
          >
            <option value="TODOS">Todos los roles</option>
            <option value="ADMIN">Administradores</option>
            <option value="USER">Usuarios</option>
          </select>
        </div>
        <div class="col-6 col-md-3">
          <select
            class="form-select"
            [value]="estadoSeleccionado()"
            (change)="onEstadoChange($event)"
          >
            <option value="TODOS">Todos los estados</option>
            <option value="ACTIVOS">Activos</option>
            <option value="INACTIVOS">Inactivos</option>
          </select>
        </div>
      </div>
    </div>
  </div>

  <!-- Mensaje de error global -->
  @if (error()) {
    <div class="alert alert-danger d-flex justify-content-between align-items-center" role="alert">
      <span>{{ error() }}</span>
      <button type="button" class="btn-close" (click)="error.set(null)" aria-label="Cerrar"></button>
    </div>
  }

  <!-- Tabla de usuarios -->
  <div class="card border-0 shadow-sm rounded-3">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
          <tr>
            <th class="ps-4">Usuario</th>
            <th>Rol</th>
            <th>Estado</th>
            <th class="text-end pe-4">Acciones</th>
          </tr>
        </thead>
        <tbody>
          @if (cargando()) {
            <tr>
              <td colspan="4" class="text-center py-5 text-secondary">
                <div class="spinner-border spinner-border-sm me-2" role="status"></div>
                Cargando usuarios...
              </td>
            </tr>
          } @else if (usuariosPaginados().length === 0) {
            <tr>
              <td colspan="4" class="text-center py-5 text-secondary">
                No se encontraron usuarios con los filtros aplicados.
              </td>
            </tr>
          } @else {
            @for (usuario of usuariosPaginados(); track usuario.id) {
              <tr>
                <td class="ps-4">
                  <div class="d-flex align-items-center gap-3">
                    <div
                      class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center avatar-circle"
                    >
                      {{ obtenerIniciales(usuario.nombre) }}
                    </div>
                    <div>
                      <div class="fw-semibold text-dark">
                        {{ usuario.nombre }}
                        @if (esAdminProtegido(usuario)) {
                          <span class="badge text-bg-dark ms-1">Principal</span>
                        }
                      </div>
                      <div class="text-secondary small">{{ usuario.email }}</div>
                    </div>
                  </div>
                </td>
                <td>
                  <span
                    class="badge rounded-pill"
                    [class.text-bg-primary]="usuario.rol === 'ADMIN'"
                    [class.text-bg-secondary]="usuario.rol !== 'ADMIN'"
                  >
                    {{ usuario.rol === 'ADMIN' ? 'Administrador' : 'Usuario' }}
                  </span>
                </td>
                <td>
                  <span
                    class="badge rounded-pill"
                    [class.text-bg-success]="usuario.activo"
                    [class.text-bg-danger]="!usuario.activo"
                  >
                    {{ usuario.activo ? 'Activo' : 'Inactivo' }}
                  </span>
                </td>
                <td class="text-end pe-4">
                  <div class="d-inline-flex gap-2">
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-primary"
                      (click)="abrirModalEditar(usuario)"
                      [disabled]="esAdminProtegido(usuario)"
                    >
                      Cambiar datos
                    </button>
                    @if (!esAdminProtegido(usuario)) {
                      <button
                        type="button"
                        class="btn btn-sm btn-outline-secondary"
                        (click)="toggleEstado(usuario)"
                      >
                        {{ usuario.activo ? 'Desactivar' : 'Activar' }}
                      </button>
                      <button
                        type="button"
                        class="btn btn-sm btn-outline-danger"
                        (click)="abrirModalEliminar(usuario)"
                      >
                        Eliminar
                      </button>
                    }
                  </div>
                </td>
              </tr>
            }
          }
        </tbody>
      </table>
    </div>

    <!-- Paginación -->
    @if (!cargando() && totalPaginas() > 1) {
      <div class="card-footer bg-white border-top d-flex justify-content-between align-items-center py-3">
        <span class="text-secondary small">
          Página {{ paginaActual() }} de {{ totalPaginas() }}
        </span>
        <div class="btn-group btn-group-sm">
          <button
            type="button"
            class="btn btn-outline-secondary"
            [disabled]="paginaActual() === 1"
            (click)="cambiarPagina(paginaActual() - 1)"
          >
            Anterior
          </button>
          <button
            type="button"
            class="btn btn-outline-secondary"
            [disabled]="paginaActual() === totalPaginas()"
            (click)="cambiarPagina(paginaActual() + 1)"
          >
            Siguiente
          </button>
        </div>
      </div>
    }
  </div>
</div>

<!-- Modal editar usuario -->
@if (usuarioAEditar(); as usuario) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Cambiar datos de usuario</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEditar()"
            [disabled]="guardandoEdicion()"
            aria-label="Cerrar"
          ></button>
        </div>
        <form [formGroup]="editarForm" (ngSubmit)="guardarEdicion()">
          <div class="modal-body">
            @if (errorEdicion()) {
              <div class="alert alert-danger py-2 small">{{ errorEdicion() }}</div>
            }

            <div class="mb-3">
              <label for="edit-nombre" class="form-label">Nombre</label>
              <input
                id="edit-nombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="editarForm.controls.nombre.touched && editarForm.controls.nombre.invalid"
              />
              <div class="invalid-feedback">El nombre es obligatorio.</div>
            </div>

            <div class="mb-3">
              <label for="edit-email" class="form-label">Correo electrónico</label>
              <input
                id="edit-email"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="editarForm.controls.email.touched && editarForm.controls.email.invalid"
              />
              <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
            </div>

            <div class="mb-0">
              <label for="edit-rol" class="form-label">Rol</label>
              <select id="edit-rol" class="form-select" formControlName="rol">
                <option value="USER">Usuario</option>
                <option value="ADMIN">Administrador</option>
              </select>
            </div>
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-outline-secondary"
              (click)="cerrarModalEditar()"
              [disabled]="guardandoEdicion()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary"
              [disabled]="guardandoEdicion()"
            >
              @if (guardandoEdicion()) {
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

<!-- Modal eliminar usuario -->
@if (usuarioAEliminar(); as usuario) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title text-danger">Eliminar usuario</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
            aria-label="Cerrar"
          ></button>
        </div>
        <div class="modal-body">
          <p class="mb-2">
            ¿Estás seguro de que deseas eliminar al usuario
            <strong>{{ usuario.nombre }}</strong> ({{ usuario.email }})?
          </p>
          @if (errorEliminar()) {
            <div class="alert alert-danger py-2 mb-0 small">
              {{ errorEliminar() }}
            </div>
          }
        </div>
        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-outline-secondary"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-danger"
            (click)="confirmarEliminarUsuario()"
            [disabled]="eliminando()"
          >
            @if (eliminando()) {
              Eliminando...
            } @else {
              Eliminar usuario
            }
          </button>
        </div>
      </div>
    </div>
  </div>
}
```[cite: 3, 5, 6]

---

### `src/app/components/usuario/usuario-page/usuario-page.css`

```css
.avatar-circle {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  font-size: 0.875rem;
}
```[cite: 3]
Desde tu perfil debes poder borrar tu cuenta

Aquí tienes los archivos completos de usuario-perfil-page para que desde la pestaña Mis datos el usuario pueda borrar su propia cuenta (ocultando el botón si es admin@admin.com).

src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { UsuarioService } from '../../../services/usuario.service';
import { AuthService } from '../../../services/auth.service';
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
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  // Estado del modal de eliminación de cuenta
  readonly mostrarModalEliminar = signal(false);
  readonly eliminando = signal(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  readonly esAdminProtegido = computed(
    () => this.usuario()?.email?.toLowerCase() === 'admin@admin.com'
  );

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

  abrirModalEliminar(): void {
    this.errorEliminar.set(null);
    this.mostrarModalEliminar.set(true);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.mostrarModalEliminar.set(false);
    this.errorEliminar.set(null);
  }

  confirmarEliminarCuenta(): void {
    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.usuarioService.deleteMe().subscribe({
      next: () => {
        this.eliminando.set(false);
        this.mostrarModalEliminar.set(false);
        this.authService.logout();
        this.router.navigate(['/login']);
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        if (err.status === 403) {
          this.errorEliminar.set('Esta cuenta está protegida y no puede eliminarse.');
        } else {
          this.errorEliminar.set(
            err.error?.message ?? 'No se pudo eliminar tu cuenta. Inténtalo de nuevo.'
          );
        }
      },
    });
  }
}
```[cite: 2, 3, 4]

---

### `src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.html`

```html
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
        Mis datos
      </button>
    </li>
  </ul>

  <!-- Contenido de pestañas -->
  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
  } @else {
    @if (exitoPerfil()) {
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        {{ exitoPerfil() }}
        <button
          type="button"
          class="btn-close"
          (click)="exitoPerfil.set(null)"
          aria-label="Cerrar"
        ></button>
      </div>
    }

    <div class="card border-0 shadow-sm rounded-3">
      <div class="card-body p-4">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="text-secondary small">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small d-block">Contraseña</label>
            <div class="d-flex align-items-center gap-2">
              <span class="fw-semibold text-dark">{{ passwordEnmascarada() }}</span>
              <button
                type="button"
                class="btn btn-sm btn-outline-secondary"
                (click)="abrirModalPassword()"
              >
                Cambiar
              </button>
            </div>
          </div>

          @if (!esAdminProtegido()) {
            <div class="col-12 pt-2 d-flex flex-wrap gap-2">
              <button
                type="button"
                class="btn btn-sm btn-outline-primary rounded-3"
                (click)="abrirModalEditar()"
              >
                Editar datos
              </button>
              <button
                type="button"
                class="btn btn-sm btn-outline-danger rounded-3"
                (click)="abrirModalEliminar()"
              >
                Eliminar cuenta
              </button>
            </div>
          }
        </div>
      </div>
    </div>
  }
</div>

<!-- Modal editar perfil -->
@if (mostrarModalEditar()) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Editar datos</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEditar()"
            [disabled]="guardandoPerfil()"
            aria-label="Cerrar"
          ></button>
        </div>
        <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
          <div class="modal-body">
            @if (errorPerfil()) {
              <div class="alert alert-danger py-2 small">{{ errorPerfil() }}</div>
            }

            <div class="mb-3">
              <label for="perfil-nombre" class="form-label">Nombre</label>
              <input
                id="perfil-nombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="
                  perfilForm.controls.nombre.touched && perfilForm.controls.nombre.invalid
                "
              />
              <div class="invalid-feedback">El nombre es obligatorio.</div>
            </div>

            <div class="mb-0">
              <label for="perfil-email" class="form-label">Correo electrónico</label>
              <input
                id="perfil-email"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="
                  perfilForm.controls.email.touched && perfilForm.controls.email.invalid
                "
              />
              <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
            </div>
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-outline-secondary"
              (click)="cerrarModalEditar()"
              [disabled]="guardandoPerfil()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary"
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

<!-- Modal cambiar contraseña -->
@if (mostrarModalPassword()) {
  <app-cambiar-password (cerrar)="cerrarModalPassword()" />
}

<!-- Modal eliminar cuenta -->
@if (mostrarModalEliminar()) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title text-danger">Eliminar cuenta</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
            aria-label="Cerrar"
          ></button>
        </div>
        <div class="modal-body">
          <p class="mb-2">
            ¿Estás seguro de que quieres eliminar tu cuenta? Esta acción es permanente y
            cerrará tu sesión inmediatamente.
          </p>
          @if (errorEliminar()) {
            <div class="alert alert-danger py-2 mb-0 small">
              {{ errorEliminar() }}
            </div>
          }
        </div>
        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-outline-secondary"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-danger"
            (click)="confirmarEliminarCuenta()"
            [disabled]="eliminando()"
          >
            @if (eliminando()) {
              Eliminando...
            } @else {
              Sí, eliminar cuenta
            }
          </button>
        </div>
      </div>
    </div>
  </div>
}
```[cite: 2, 3]
mandamelo por separado, para copiar y pegar cada archivo

Aquí tienes los dos archivos por separado, listos para copiar y pegar.

1. src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { UsuarioService } from '../../../services/usuario.service';
import { AuthService } from '../../../services/auth.service';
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
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly usuario = signal<Usuario | null>(null);
  readonly pestanaActiva = signal<'ESTADISTICAS' | 'DATOS'>('ESTADISTICAS');
  readonly mostrarModalPassword = signal(false);

  // Estado del modal de edición de perfil
  readonly mostrarModalEditar = signal(false);
  readonly guardandoPerfil = signal(false);
  readonly errorPerfil = signal<string | null>(null);
  readonly exitoPerfil = signal<string | null>(null);

  // Estado del modal de eliminación de cuenta
  readonly mostrarModalEliminar = signal(false);
  readonly eliminando = signal(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly perfilForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
  });

  readonly passwordEnmascarada = computed(() => {
    const primeraLetra = this.usuario()?.nombre?.charAt(0) ?? '*';
    return `${primeraLetra}**********`;
  });

  readonly esAdminProtegido = computed(
    () => this.usuario()?.email?.toLowerCase() === 'admin@admin.com'
  );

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

  abrirModalEliminar(): void {
    this.errorEliminar.set(null);
    this.mostrarModalEliminar.set(true);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.mostrarModalEliminar.set(false);
    this.errorEliminar.set(null);
  }

  confirmarEliminarCuenta(): void {
    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.usuarioService.deleteMe().subscribe({
      next: () => {
        this.eliminando.set(false);
        this.mostrarModalEliminar.set(false);
        this.authService.logout();
        this.router.navigate(['/login']);
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        if (err.status === 403) {
          this.errorEliminar.set('Esta cuenta está protegida y no puede eliminarse.');
        } else {
          this.errorEliminar.set(
            err.error?.message ?? 'No se pudo eliminar tu cuenta. Inténtalo de nuevo.'
          );
        }
      },
    });
  }
}
2. src/app/components/usuario/usuario-perfil-page/usuario-perfil-page.html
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
        Mis datos
      </button>
    </li>
  </ul>

  <!-- Contenido de pestañas -->
  @if (pestanaActiva() === 'ESTADISTICAS') {
    <app-panel-estadisticas-page />
  } @else {
    @if (exitoPerfil()) {
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        {{ exitoPerfil() }}
        <button
          type="button"
          class="btn-close"
          (click)="exitoPerfil.set(null)"
          aria-label="Cerrar"
        ></button>
      </div>
    }

    <div class="card border-0 shadow-sm rounded-3">
      <div class="card-body p-4">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="text-secondary small">Nombre</label>
            <div class="fw-semibold text-dark">{{ usuario()?.nombre }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small">Correo electrónico</label>
            <div class="fw-semibold text-dark">{{ usuario()?.email }}</div>
          </div>
          <div class="col-md-6">
            <label class="text-secondary small d-block">Contraseña</label>
            <div class="d-flex align-items-center gap-2">
              <span class="fw-semibold text-dark">{{ passwordEnmascarada() }}</span>
              <button
                type="button"
                class="btn btn-sm btn-outline-secondary"
                (click)="abrirModalPassword()"
              >
                Cambiar
              </button>
            </div>
          </div>

          @if (!esAdminProtegido()) {
            <div class="col-12 pt-2 d-flex flex-wrap gap-2">
              <button
                type="button"
                class="btn btn-sm btn-outline-primary rounded-3"
                (click)="abrirModalEditar()"
              >
                Editar datos
              </button>
              <button
                type="button"
                class="btn btn-sm btn-outline-danger rounded-3"
                (click)="abrirModalEliminar()"
              >
                Eliminar cuenta
              </button>
            </div>
          }
        </div>
      </div>
    </div>
  }
</div>

<!-- Modal editar perfil -->
@if (mostrarModalEditar()) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Editar datos</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEditar()"
            [disabled]="guardandoPerfil()"
            aria-label="Cerrar"
          ></button>
        </div>
        <form [formGroup]="perfilForm" (ngSubmit)="guardarPerfil()">
          <div class="modal-body">
            @if (errorPerfil()) {
              <div class="alert alert-danger py-2 small">{{ errorPerfil() }}</div>
            }

            <div class="mb-3">
              <label for="perfil-nombre" class="form-label">Nombre</label>
              <input
                id="perfil-nombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="
                  perfilForm.controls.nombre.touched && perfilForm.controls.nombre.invalid
                "
              />
              <div class="invalid-feedback">El nombre es obligatorio.</div>
            </div>

            <div class="mb-0">
              <label for="perfil-email" class="form-label">Correo electrónico</label>
              <input
                id="perfil-email"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="
                  perfilForm.controls.email.touched && perfilForm.controls.email.invalid
                "
              />
              <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
            </div>
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-outline-secondary"
              (click)="cerrarModalEditar()"
              [disabled]="guardandoPerfil()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary"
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

<!-- Modal cambiar contraseña -->
@if (mostrarModalPassword()) {
  <app-cambiar-password (cerrar)="cerrarModalPassword()" />
}

<!-- Modal eliminar cuenta -->
@if (mostrarModalEliminar()) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title text-danger">Eliminar cuenta</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
            aria-label="Cerrar"
          ></button>
        </div>
        <div class="modal-body">
          <p class="mb-2">
            ¿Estás seguro de que quieres eliminar tu cuenta? Esta acción es permanente y
            cerrará tu sesión inmediatamente.
          </p>
          @if (errorEliminar()) {
            <div class="alert alert-danger py-2 mb-0 small">
              {{ errorEliminar() }}
            </div>
          }
        </div>
        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-outline-secondary"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-danger"
            (click)="confirmarEliminarCuenta()"
            [disabled]="eliminando()"
          >
            @if (eliminando()) {
              Eliminando...
            } @else {
              Sí, eliminar cuenta
            }
          </button>
        </div>
      </div>
    </div>
  </div>
}
Me esta dando fallo cambiar el estado de un usuario equest URL

http://localhost:8080/usuarios/2/estado

Request method

PATCH

Status code

404 Not Found

El error 404 Not Found en PATCH http://localhost:8080/usuarios/2/estado ocurre porque ese endpoint no existe en tu UsuarioController.java.

En tu controlador actual solo tienes GET, POST, PUT /usuarios/{id} y PATCH /usuarios/me/password, pero falta el @PatchMapping("/usuarios/{id}/estado") que está llamando toggleActivo() desde usuario.service.ts en Angular.

1. Crea el DTO EstadoUsuarioRequest.java
En com.salesianos.dam.oposiciones.dto.usuario:

Java
package com.salesianos.dam.oposiciones.dto.usuario;

import jakarta.validation.constraints.NotNull;

public record EstadoUsuarioRequest(
        @NotNull(message = "El estado activo es obligatorio")
        Boolean activo
) {}
2. Añade el método en UsuarioService.java
En com.salesianos.dam.oposiciones.service.UsuarioService, reutilizando tu protección validarUsuarioNoProtegido(usuario):

Java
@Transactional
public UsuarioResponse cambiarEstado(Long id, Boolean activo) {
    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se ha encontrado ningún usuario con el id " + id
            ));

    validarUsuarioNoProtegido(usuario);

    usuario.setActivo(activo);
    return UsuarioResponse.fromEntity(usuarioRepository.save(usuario));
}
3. Añade el endpoint en UsuarioController.java
En com.salesianos.dam.oposiciones.controller.UsuarioController (con la ruta completa, sin @RequestMapping a nivel de clase, igual que tus demás métodos):

Java
@PatchMapping("/usuarios/{id}/estado")
public ResponseEntity<UsuarioResponse> cambiarEstado(
        @PathVariable Long id,
        @Valid @RequestBody EstadoUsuarioRequest request) {
    return ResponseEntity.ok(usuarioService.cambiarEstado(id, request.activo()));
}
(No olvides importar com.salesianos.dam.oposiciones.dto.usuario.EstadoUsuarioRequest;)

4. Reinicia Spring Boot
Con esto ya quedará cubierto automáticamente por tu regla .requestMatchers("/usuarios/**").hasRole("ADMIN") en SecurityConfig.java y el botón Activar/Desactivar de Angular funcionará sin errores.

Porque no metemos eso en el mismo modal de actualizar, estaba asi antes

Has parado esta respuesta
Metelo en el mismo modal de actualizar como estaba antes

Tienes toda la razón: es mucho más limpio y así no hace falta crear el endpoint PATCH /usuarios/{id}/estado porque todo se actualiza en el mismo PUT /usuarios/{id} dentro del modal de editar/cambiar datos.

Aquí tienes los archivos completos de usuario-page con el campo activo integrado dentro del modal de edición y el botón separado de Activar/Desactivar eliminado de la tabla.

1. src/app/components/usuario/usuario-page/usuario-page.ts
TypeScript
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario.service';
import { Usuario } from '../../../interfaces/usuario';

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly usuarioService = inject(UsuarioService);

  readonly usuarios = signal<Usuario[]>([]);
  readonly cargando = signal<boolean>(true);
  readonly error = signal<string | null>(null);

  // Filtros y búsqueda
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<'TODOS' | 'ADMIN' | 'USER'>('TODOS');
  readonly estadoSeleccionado = signal<'TODOS' | 'ACTIVOS' | 'INACTIVOS'>('TODOS');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly tamanoPagina = 10;

  // Modal editar usuario
  readonly usuarioAEditar = signal<Usuario | null>(null);
  readonly guardandoEdicion = signal<boolean>(false);
  readonly errorEdicion = signal<string | null>(null);

  // Modal eliminar usuario
  readonly usuarioAEliminar = signal<Usuario | null>(null);
  readonly eliminando = signal<boolean>(false);
  readonly errorEliminar = signal<string | null>(null);

  readonly editarForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    rol: ['USER' as 'ADMIN' | 'USER', [Validators.required]],
    activo: [true, [Validators.required]],
  });

  // KPIs dinámicos
  readonly totalUsuarios = computed(() => this.usuarios().length);
  readonly totalAdmins = computed(
    () => this.usuarios().filter((u) => u.rol === 'ADMIN').length
  );
  readonly totalActivos = computed(
    () => this.usuarios().filter((u) => u.activo).length
  );

  // Filtrado
  readonly usuariosFiltrados = computed(() => {
    const term = this.busqueda().trim().toLowerCase();
    const rol = this.rolSeleccionado();
    const estado = this.estadoSeleccionado();

    return this.usuarios().filter((u) => {
      const coincideTexto =
        !term ||
        u.nombre.toLowerCase().includes(term) ||
        u.email.toLowerCase().includes(term);
      const coincideRol = rol === 'TODOS' || u.rol === rol;
      const coincideEstado =
        estado === 'TODOS' ||
        (estado === 'ACTIVOS' && u.activo) ||
        (estado === 'INACTIVOS' && !u.activo);

      return coincideTexto && coincideRol && coincideEstado;
    });
  });

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.usuariosFiltrados().length / this.tamanoPagina))
  );

  readonly usuariosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.tamanoPagina;
    return this.usuariosFiltrados().slice(inicio, inicio + this.tamanoPagina);
  });

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);

    this.usuarioService.getAll().subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.cargando.set(false);
        this.error.set(
          err.error?.message ?? 'No se pudo cargar la lista de usuarios.'
        );
      },
    });
  }

  esAdminProtegido(usuario: Usuario): boolean {
    return usuario.email.toLowerCase() === 'admin@admin.com';
  }

  obtenerIniciales(nombre: string): string {
    return (nombre || 'U')
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((p) => p[0].toUpperCase())
      .join('');
  }

  onBusquedaChange(event: Event): void {
    const valor = (event.target as HTMLInputElement).value;
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  onRolChange(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value as 'TODOS' | 'ADMIN' | 'USER';
    this.rolSeleccionado.set(valor);
    this.paginaActual.set(1);
  }

  onEstadoChange(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value as
      | 'TODOS'
      | 'ACTIVOS'
      | 'INACTIVOS';
    this.estadoSeleccionado.set(valor);
    this.paginaActual.set(1);
  }

  cambiarPagina(pagina: number): void {
    if (pagina < 1 || pagina > this.totalPaginas()) return;
    this.paginaActual.set(pagina);
  }

  // --- Editar usuario ---
  abrirModalEditar(usuario: Usuario): void {
    this.errorEdicion.set(null);
    this.usuarioAEditar.set(usuario);
    this.editarForm.reset({
      nombre: usuario.nombre,
      email: usuario.email,
      rol: usuario.rol,
      activo: usuario.activo,
    });
  }

  cerrarModalEditar(): void {
    if (this.guardandoEdicion()) return;
    this.usuarioAEditar.set(null);
    this.errorEdicion.set(null);
  }

  guardarEdicion(): void {
    const usuario = this.usuarioAEditar();
    if (!usuario || this.editarForm.invalid) {
      this.editarForm.markAllAsTouched();
      return;
    }

    this.guardandoEdicion.set(true);
    this.errorEdicion.set(null);

    const payload = this.editarForm.getRawValue();

    this.usuarioService.update(usuario.id, payload).subscribe({
      next: (actualizado) => {
        this.usuarios.update((lista) =>
          lista.map((u) => (u.id === actualizado.id ? actualizado : u))
        );
        this.guardandoEdicion.set(false);
        this.usuarioAEditar.set(null);
      },
      error: (err: HttpErrorResponse) => {
        this.guardandoEdicion.set(false);
        if (err.status === 403) {
          this.errorEdicion.set('El administrador principal no puede ser modificado.');
        } else if (err.status === 409) {
          this.errorEdicion.set(
            err.error?.message ?? 'Ya existe otro usuario con ese correo electrónico.'
          );
        } else {
          this.errorEdicion.set(
            err.error?.message ?? 'No se pudieron actualizar los datos del usuario.'
          );
        }
      },
    });
  }

  // --- Eliminar usuario ---
  abrirModalEliminar(usuario: Usuario): void {
    this.errorEliminar.set(null);
    this.usuarioAEliminar.set(usuario);
  }

  cerrarModalEliminar(): void {
    if (this.eliminando()) return;
    this.usuarioAEliminar.set(null);
    this.errorEliminar.set(null);
  }

  confirmarEliminarUsuario(): void {
    const usuario = this.usuarioAEliminar();
    if (!usuario) return;

    this.eliminando.set(true);
    this.errorEliminar.set(null);

    this.usuarioService.delete(usuario.id).subscribe({
      next: () => {
        this.usuarios.update((lista) => lista.filter((u) => u.id !== usuario.id));
        this.eliminando.set(false);
        this.usuarioAEliminar.set(null);
        if (this.paginaActual() > this.totalPaginas()) {
          this.paginaActual.set(this.totalPaginas());
        }
      },
      error: (err: HttpErrorResponse) => {
        this.eliminando.set(false);
        if (err.status === 403) {
          this.errorEliminar.set('El administrador principal no puede ser eliminado.');
        } else if (err.status === 404) {
          this.errorEliminar.set('El usuario ya no existe.');
        } else {
          this.errorEliminar.set(
            err.error?.message ?? 'No se pudo eliminar el usuario. Inténtalo de nuevo.'
          );
        }
      },
    });
  }
}
2. src/app/components/usuario/usuario-page/usuario-page.html
HTML
<div class="container py-4">
  <!-- Cabecera -->
  <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
    <div>
      <h1 class="h3 fw-bold text-dark mb-1">Gestión de usuarios</h1>
      <p class="text-secondary small mb-0">
        Administra las cuentas, roles y estados de acceso de la plataforma.
      </p>
    </div>
    <button
      type="button"
      class="btn btn-outline-secondary btn-sm"
      (click)="cargarUsuarios()"
      [disabled]="cargando()"
    >
      Actualizar
    </button>
  </div>

  <!-- KPIs -->
  <div class="row g-3 mb-4">
    <div class="col-12 col-md-4">
      <div class="card border-0 shadow-sm rounded-3 h-100">
        <div class="card-body">
          <div class="text-secondary small mb-1">Total usuarios</div>
          <div class="h3 fw-bold text-dark mb-0">{{ totalUsuarios() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-md-4">
      <div class="card border-0 shadow-sm rounded-3 h-100">
        <div class="card-body">
          <div class="text-secondary small mb-1">Administradores</div>
          <div class="h3 fw-bold text-primary mb-0">{{ totalAdmins() }}</div>
        </div>
      </div>
    </div>
    <div class="col-12 col-md-4">
      <div class="card border-0 shadow-sm rounded-3 h-100">
        <div class="card-body">
          <div class="text-secondary small mb-1">Usuarios activos</div>
          <div class="h3 fw-bold text-success mb-0">{{ totalActivos() }}</div>
        </div>
      </div>
    </div>
  </div>

  <!-- Filtros -->
  <div class="card border-0 shadow-sm rounded-3 mb-4">
    <div class="card-body">
      <div class="row g-3">
        <div class="col-12 col-md-6">
          <input
            type="text"
            class="form-control"
            placeholder="Buscar por nombre o correo..."
            [value]="busqueda()"
            (input)="onBusquedaChange($event)"
          />
        </div>
        <div class="col-6 col-md-3">
          <select
            class="form-select"
            [value]="rolSeleccionado()"
            (change)="onRolChange($event)"
          >
            <option value="TODOS">Todos los roles</option>
            <option value="ADMIN">Administradores</option>
            <option value="USER">Usuarios</option>
          </select>
        </div>
        <div class="col-6 col-md-3">
          <select
            class="form-select"
            [value]="estadoSeleccionado()"
            (change)="onEstadoChange($event)"
          >
            <option value="TODOS">Todos los estados</option>
            <option value="ACTIVOS">Activos</option>
            <option value="INACTIVOS">Inactivos</option>
          </select>
        </div>
      </div>
    </div>
  </div>

  <!-- Mensaje de error global -->
  @if (error()) {
    <div class="alert alert-danger d-flex justify-content-between align-items-center" role="alert">
      <span>{{ error() }}</span>
      <button type="button" class="btn-close" (click)="error.set(null)" aria-label="Cerrar"></button>
    </div>
  }

  <!-- Tabla de usuarios -->
  <div class="card border-0 shadow-sm rounded-3">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
          <tr>
            <th class="ps-4">Usuario</th>
            <th>Rol</th>
            <th>Estado</th>
            <th class="text-end pe-4">Acciones</th>
          </tr>
        </thead>
        <tbody>
          @if (cargando()) {
            <tr>
              <td colspan="4" class="text-center py-5 text-secondary">
                <div class="spinner-border spinner-border-sm me-2" role="status"></div>
                Cargando usuarios...
              </td>
            </tr>
          } @else if (usuariosPaginados().length === 0) {
            <tr>
              <td colspan="4" class="text-center py-5 text-secondary">
                No se encontraron usuarios con los filtros aplicados.
              </td>
            </tr>
          } @else {
            @for (usuario of usuariosPaginados(); track usuario.id) {
              <tr>
                <td class="ps-4">
                  <div class="d-flex align-items-center gap-3">
                    <div
                      class="rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center avatar-circle"
                    >
                      {{ obtenerIniciales(usuario.nombre) }}
                    </div>
                    <div>
                      <div class="fw-semibold text-dark">
                        {{ usuario.nombre }}
                        @if (esAdminProtegido(usuario)) {
                          <span class="badge text-bg-dark ms-1">Principal</span>
                        }
                      </div>
                      <div class="text-secondary small">{{ usuario.email }}</div>
                    </div>
                  </div>
                </td>
                <td>
                  <span
                    class="badge rounded-pill"
                    [class.text-bg-primary]="usuario.rol === 'ADMIN'"
                    [class.text-bg-secondary]="usuario.rol !== 'ADMIN'"
                  >
                    {{ usuario.rol === 'ADMIN' ? 'Administrador' : 'Usuario' }}
                  </span>
                </td>
                <td>
                  <span
                    class="badge rounded-pill"
                    [class.text-bg-success]="usuario.activo"
                    [class.text-bg-danger]="!usuario.activo"
                  >
                    {{ usuario.activo ? 'Activo' : 'Inactivo' }}
                  </span>
                </td>
                <td class="text-end pe-4">
                  <div class="d-inline-flex gap-2">
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-primary"
                      (click)="abrirModalEditar(usuario)"
                      [disabled]="esAdminProtegido(usuario)"
                    >
                      Cambiar datos
                    </button>
                    @if (!esAdminProtegido(usuario)) {
                      <button
                        type="button"
                        class="btn btn-sm btn-outline-danger"
                        (click)="abrirModalEliminar(usuario)"
                      >
                        Eliminar
                      </button>
                    }
                  </div>
                </td>
              </tr>
            }
          }
        </tbody>
      </table>
    </div>

    <!-- Paginación -->
    @if (!cargando() && totalPaginas() > 1) {
      <div class="card-footer bg-white border-top d-flex justify-content-between align-items-center py-3">
        <span class="text-secondary small">
          Página {{ paginaActual() }} de {{ totalPaginas() }}
        </span>
        <div class="btn-group btn-group-sm">
          <button
            type="button"
            class="btn btn-outline-secondary"
            [disabled]="paginaActual() === 1"
            (click)="cambiarPagina(paginaActual() - 1)"
          >
            Anterior
          </button>
          <button
            type="button"
            class="btn btn-outline-secondary"
            [disabled]="paginaActual() === totalPaginas()"
            (click)="cambiarPagina(paginaActual() + 1)"
          >
            Siguiente
          </button>
        </div>
      </div>
    }
  </div>
</div>

<!-- Modal editar usuario -->
@if (usuarioAEditar(); as usuario) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Cambiar datos de usuario</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEditar()"
            [disabled]="guardandoEdicion()"
            aria-label="Cerrar"
          ></button>
        </div>
        <form [formGroup]="editarForm" (ngSubmit)="guardarEdicion()">
          <div class="modal-body">
            @if (errorEdicion()) {
              <div class="alert alert-danger py-2 small">{{ errorEdicion() }}</div>
            }

            <div class="mb-3">
              <label for="edit-nombre" class="form-label">Nombre</label>
              <input
                id="edit-nombre"
                type="text"
                class="form-control"
                formControlName="nombre"
                [class.is-invalid]="editarForm.controls.nombre.touched && editarForm.controls.nombre.invalid"
              />
              <div class="invalid-feedback">El nombre es obligatorio.</div>
            </div>

            <div class="mb-3">
              <label for="edit-email" class="form-label">Correo electrónico</label>
              <input
                id="edit-email"
                type="email"
                class="form-control"
                formControlName="email"
                [class.is-invalid]="editarForm.controls.email.touched && editarForm.controls.email.invalid"
              />
              <div class="invalid-feedback">Introduce un correo electrónico válido.</div>
            </div>

            <div class="mb-3">
              <label for="edit-rol" class="form-label">Rol</label>
              <select id="edit-rol" class="form-select" formControlName="rol">
                <option value="USER">Usuario</option>
                <option value="ADMIN">Administrador</option>
              </select>
            </div>

            <div class="form-check form-switch mb-0">
              <input
                id="edit-activo"
                type="checkbox"
                class="form-check-input"
                role="switch"
                formControlName="activo"
              />
              <label for="edit-activo" class="form-check-label">
                {{ editarForm.controls.activo.value ? 'Usuario activo' : 'Usuario inactivo' }}
              </label>
            </div>
          </div>
          <div class="modal-footer">
            <button
              type="button"
              class="btn btn-outline-secondary"
              (click)="cerrarModalEditar()"
              [disabled]="guardandoEdicion()"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="btn btn-primary"
              [disabled]="guardandoEdicion()"
            >
              @if (guardandoEdicion()) {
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

<!-- Modal eliminar usuario -->
@if (usuarioAEliminar(); as usuario) {
  <div class="modal d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title text-danger">Eliminar usuario</h5>
          <button
            type="button"
            class="btn-close"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
            aria-label="Cerrar"
          ></button>
        </div>
        <div class="modal-body">
          <p class="mb-2">
            ¿Estás seguro de que deseas eliminar al usuario
            <strong>{{ usuario.nombre }}</strong> ({{ usuario.email }})?
          </p>
          @if (errorEliminar()) {
            <div class="alert alert-danger py-2 mb-0 small">
              {{ errorEliminar() }}
            </div>
          }
        </div>
        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-outline-secondary"
            (click)="cerrarModalEliminar()"
            [disabled]="eliminando()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-danger"
            (click)="confirmarEliminarUsuario()"
            [disabled]="eliminando()"
          >
            @if (eliminando()) {
              Eliminando...
            } @else {
              Eliminar usuario
            }
          </button>
        </div>
      </div>
    </div>
  </div>
}