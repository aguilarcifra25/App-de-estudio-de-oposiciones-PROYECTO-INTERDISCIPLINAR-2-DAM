import { Test } from "./test";
import { Usuario } from "./usuario";

export type Estado = 'EN_CURSO' | 'ENVIADA';

export interface Realizacion {
    id: number;
    usuario: Usuario;
    test: Test
    fechaInicio: string;
    fechaEnvio: string;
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
