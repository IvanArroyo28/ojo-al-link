import { Component, computed, input } from '@angular/core';

// Barra de 0 a 100. Los cortes son los mismos de Verdict en Java: 30 y 60.
@Component({
  selector: 'app-score-meter',
  template: `
    <div class="label">
      <span>Puntaje de riesgo</span>
      <strong>{{ score() }}/100</strong>
    </div>
    <div
      class="track"
      role="meter"
      aria-label="Puntaje de riesgo"
      aria-valuemin="0"
      aria-valuemax="100"
      [attr.aria-valuenow]="score()"
    >
      <div class="fill" [class]="level()" [style.width.%]="width()"></div>
    </div>
  `,
  styleUrl: './score-meter.css',
})
export class ScoreMeter {
  readonly score = input.required<number>();
  readonly width = computed(() => Math.min(100, Math.max(0, this.score())));
  readonly level = computed(() => (this.score() >= 60 ? 'high' : this.score() >= 30 ? 'medium' : 'low'));
}
