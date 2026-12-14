import { TestBed } from '@angular/core/testing';
import { ScoreMeter } from './score-meter';

describe('ScoreMeter', () => {
  async function render(score: number) {
    const fixture = TestBed.createComponent(ScoreMeter);
    fixture.componentRef.setInput('score', score);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('usa los mismos cortes que la API: 30 y 60', async () => {
    expect((await render(29)).querySelector('.fill')?.classList).toContain('low');
    expect((await render(30)).querySelector('.fill')?.classList).toContain('medium');
    expect((await render(60)).querySelector('.fill')?.classList).toContain('high');
  });

  it('dice el puntaje a los lectores de pantalla', async () => {
    const meter = (await render(45)).querySelector('[role="meter"]');
    expect(meter?.getAttribute('aria-valuenow')).toBe('45');
  });
});
