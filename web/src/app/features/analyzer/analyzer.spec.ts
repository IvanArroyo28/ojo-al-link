import { TestBed } from '@angular/core/testing';
import { Subject, throwError } from 'rxjs';
import { AnalysisService } from '../../core/analysis.service';
import { AnalysisResult } from '../../models/analysis-result';
import { Analyzer, EMPTY_URL, EXAMPLES } from './analyzer';

describe('Analyzer', () => {
  let responses: Subject<AnalysisResult>;
  let analyzeSpy: ReturnType<typeof vi.fn>;

  function setup(serviceAnalyze = (url: string) => responses.asObservable()) {
    analyzeSpy = vi.fn(serviceAnalyze);
    TestBed.configureTestingModule({
      imports: [Analyzer],
      providers: [{ provide: AnalysisService, useValue: { analyze: analyzeSpy } }],
    });
    const fixture = TestBed.createComponent(Analyzer);
    fixture.detectChanges();
    return fixture;
  }

  function type(element: HTMLElement, value: string) {
    const input = element.querySelector('input') as HTMLInputElement;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function submit(element: HTMLElement) {
    (element.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
  }

  beforeEach(() => (responses = new Subject<AnalysisResult>()));

  it('pide escribir un enlace si el campo está vacío, sin llamar a la API', async () => {
    const fixture = setup();
    submit(fixture.nativeElement);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain(EMPTY_URL);
    expect(analyzeSpy).not.toHaveBeenCalled();
  });

  it('muestra "Analizando…" y bloquea el botón mientras espera', async () => {
    const fixture = setup();
    type(fixture.nativeElement, 'bit.ly/x');
    submit(fixture.nativeElement);
    await fixture.whenStable();

    const button = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    expect(button.disabled).toBe(true);
    expect(button.textContent).toContain('Analizando');
    expect(analyzeSpy).toHaveBeenCalledWith('bit.ly/x');
  });

  it('muestra el resultado cuando la API responde', async () => {
    const fixture = setup();
    type(fixture.nativeElement, 'bit.ly/x');
    submit(fixture.nativeElement);
    responses.next({ url: 'http://bit.ly/x', verdict: 'SUSPICIOUS', score: 30, reasons: [] });
    await fixture.whenStable();

    expect(fixture.componentInstance.result()?.verdict).toBe('SUSPICIOUS');
    expect((fixture.nativeElement.querySelector('button') as HTMLButtonElement).disabled).toBe(false);
  });

  it('muestra el mensaje de error de la API', async () => {
    const fixture = setup(() => throwError(() => new Error('El enlace no tiene un formato válido')));
    type(fixture.nativeElement, 'mal enlace');
    submit(fixture.nativeElement);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain(
      'El enlace no tiene un formato válido',
    );
  });

  it('un ejemplo llena el campo y lo analiza', async () => {
    const fixture = setup();
    const firstExample = fixture.nativeElement.querySelector('button.example') as HTMLButtonElement;
    firstExample.click();
    await fixture.whenStable();

    expect(analyzeSpy).toHaveBeenCalledWith(EXAMPLES[0].url);
    expect((fixture.nativeElement.querySelector('input') as HTMLInputElement).value).toBe(EXAMPLES[0].url);
  });
});
