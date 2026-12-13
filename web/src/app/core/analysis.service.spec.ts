import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AnalysisResult } from '../models/analysis-result';
import { AnalysisService, GENERIC_ERROR, toMessage } from './analysis.service';

describe('AnalysisService', () => {
  let service: AnalysisService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AnalysisService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('manda el enlace a la API y entrega el resultado', () => {
    const response: AnalysisResult = { url: 'https://bit.ly/x', verdict: 'SUSPICIOUS', score: 30, reasons: ['Acortador'] };
    let received: AnalysisResult | undefined;

    service.analyze('bit.ly/x').subscribe((result) => (received = result));

    const request = http.expectOne('/api/analyze');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ url: 'bit.ly/x' });
    request.flush(response);

    expect(received).toEqual(response);
  });

  it('convierte el error de la API en el mensaje que manda en detail', () => {
    let message = '';

    service.analyze('mal enlace').subscribe({ error: (e: Error) => (message = e.message) });

    http
      .expectOne('/api/analyze')
      .flush({ detail: 'El enlace no tiene un formato válido' }, { status: 400, statusText: 'Bad Request' });

    expect(message).toBe('El enlace no tiene un formato válido');
  });

  it('usa un mensaje general si la API no responde', () => {
    const offline = new HttpErrorResponse({ status: 0, error: new ProgressEvent('error') });
    expect(toMessage(offline)).toBe(GENERIC_ERROR);
  });
});
