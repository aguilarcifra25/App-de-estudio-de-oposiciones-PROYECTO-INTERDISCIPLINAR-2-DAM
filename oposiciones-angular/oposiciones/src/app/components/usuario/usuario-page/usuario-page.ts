import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Usuario, RolUsuario } from '../../../interfaces/usuario';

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
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage {
  // Filtros reactivos con Signals
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('ACTIVO');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Estado del modal de invitación
  readonly mostrarModalInvitar = signal<boolean>(false);
  nuevoNombre = '';
  nuevoEmail = '';
  nuevaConvocatoria = 'Auxiliar Administrativo';
  nuevoRol: RolUsuario = 'USER';

  // Listado base mockeado (dinámico en memoria)
  readonly usuarios = signal<UsuarioVista[]>([
    {
      id: 1,
      nombre: 'Ana Beltrán',
      email: 'ana.beltran@email.es',
      rol: 'USER',
      activo: true,
      fechaAlta: '2026-12-14T09:42:00Z',
      iniciales: 'AB',
      ultimoAcceso: 'Hoy, 09:42',
      convocatoria: 'Auxiliar Administrativo',
      rolEtiqueta: 'Opositora',
      estadoEtiqueta: 'Activa',
      avatarBgClass: 'bg-primary-subtle',
      avatarTextClass: 'text-primary',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 2,
      nombre: 'Marcos Ruiz',
      email: 'marcos.ruiz@email.es',
      rol: 'ADMIN',
      activo: true,
      fechaAlta: '2026-12-13T18:15:00Z',
      iniciales: 'MR',
      ultimoAcceso: 'Ayer',
      convocatoria: 'Gestión del Estado',
      rolEtiqueta: 'Tutor',
      estadoEtiqueta: 'Activo',
      avatarBgClass: 'bg-success-subtle',
      avatarTextClass: 'text-success',
      rolBadgeClass: 'badge-tutor',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 3,
      nombre: 'Carmen Vela',
      email: 'carmen.vela@email.es',
      rol: 'USER',
      activo: true,
      fechaAlta: '2026-12-11T17:20:00Z',
      iniciales: 'CV',
      ultimoAcceso: 'Lun, 17:20',
      convocatoria: 'Administrativo AGE',
      rolEtiqueta: 'Opositora',
      estadoEtiqueta: 'Activa',
      avatarBgClass: 'bg-warning-subtle',
      avatarTextClass: 'text-warning-emphasis',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 4,
      nombre: 'Javier Torres',
      email: 'javier.torres@email.es',
      rol: 'USER',
      activo: false,
      fechaAlta: '2026-12-12T11:00:00Z',
      iniciales: 'JT',
      ultimoAcceso: 'Hace 2 días',
      convocatoria: 'Auxiliar Administrativo',
      rolEtiqueta: 'Opositor',
      estadoEtiqueta: 'Pendiente',
      avatarBgClass: 'badge-tutor',
      avatarTextClass: 'text-purple',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-warning-subtle text-warning-emphasis',
    },
    {
      id: 5,
      nombre: 'Laura Morales',
      email: 'laura.morales@email.es',
      rol: 'ADMIN',
      activo: true,
      fechaAlta: '2026-12-01T10:00:00Z',
      iniciales: 'LM',
      ultimoAcceso: 'Hoy, 08:15',
      convocatoria: 'Gestión del Estado',
      rolEtiqueta: 'Tutor',
      estadoEtiqueta: 'Activo',
      avatarBgClass: 'bg-info-subtle',
      avatarTextClass: 'text-info-emphasis',
      rolBadgeClass: 'badge-tutor',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 6,
      nombre: 'David Navarro',
      email: 'david.navarro@email.es',
      rol: 'USER',
      activo: true,
      fechaAlta: '2026-11-28T16:40:00Z',
      iniciales: 'DN',
      ultimoAcceso: 'Hace 3 días',
      convocatoria: 'Administrativo AGE',
      rolEtiqueta: 'Opositor',
      estadoEtiqueta: 'Activo',
      avatarBgClass: 'bg-primary-subtle',
      avatarTextClass: 'text-primary',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
  ]);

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
        (estado === 'ACTIVO' && u.estadoEtiqueta !== 'Pendiente') ||
        (estado === 'PENDIENTE' && u.estadoEtiqueta === 'Pendiente');

      return coincideTexto && coincideRol && coincideEstado;
    });
  });

  // Usuarios visibles en la página actual
  readonly usuariosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;
    return this.usuariosFiltrados().slice(inicio, inicio + this.itemsPorPagina);
  });

  // Total de páginas para la barra inferior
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

  abrirModal(): void {
    this.mostrarModalInvitar.set(true);
  }

  cerrarModal(): void {
    this.mostrarModalInvitar.set(false);
    this.nuevoNombre = '';
    this.nuevoEmail = '';
  }

  invitarUsuario(): void {
    if (!this.nuevoNombre.trim() || !this.nuevoEmail.trim()) return;

    const partes = this.nuevoNombre.trim().split(' ');
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    const nuevo: UsuarioVista = {
      id: Date.now(),
      nombre: this.nuevoNombre.trim(),
      email: this.nuevoEmail.trim(),
      rol: this.nuevoRol,
      activo: false,
      fechaAlta: new Date().toISOString(),
      iniciales,
      ultimoAcceso: 'Invitado ahora',
      convocatoria: this.nuevaConvocatoria,
      rolEtiqueta: this.nuevoRol === 'ADMIN' ? 'Tutor' : 'Opositor',
      estadoEtiqueta: 'Pendiente',
      avatarBgClass: 'bg-primary-subtle',
      avatarTextClass: 'text-primary',
      rolBadgeClass:
        this.nuevoRol === 'ADMIN'
          ? 'badge-tutor'
          : 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-warning-subtle text-warning-emphasis',
    };

    this.usuarios.update((lista) => [nuevo, ...lista]);
    this.estadoSeleccionado.set('TODOS');
    this.paginaActual.set(1);
    this.cerrarModal();
  }
}