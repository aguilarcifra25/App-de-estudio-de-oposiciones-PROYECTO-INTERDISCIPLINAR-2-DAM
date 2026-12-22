import { Etiqueta } from './etiqueta';
import { PageResponse } from './page-response'; // Ajusta la ruta al archivo de D donde esté PageResponse

/**
 * Representa el resumen/entidad Test en el listado del catálogo (DTO de respuesta).
 */
export interface Test {
  id: number;
  nombre: string;
  descripcion?: string | null;
  creadorEmail?: string;
  activo?: boolean;
  /** true = simulacro personal (solo visible para su creador) */
  simulacro?: boolean;
  fechaCreacion?: string;
  etiquetas: Etiqueta[];
}

/**
 * Representa una pregunta asociada a un Test en su vista de detalle (PreguntaTestDto en Spring).
 */
export interface PreguntaTest {
  preguntaId: number;
  enunciado: string;
  puntuacion: number;
  orden: number;
  activa?: boolean;
}

/**
 * Representa el detalle completo de un Test con sus preguntas (TestResponse en Spring).
 */
export interface TestDetalle extends Test {
  preguntas: PreguntaTest[];
}

/**
 * Payload para la creación de un Test.
 */
export interface TestCreateRequest {
  nombre: string;
  descripcion?: string | null;
  etiquetaIds: number[];
}

/**
 * Payload para la actualización de un Test existente.
 */
export interface TestUpdateRequest {
  nombre: string;
  descripcion?: string | null;
  etiquetaIds: number[];
}

/**
 * Filtros del catálogo de tests (GET /tests).
 */
export interface TestFiltro {
  etiquetaId?: number;
  page?: number;
  size?: number;
}

export type PaginaTest = PageResponse<Test>;

export interface EtiquetaNotaMedia {
  etiquetaId: number;
  etiqueta: string;
  notaMedia: number;
  numRealizaciones: number;
}

export interface SimulacroCreateRequest {
  etiquetaId: number;
  numeroPreguntas: number;
}