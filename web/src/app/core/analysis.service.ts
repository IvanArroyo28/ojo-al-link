import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import { AnalysisResult } from '../models/analysis-result';

export const GENERIC_ERROR = 'No pudimos analizar el enlace. Revisa que la API esté encendida e intenta de nuevo.';

/**
 * El único lugar de la web que sabe cómo hablar con la API.
 * Los componentes piden un análisis y reciben un resultado o un mensaje de error en español.
 */
@Injectable({ providedIn: 'root' })
export class AnalysisService {
  private readonly http = inject(HttpClient);

  analyze(url: string): Observable<AnalysisResult> {
    return this.http
      .post<AnalysisResult>('/api/analyze', { url })
      .pipe(catchError((error: HttpErrorResponse) => throwError(() => new Error(toMessage(error)))));
  }
}

// La API responde los errores como problem+json: el texto para la persona viene en "detail".
export function toMessage(error: HttpErrorResponse): string {
  const detail = error.error?.detail;
  return typeof detail === 'string' && detail.trim() !== '' ? detail : GENERIC_ERROR;
}
