import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Pregunta,
  PreguntaCreateRequest,
  PreguntaUpdateRequest,
  Respuesta,
  RespuestaRequest,
} from '../interfaces/pregunta';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class PreguntaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/preguntas`;

  getAll(): Observable<Pregunta[]> {
    return this.http.get<Pregunta[]>(this.apiUrl);
  }

  getById(id: number): Observable<Pregunta> {
    return this.http.get<Pregunta>(`${this.apiUrl}/${id}`);
  }

  create(payload: PreguntaCreateRequest, context?: HttpContext): Observable<Pregunta> {
    return this.http.post<Pregunta>(this.apiUrl, payload, { context });
  }

  update(id: number, payload: PreguntaUpdateRequest): Observable<Pregunta> {
    return this.http.put<Pregunta>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getRespuestas(preguntaId: number): Observable<Respuesta[]> {
    return this.http.get<Respuesta[]>(`${this.apiUrl}/${preguntaId}/respuestas`);
  }

  createRespuesta(preguntaId: number, payload: RespuestaRequest): Observable<Respuesta> {
    return this.http.post<Respuesta>(`${this.apiUrl}/${preguntaId}/respuestas`, payload);
  }

  updateRespuesta(preguntaId: number, respuestaId: number, payload: RespuestaRequest): Observable<Respuesta> {
    return this.http.put<Respuesta>(`${this.apiUrl}/${preguntaId}/respuestas/${respuestaId}`, payload);
  }

  deleteRespuesta(preguntaId: number, respuestaId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${preguntaId}/respuestas/${respuestaId}`);
  }
}