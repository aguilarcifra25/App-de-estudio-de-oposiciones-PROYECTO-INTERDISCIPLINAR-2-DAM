export interface OpcionRepaso {
  id: number;
  texto: string;
  correcta: boolean;
}

export interface PreguntaRepaso {
  id: number;
  enunciado: string;
  explicacion: string | null;
  opciones: OpcionRepaso[];
}