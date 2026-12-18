import { Component, computed, inject, signal } from '@angular/core';
import { HttpContext } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { ResultadoImportacion } from '../../../interfaces/pregunta';
import { ApiError } from '../../../interfaces/problem-detail';
import { PreguntaService } from '../../../services/pregunta';
import { NotificacionService } from '../../../services/notificacion';
import { SIN_AVISO_ERROR } from '../../../interceptors/error-interceptor';

export type FormatoImportacion = 'csv' | 'json';

export const EXTENSIONES_PERMITIDAS: FormatoImportacion[] = ['csv', 'json'];
export const TAMANIO_MAXIMO = 1024 * 1024;

export const EJEMPLO_CSV = `enunciado;explicacion;opciones;correctas
¿Qué anotación marca la clave primaria de una entidad?;@Id indica la clave primaria;@Id|@Key|@PrimaryKey;1
¿Qué tipos de carga existen en JPA?;;LAZY|EAGER|FAST;1|2
`;

export const EJEMPLO_JSON = `[
  {
    "enunciado": "¿Qué anotación marca la clave primaria de una entidad?",
    "explicacion": "@Id indica la clave primaria",
    "respuestas": [
      { "texto": "@Id", "correcta": true },
      { "texto": "@Key", "correcta": false },
      { "texto": "@PrimaryKey", "correcta": false }
    ]
  }
]
`;

export function validarFichero(fichero: File): string | null {
  const extension = fichero.name.split('.').pop()?.toLowerCase() ?? '';

  if (!EXTENSIONES_PERMITIDAS.includes(extension as FormatoImportacion)) {
    return 'Solo se admiten ficheros .csv o .json.';
  }
  if (fichero.size === 0) {
    return 'El fichero está vacío.';
  }
  if (fichero.size > TAMANIO_MAXIMO) {
    return 'El fichero no puede superar 1 MB.';
  }
  return null;
}

@Component({
  selector: 'app-preguntas-importar',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './preguntas-importar.html',
  styleUrl: './preguntas-importar.css',
})
export class PreguntasImportar {
  private readonly preguntaService = inject(PreguntaService);
  private readonly notificaciones = inject(NotificacionService);

  readonly ejemploCsv = EJEMPLO_CSV;
  readonly ejemploJson = EJEMPLO_JSON;

  readonly formato = signal<FormatoImportacion>('csv');
  readonly fichero = signal<File | null>(null);
  readonly errorFichero = signal<string | null>(null);
  readonly arrastrando = signal(false);
  readonly subiendo = signal(false);
  readonly errorSubida = signal<string | null>(null);
  readonly resultado = signal<ResultadoImportacion | null>(null);

  readonly tamanioFichero = computed(() => {
    const fichero = this.fichero();
    if (!fichero) return '';
    return fichero.size < 1024 ? `${fichero.size} B` : `${(fichero.size / 1024).toFixed(1)} KB`;
  });

  alSeleccionar(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.elegir(input.files?.[0] ?? null);
    input.value = '';
  }

  alArrastrarEncima(event: DragEvent): void {
    event.preventDefault();
    this.arrastrando.set(true);
  }

  alSalir(event: DragEvent): void {
    event.preventDefault();
    this.arrastrando.set(false);
  }

  alSoltar(event: DragEvent): void {
    event.preventDefault();
    this.arrastrando.set(false);
    this.elegir(event.dataTransfer?.files?.[0] ?? null);
  }

  elegir(fichero: File | null): void {
    this.resultado.set(null);
    this.errorSubida.set(null);

    if (!fichero) return;

    const error = validarFichero(fichero);
    this.errorFichero.set(error);
    this.fichero.set(error ? null : fichero);
  }

  quitarFichero(): void {
    this.fichero.set(null);
    this.errorFichero.set(null);
    this.errorSubida.set(null);
  }

  importar(): void {
    const fichero = this.fichero();
    if (!fichero || this.subiendo()) return;

    this.subiendo.set(true);
    this.errorSubida.set(null);

    this.preguntaService.importar(fichero, new HttpContext().set(SIN_AVISO_ERROR, true)).subscribe({
      next: (resultado) => {
        this.subiendo.set(false);
        this.fichero.set(null);
        this.resultado.set(resultado);
        if (resultado.importadas > 0) {
          this.notificaciones.exito(
            'Importación completada',
            `Se han importado ${resultado.importadas} de ${resultado.total} preguntas`,
          );
        }
      },
      error: (err: ApiError) => {
        this.subiendo.set(false);
        this.errorSubida.set(err.mensaje);
      },
    });
  }

  nuevaImportacion(): void {
    this.resultado.set(null);
    this.quitarFichero();
  }

  descargarPlantilla(formato: FormatoImportacion): void {
    const contenido = formato === 'csv' ? '\uFEFF' + EJEMPLO_CSV : EJEMPLO_JSON;
    const tipo = formato === 'csv' ? 'text/csv;charset=utf-8' : 'application/json;charset=utf-8';
    const url = URL.createObjectURL(new Blob([contenido], { type: tipo }));

    const enlace = document.createElement('a');
    enlace.href = url;
    enlace.download = `plantilla-preguntas.${formato}`;
    enlace.click();

    URL.revokeObjectURL(url);
  }
}