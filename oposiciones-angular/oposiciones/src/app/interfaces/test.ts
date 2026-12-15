import { Etiqueta } from './etiqueta';

/**
 * Representa la entidad Test recibida desde la API (DTO de respuesta).
 */
export interface Test {
  id: number;
  nombre: string;
  descripcion?: string | null;
  activo: boolean;
  fechaCreacion: string;
  etiquetas: Etiqueta[];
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
  nombre?: string;
  descripcion?: string | null;
  etiquetaIds?: number[];
}

/**
 * Filtros del catálogo de tests (GET /tests).
 */
export interface TestFiltro {
  etiquetaId?: number;
  page?: number;
  size?: number;
}

/**
 * Respuesta paginada (formato Page de Spring Data).
 * Sustituir por el DTO común de paginación del carril D cuando esté fusionado.
 */
export interface Pagina<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
export interface CreateTestRequest {
  nombre: string;
  descripcion?: string | null;
  etiquetaIds: number[];
}