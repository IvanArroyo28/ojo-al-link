import { Component, computed, input } from '@angular/core';
import { Verdict } from '../../models/analysis-result';

// Texto e ícono para cada veredicto: el color ayuda, pero nunca es lo único que lo dice.
export const VERDICT_LABELS: Record<Verdict, { text: string; icon: string }> = {
  SAFE: { text: 'Parece seguro', icon: '✓' },
  SUSPICIOUS: { text: 'Sospechoso', icon: '!' },
  DANGEROUS: { text: 'Peligroso', icon: '✕' },
};

@Component({
  selector: 'app-verdict-badge',
  template: `
    <span class="badge" [class]="verdict().toLowerCase()">
      <span class="icon" aria-hidden="true">{{ label().icon }}</span>
      {{ label().text }}
    </span>
  `,
  styleUrl: './verdict-badge.css',
})
export class VerdictBadge {
  readonly verdict = input.required<Verdict>();
  readonly label = computed(() => VERDICT_LABELS[this.verdict()]);
}
