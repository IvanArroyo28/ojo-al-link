import { TestBed } from '@angular/core/testing';
import { Verdict } from '../../models/analysis-result';
import { VerdictBadge } from './verdict-badge';

describe('VerdictBadge', () => {
  async function render(verdict: Verdict) {
    const fixture = TestBed.createComponent(VerdictBadge);
    fixture.componentRef.setInput('verdict', verdict);
    await fixture.whenStable();
    return fixture.nativeElement.querySelector('.badge') as HTMLElement;
  }

  it.each([
    ['SAFE', 'Parece seguro', 'safe'],
    ['SUSPICIOUS', 'Sospechoso', 'suspicious'],
    ['DANGEROUS', 'Peligroso', 'dangerous'],
  ] as const)('%s se muestra con texto y color', async (verdict, text, cssClass) => {
    const badge = await render(verdict);

    expect(badge.textContent).toContain(text);
    expect(badge.classList).toContain(cssClass);
  });
});
