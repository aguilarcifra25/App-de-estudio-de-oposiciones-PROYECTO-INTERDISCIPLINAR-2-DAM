export interface Respuesta {
  id: number;
  texto: string;
  correcta: boolean;
  activa: boolean;
}

export interface Pregunta {
  id: number;
  enunciado: string;
  explicacion?: string | null;
  activa: boolean;
  fechaCreacion: string;
  creadorNombre?: string;
  respuestas?: Respuesta[];
}

export interface PreguntaResumen {
  id: number;
  enunciado: string;
  activa: boolean;
  fechaCreacion: string;
  creadorNombre: string;
  numRespuestas: number;
}

export interface PreguntaFiltro {
  texto?: string;
  activa?: boolean | null;
  page?: number;
  size?: number;
}

export interface RespuestaCreateRequest {
  texto: string;
  correcta: boolean;
}

export interface PreguntaCreateRequest {
  enunciado: string;
  explicacion?: string | null;
  respuestas: RespuestaCreateRequest[];
}

export interface PreguntaUpdateRequest {
  enunciado: string;
  explicacion?: string | null;
}

export interface RespuestaRequest {
  texto: string;
  correcta: boolean;
}

export interface RechazoImportacion {
  fila: number;
  enunciado: string | null;
  motivo: string;
}

export interface ResultadoImportacion {
  total: number;
  importadas: number;
  rechazadas: number;
  rechazos: RechazoImportacion[];
}

export interface PreguntaFallada {
  preguntaId: number;
  enunciado: string;
  intentos: number;
  fallos: number;
  porcentajeFallo: number;
}