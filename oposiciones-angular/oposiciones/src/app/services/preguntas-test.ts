import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
    PreguntaTest,
    PreguntaTestCreateRequest,
    PreguntaTestUpdateRequest,
} from '../interfaces/pregunta-test';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root',
})
export class PreguntaTestService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.apiUrl}/tests`;

    /**
     * Preguntas de un test, ordenadas y con su puntuación.
     */
    getAll(testId: number): Observable<PreguntaTest[]> {
        return this.http.get<PreguntaTest[]>(`${this.apiUrl}/${testId}/preguntas`);
    }

    /**
     * Añade una pregunta del banco a un test.
     */
    create(testId: number, payload: PreguntaTestCreateRequest): Observable<PreguntaTest> {
        return this.http.post<PreguntaTest>(`${this.apiUrl}/${testId}/preguntas`, payload);
    }

    /**
     * Cambia la puntuación y el orden de una pregunta del test.
     */
    update(
        testId: number,
        preguntaId: number,
        payload: PreguntaTestUpdateRequest,
    ): Observable<PreguntaTest> {
        return this.http.put<PreguntaTest>(
            `${this.apiUrl}/${testId}/preguntas/${preguntaId}`,
            payload,
        );
    }

    /**
     * Quita una pregunta del test. La pregunta sigue en el banco.
     */
    delete(testId: number, preguntaId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${testId}/preguntas/${preguntaId}`);
    }
}