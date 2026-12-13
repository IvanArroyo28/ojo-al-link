import { Component, input } from '@angular/core';
import { AnalysisResult } from '../../models/analysis-result';
import { ScoreMeter } from '../../shared/score-meter/score-meter';
import { VerdictBadge } from '../../shared/verdict-badge/verdict-badge';

@Component({
  selector: 'app-result-card',
  imports: [VerdictBadge, ScoreMeter],
  templateUrl: './result-card.html',
  styleUrl: './result-card.css',
})
export class ResultCard {
  readonly result = input.required<AnalysisResult>();
}
