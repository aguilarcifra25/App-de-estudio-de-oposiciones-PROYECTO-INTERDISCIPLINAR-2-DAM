export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  timestamp?: string;
  errores?: ErrorCampo[];
}

export interface ErrorCampo {
  campo: string;
  mensaje: string;
}

export interface ApiError {
  status: number;
  titulo: string;
  mensaje: string;
  errores: ErrorCampo[];
}