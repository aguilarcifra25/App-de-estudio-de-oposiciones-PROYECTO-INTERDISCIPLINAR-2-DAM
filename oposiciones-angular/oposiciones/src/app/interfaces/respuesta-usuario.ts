export interface RespuestaUsuario {
  id: number;
  preguntaId: number;
  opcionesIds: number[];
  acertada: boolean | null;
  puntos: number | null;
}

export interface RespuestaUsuarioCreateRequest {
  preguntaId: number;
  opcionesIds: number[];
}

export interface RespuestaUsuarioUpdateRequest {
  opcionesIds: number[];
}