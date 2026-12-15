import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { EtiquetaCreateRequest } from '../../../interfaces/etiqueta';
import { ApiError } from '../../../interfaces/problem-detail';
import { EtiquetaService } from '../../../services/etiquetas';

const RGB_REGEX = /^rgb\(\s*(\d{1,3})\s*,\s*(\d{1,3})\s*,\s*(\d{1,3})\s*\)$/i;
const COLOR_POR_DEFECTO = 'rgb(37, 99, 235)';

function esRgbValido(valor: string): boolean {
  const match = RGB_REGEX.exec(valor.trim());
  return !!match && [match[1], match[2], match[3]].every((c) => Number(c) <= 255);
}

function rgbToHex(rgb: string): string {
  const match = RGB_REGEX.exec(rgb.trim());
  if (!match) {
    return '#2563eb';
  }
  return (
    '#' +
    [match[1], match[2], match[3]]
      .map((c) => Math.min(255, Number(c)).toString(16).padStart(2, '0'))
      .join('')
  );
}

function hexToRgb(hex: string): string {
  const r = parseInt(hex.slice(1, 3), 16);
  const g = parseInt(hex.slice(3, 5), 16);
  const b = parseInt(hex.slice(5, 7), 16);
  return `rgb(${r}, ${g}, ${b})`;
}

@Component({
  selector: 'app-nueva-etiqueta',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './nueva-etiqueta.html',
  styleUrl: './nueva-etiqueta.css',
})
export class NuevaEtiquetaComponent {
  private readonly router = inject(Router);
  private readonly etiquetaService = inject(EtiquetaService);

  readonly maxNombre = 40;

  readonly presets: { nombre: string; rgb: string }[] = [
    { nombre: 'Azul', rgb: 'rgb(37, 99, 235)' },
    { nombre: 'Verde', rgb: 'rgb(30, 138, 95)' },
    { nombre: 'Violeta', rgb: 'rgb(109, 79, 194)' },
    { nombre: 'Ámbar', rgb: 'rgb(180, 105, 26)' },
    { nombre: 'Turquesa', rgb: 'rgb(23, 128, 138)' },
    { nombre: 'Rojo', rgb: 'rgb(184, 59, 59)' },
  ];

  readonly nombre = signal('');
  readonly colorRgb = signal(COLOR_POR_DEFECTO);
  readonly intentoGuardar = signal(false);
  readonly guardando = signal(false);
  readonly errorApi = signal<string | null>(null);

  readonly nombreValido = computed(() => {
    const longitud = this.nombre().trim().length;
    return longitud > 0 && longitud <= this.maxNombre;
  });

  readonly colorValido = computed(() => esRgbValido(this.colorRgb()));

  /** Color usado para pintar: si el texto es inválido se mantiene el de por defecto. */
  readonly colorActual = computed(() =>
    this.colorValido() ? this.colorRgb().trim() : COLOR_POR_DEFECTO,
  );

  readonly colorHex = computed(() => rgbToHex(this.colorActual()));

  readonly textoPreview = computed(() => this.nombre().trim() || 'Nueva etiqueta');

  readonly mostrarErrorNombre = computed(() => this.intentoGuardar() && !this.nombreValido());
  readonly mostrarErrorColor = computed(() => !this.colorValido() && this.colorRgb().length > 0);

  actualizarNombre(valor: string): void {
    this.nombre.set(valor);
  }

  actualizarColor(valor: string): void {
    this.colorRgb.set(valor);
  }

  seleccionarPreset(rgb: string): void {
    this.colorRgb.set(rgb);
  }

  onColorPicker(event: Event): void {
    this.colorRgb.set(hexToRgb((event.target as HTMLInputElement).value));
  }

  esPresetActivo(rgb: string): boolean {
    return this.normalizar(this.colorRgb()) === this.normalizar(rgb);
  }

  guardar(): void {
    this.intentoGuardar.set(true);
    this.errorApi.set(null);

    if (this.guardando() || !this.nombreValido() || !this.colorValido()) {
      return;
    }

    this.guardando.set(true);

    const payload: EtiquetaCreateRequest = {
      nombre: this.nombre().trim(),
      color: this.colorActual(),
    };

    this.etiquetaService.create(payload).subscribe({
      next: () => {
        this.guardando.set(false);
        this.router.navigate(['/etiquetas']);
      },
      error: (err: ApiError) => {
        this.guardando.set(false);
        this.errorApi.set(err.mensaje);
      },
    });
  }

  cancelar(): void {
    this.router.navigate(['/etiquetas']);
  }

  private normalizar(rgb: string): string {
    return rgb.replace(/\s+/g, '').toLowerCase();
  }
}