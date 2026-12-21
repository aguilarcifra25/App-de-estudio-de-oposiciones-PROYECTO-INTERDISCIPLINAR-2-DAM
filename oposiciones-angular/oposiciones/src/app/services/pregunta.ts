import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpContext, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Pregunta,
  PreguntaCreateRequest,
  PreguntaFiltro,
  PreguntaResumen,
  PreguntaUpdateRequest,
  Respuesta,
  RespuestaRequest,
  ResultadoImportacion,
  PreguntaFallada,
} from '../interfaces/pregunta';
import { PageResponse } from '../interfaces/page-response';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class PreguntaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/preguntas`;

  getAll(filtro: PreguntaFiltro = {}, context?: HttpContext): Observable<PageResponse<PreguntaResumen>> {
    let params = new HttpParams()
      .set('page', filtro.page ?? 0)
      .set('size', filtro.size ?? 10);

    if (filtro.texto?.trim()) {
      params = params.set('texto', filtro.texto.trim());
    }
    if (filtro.activa !== undefined && filtro.activa !== null) {
      params = params.set('activa', filtro.activa);
    }

    return this.http.get<PageResponse<PreguntaResumen>>(this.apiUrl, { params, context });
  }

  getById(id: number, context?: HttpContext): Observable<Pregunta> {
    return this.http.get<Pregunta>(`${this.apiUrl}/${id}`, { context });
  }

  create(payload: PreguntaCreateRequest, context?: HttpContext): Observable<Pregunta> {
    return this.http.post<Pregunta>(this.apiUrl, payload, { context });
  }

  update(id: number, payload: PreguntaUpdateRequest, context?: HttpContext): Observable<Pregunta> {
    return this.http.put<Pregunta>(`${this.apiUrl}/${id}`, payload, { context });
  }

  delete(id: number, context?: HttpContext): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { context });
  }

  importar(fichero: File, context?: HttpContext): Observable<ResultadoImportacion> {
    const formData = new FormData();
    formData.append('fichero', fichero);
    return this.http.post<ResultadoImportacion>(`${this.apiUrl}/importacion`, formData, { context });
  }

  getMasFalladas(limite = 5, context?: HttpContext): Observable<PreguntaFallada[]> {
    const params = new HttpParams().set('limite', limite);
    return this.http.get<PreguntaFallada[]>(`${environment.apiUrl}/estadisticas/falladas`, { params, context });
  }

  getRespuestas(preguntaId: number, context?: HttpContext): Observable<Respuesta[]> {
    return this.http.get<Respuesta[]>(`${this.apiUrl}/${preguntaId}/respuestas`, { context });
  }

  createRespuesta(preguntaId: number, payload: RespuestaRequest, context?: HttpContext): Observable<Respuesta> {
    return this.http.post<Respuesta>(`${this.apiUrl}/${preguntaId}/respuestas`, payload, { context });
  }

  updateRespuesta(
    preguntaId: number,
    respuestaId: number,
    payload: RespuestaRequest,
    context?: HttpContext,
  ): Observable<Respuesta> {
    return this.http.put<Respuesta>(`${this.apiUrl}/${preguntaId}/respuestas/${respuestaId}`, payload, { context });
  }

  deleteRespuesta(preguntaId: number, respuestaId: number, context?: HttpContext): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${preguntaId}/respuestas/${respuestaId}`, { context });
  }
}