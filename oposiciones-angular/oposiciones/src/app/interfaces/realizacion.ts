export type Estado = 'EN_CURSO' | 'ENVIADA';

export interface TestResumen {
  id: number;
  nombre: string;
}

export interface Realizacion {
  id: number;
  test: TestResumen;
  estado: Estado;
  fechaInicio: string;
  fechaEnvio: string | null;
  puntuacionObtenida: number | null;
  puntuacionMaxima: number;
}

export interface OpcionExamen {
  id: number;
  texto: string;
}

export interface PreguntaExamen {
  id: number;
  enunciado: string;
  puntuacion: number;
  orden: number;
  opciones: OpcionExamen[];
}

export interface RealizacionDetalle extends Realizacion {
  preguntas: PreguntaExamen[];
}
