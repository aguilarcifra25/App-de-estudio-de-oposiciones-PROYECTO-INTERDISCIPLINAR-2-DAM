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