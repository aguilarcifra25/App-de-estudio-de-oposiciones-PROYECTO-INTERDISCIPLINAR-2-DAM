import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario';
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