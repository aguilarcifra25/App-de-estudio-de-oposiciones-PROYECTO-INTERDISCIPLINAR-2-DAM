/**
 * Tipo plantilla literal de TypeScript para documentar y guiar
 * el formato esperado por el backend: rgb(R, G, B)
 */
export type ColorRgb = `rgb(${number}, ${number}, ${number})` | string;

/**
 * Representa la entidad Etiqueta recibida desde la API (DTO de respuesta).
 */
export interface Etiqueta {
    id: number;
    nombre: string;
    color?: ColorRgb | null; // Opcional según la definición de la columna en la entidad
}

/**
 * Payload para la creación de una nueva Etiqueta.
 */
export interface EtiquetaCreateRequest {
    nombre: string;
    color?: ColorRgb | null;
}

/**
 * Payload para la actualización de una Etiqueta existente.
 */
export interface EtiquetaUpdateRequest {
    nombre?: string;
    color?: ColorRgb | null;
}