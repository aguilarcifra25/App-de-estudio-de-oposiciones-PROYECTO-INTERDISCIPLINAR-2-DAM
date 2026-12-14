import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
    Etiqueta,
    EtiquetaCreateRequest,
    EtiquetaUpdateRequest,
} from '../interfaces/etiqueta';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root',
})
export class EtiquetaService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.apiUrl}/etiquetas`;

    /**
     * Obtiene todas las etiquetas o filtra por nombre si se proporciona.
     */
    getAll(nombre?: string): Observable<Etiqueta[]> {
        let params = new HttpParams();
        if (nombre && nombre.trim().length > 0) {
            params = params.set('nombre', nombre.trim());
        }
        return this.http.get<Etiqueta[]>(this.apiUrl, { params });
    }

    /**
     * Obtiene una etiqueta por su identificador único.
     */
    getById(id: number): Observable<Etiqueta> {
        return this.http.get<Etiqueta>(`${this.apiUrl}/${id}`);
    }

    /**
     * Crea una nueva etiqueta en el sistema.
     */
    create(payload: EtiquetaCreateRequest): Observable<Etiqueta> {
        return this.http.post<Etiqueta>(this.apiUrl, payload);
    }

    /**
     * Actualiza una etiqueta existente.
     */
    update(id: number, payload: EtiquetaUpdateRequest): Observable<Etiqueta> {
        return this.http.put<Etiqueta>(`${this.apiUrl}/${id}`, payload);
    }

    /**
     * Elimina una etiqueta por su ID.
     */
    delete(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }
}