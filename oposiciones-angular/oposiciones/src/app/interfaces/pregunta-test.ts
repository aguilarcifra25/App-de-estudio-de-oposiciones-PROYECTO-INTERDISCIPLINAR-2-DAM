/**
 * Pregunta incluida en un test, con su puntuación y orden (DTO de respuesta).
 */
export interface PreguntaTest {
  id: number;
  preguntaId: number;
  enunciado: string;
  puntuacion: number;
  orden: number;
  activa?: boolean;
}

/**
 * Payload para añadir una pregunta a un test.
 */
export interface PreguntaTestCreateRequest {
  preguntaId: number;
  puntuacion: number;
  orden: number;
}

/**
 * Payload para actualizar la puntuación y el orden de una pregunta del test.
 */
export interface PreguntaTestUpdateRequest {
  puntuacion: number;
  orden: number;
}