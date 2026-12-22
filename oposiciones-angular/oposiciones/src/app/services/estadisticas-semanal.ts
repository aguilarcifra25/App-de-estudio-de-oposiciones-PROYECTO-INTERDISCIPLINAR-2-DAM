import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TestsPorSemana } from '../interfaces/estadistica';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root',
})
export class EstadisticasSemanal {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.apiUrl}/estadisticas`;

    /**
     * Obtiene los tests realizados agrupados por semana.
     * @param semanas Número de semanas hacia atrás (por defecto 8).
     */
    getTestsPorSemana(semanas = 8): Observable<TestsPorSemana[]> {
        const params = new HttpParams().set('semanas', semanas);
        return this.http.get<TestsPorSemana[]>(`${this.apiUrl}/tests-por-semana`, { params });
    }
}