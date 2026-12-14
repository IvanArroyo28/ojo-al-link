import { TestBed } from '@angular/core/testing';
import { AnalysisResult } from '../../models/analysis-result';
import { ResultCard } from './result-card';

describe('ResultCard', () => {
  async function render(result: AnalysisResult) {
    const fixture = TestBed.createComponent(ResultCard);
    fixture.componentRef.setInput('result', result);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('muestra cada razón que manda la API', async () => {
    const element = await render({
      url: 'https://bancolombia-seguro.com',
      verdict: 'DANGEROUS',
      score: 60,
      reasons: ['Imita a bancolombia', 'Otra razón'],
    });

    expect(element.querySelectorAll('li').length).toBe(2);
    expect(element.textContent).toContain('Imita a bancolombia');
  });

  it('dice que no hay señales cuando la lista está vacía', async () => {
    const element = await render({ url: 'https://www.bancolombia.com', verdict: 'SAFE', score: 0, reasons: [] });

    expect(element.textContent).toContain('No encontramos señales de riesgo');
  });

  it('muestra el enlace como texto, nunca como link', async () => {
    const element = await render({ url: 'https://evil.co', verdict: 'SAFE', score: 0, reasons: [] });

    expect(element.querySelector('a')).toBeNull();
    expect(element.querySelector('code')?.textContent).toBe('https://evil.co');
  });
});
