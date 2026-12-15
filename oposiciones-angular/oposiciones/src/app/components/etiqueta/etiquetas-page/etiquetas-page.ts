import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Etiqueta } from '../../../interfaces/etiqueta';
import { RouterLink } from '@angular/router';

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
export class EtiquetaPage {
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

  // Listado inicial alineado con los datos semilla del backend[cite: 2]
  readonly etiquetas = signal<EtiquetaVista[]>([
    {
      id: 1,
      nombre: 'Constitución',
      color: 'rgb(220, 53, 69)',
      gama: 'ROJO',
      gamaEtiqueta: 'Rojo',
      preguntasAsociadas: 142,
      ultimaActualizacion: 'Hoy, 10:15',
    },
    {
      id: 2,
      nombre: 'Derecho Administrativo',
      color: 'rgb(13, 110, 253)',
      gama: 'AZUL',
      gamaEtiqueta: 'Azul',
      preguntasAsociadas: 218,
      ultimaActualizacion: 'Ayer',
    },
    {
      id: 3,
      nombre: 'Informática Básica',
      color: 'rgb(25, 135, 84)',
      gama: 'VERDE',
      gamaEtiqueta: 'Verde',
      preguntasAsociadas: 95,
      ultimaActualizacion: 'Lun, 16:40',
    },
    {
      id: 4,
      nombre: 'Psicotécnicos',
      color: 'rgb(255, 193, 7)',
      gama: 'AMARILLO',
      gamaEtiqueta: 'Amarillo',
      preguntasAsociadas: 184,
      ultimaActualizacion: 'Hace 2 días',
    },
    {
      id: 5,
      nombre: 'Estatuto Básico del Empleado Público',
      color: 'rgb(126, 34, 206)',
      gama: 'MORADO',
      gamaEtiqueta: 'Morado',
      preguntasAsociadas: 110,
      ultimaActualizacion: 'Hace 4 días',
    },
    {
      id: 6,
      nombre: 'Igualdad y Violencia de Género',
      color: 'rgb(13, 110, 253)',
      gama: 'AZUL',
      gamaEtiqueta: 'Azul',
      preguntasAsociadas: 64,
      ultimaActualizacion: 'Hace 5 días',
    },
  ]);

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
    const { gama, gamaEtiqueta } = this.clasificarColor(this.formColorHex);
    const idEdicion = this.etiquetaEditandoId();

    if (idEdicion !== null) {
      this.etiquetas.update((lista) =>
        lista.map((item) =>
          item.id === idEdicion
            ? {
              ...item,
              nombre: nombreLimpio,
              color: colorRgb,
              gama,
              gamaEtiqueta,
              ultimaActualizacion: 'Editada ahora',
            }
            : item
        )
      );
    } else {
      const nueva: EtiquetaVista = {
        id: Date.now(),
        nombre: nombreLimpio,
        color: colorRgb,
        gama,
        gamaEtiqueta,
        preguntasAsociadas: 0,
        ultimaActualizacion: 'Creada ahora',
      };
      this.etiquetas.update((lista) => [nueva, ...lista]);
      this.paginaActual.set(1);
    }

    this.cerrarModal();
  }

  eliminarEtiqueta(id: number): void {
    this.etiquetas.update((lista) => lista.filter((e) => e.id !== id));
    if (this.paginaActual() > this.totalPaginas()) {
      this.paginaActual.set(this.totalPaginas());
    }
  }

  /**
   * Convierte el color hexadecimal del input nativo al formato rgb(R, G, B)
   * validado por el backend en Spring Boot.
   */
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