import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UsuarioService } from '../../../services/usuario';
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