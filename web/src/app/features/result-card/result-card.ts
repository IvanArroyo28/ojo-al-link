import { Component, computed, input } from '@angular/core';
import { AnalysisResult, Verdict } from '../../models/analysis-result';
import { linkParts } from '../../shared/link-parts';
import { ScoreMeter } from '../../shared/score-meter/score-meter';
import { VerdictBadge } from '../../shared/verdict-badge/verdict-badge';

// Qué hacer con cada veredicto.
export const ADVICE: Record<Verdict, string> = {
  SAFE: 'Revisa que el sitio resaltado sea el que esperabas.',
  SUSPICIOUS: 'No escribas claves ni datos hasta confirmar quién te lo mandó.',
  DANGEROUS: 'No lo abras. Si dice ser tu banco, entra escribiendo tú la dirección.',
};

@Component({
  selector: 'app-result-card',
  imports: [VerdictBadge, ScoreMeter],
  templateUrl: './result-card.html',
  styleUrl: './result-card.css',
})
export class ResultCard {
  readonly result = input.required<AnalysisResult>();
  readonly link = computed(() => linkParts(this.result().url));
  readonly advice = computed(() => ADVICE[this.result().verdict]);
}
