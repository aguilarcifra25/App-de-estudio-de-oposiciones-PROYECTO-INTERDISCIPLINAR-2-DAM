import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UsuarioService } from '../../../services/usuario';
import { Usuario, RolUsuario } from '../../../interfaces/usuario';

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