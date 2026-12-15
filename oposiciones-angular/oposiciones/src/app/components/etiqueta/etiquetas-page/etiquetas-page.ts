import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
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

  // Estado del modal (crear / editar)
  readonly mostrarModal = signal<boolean>(false);
  readonly etiquetaEditandoId = signal<number | null>(null);
  formNombre = '';
  formColorHex = '#0d6efd';

  // Listado cargado desde Spring Boot
  readonly etiquetas = signal<EtiquetaVista[]>([]);

  ngOnInit(): void {
    this.cargarEtiquetas();
  }

  /**
   * Obtiene las etiquetas reales desde GET /etiquetas
   */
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

  abrirModalNueva(): void {
    this.etiquetaEditandoId.set(null);
    this.formNombre = '';
    this.formColorHex = '#0d6efd';
    this.mostrarModal.set(true);
  }

  abrirModalEditar(etiqueta: EtiquetaVista): void {
    this.etiquetaEditandoId.set(etiqueta.id);
    this.formNombre = etiqueta.nombre;
    this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');
    this.mostrarModal.set(true);
  }

  cerrarModal(): void {
    this.mostrarModal.set(false);
    this.etiquetaEditandoId.set(null);
    this.formNombre = '';
  }

  guardarEtiqueta(): void {
    const nombreLimpio = this.formNombre.trim();
    if (!nombreLimpio) return;

    const colorRgb = this.hexToRgb(this.formColorHex);
    const idEdicion = this.etiquetaEditandoId();

    if (idEdicion !== null) {
      // Actualización contra PUT /etiquetas/{id} (cuando lo implementes en Spring)
      this.etiquetaService.update(idEdicion, { nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (actualizada) => {
          const vistaActualizada = this.mapearAEstadoVista(actualizada, 'Editada ahora');
          this.etiquetas.update((lista) =>
            lista.map((item) => (item.id === idEdicion ? vistaActualizada : item))
          );
          this.cerrarModal();
        },
        error: (err) => {
          alert(err?.error?.message ?? 'Error al actualizar la etiqueta');
        },
      });
    } else {
      // Creación real contra POST /etiquetas
      this.etiquetaService.create({ nombre: nombreLimpio, color: colorRgb }).subscribe({
        next: (creada) => {
          const nuevaVista = this.mapearAEstadoVista(creada, 'Creada ahora');
          this.etiquetas.update((lista) => [nuevaVista, ...lista]);
          this.paginaActual.set(1);
          this.cerrarModal();
        },
        error: (err) => {
          // Captura el 409 CONFLICT si ya existe una etiqueta con ese nombre
          alert(err?.error?.message ?? 'Ya existe una etiqueta con ese nombre o los datos no son válidos.');
        },
      });
    }
  }

  eliminarEtiqueta(id: number): void {
    // Borrado contra DELETE /etiquetas/{id} (cuando lo implementes en Spring)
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

  /**
   * Adapta el DTO Etiqueta { id, nombre, color } recibido de Spring Boot
   * al modelo enriquecido que necesita la tabla.
   */
  private mapearAEstadoVista(
    etiqueta: Etiqueta,
    ultimaActualizacion = 'Sincronizada'
  ): EtiquetaVista {
    const colorSeguro = etiqueta.color ?? 'rgb(13, 110, 253)';
    const hex = this.rgbToHex(colorSeguro);
    const { gama, gamaEtiqueta } = this.clasificarColor(hex);

    return {
      ...etiqueta,
      color: colorSeguro,
      gama,
      gamaEtiqueta,
      preguntasAsociadas: 0, // Se actualizará cuando el DTO incluya el conteo real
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