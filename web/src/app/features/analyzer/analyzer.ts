import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AnalysisService } from '../../core/analysis.service';
import { AnalysisResult } from '../../models/analysis-result';
import { ResultCard } from '../result-card/result-card';

export const EMPTY_URL = 'Escribe o pega un enlace para analizarlo.';

/**
 * La pantalla principal: el campo del enlace, el botón y lo que responde la API.
 * El estado vive en signals: cuando cambian, Angular vuelve a pintar solo lo necesario.
 */
@Component({
  selector: 'app-analyzer',
  imports: [ReactiveFormsModule, ResultCard],
  templateUrl: './analyzer.html',
  styleUrl: './analyzer.css',
})
export class Analyzer {
  private readonly service = inject(AnalysisService);

  readonly form = new FormGroup({
    url: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });
  readonly loading = signal(false);
  readonly result = signal<AnalysisResult | null>(null);
  readonly error = signal<string | null>(null);

  analyze(): void {
    const value = this.form.controls.url.value.trim();
    if (value === '') {
      this.error.set(EMPTY_URL);
      this.result.set(null);
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    this.result.set(null);

    this.service.analyze(value).subscribe({
      next: (result) => {
        this.result.set(result);
        this.loading.set(false);
      },
      error: (e: Error) => {
        this.error.set(e.message);
        this.loading.set(false);
      },
    });
  }
}
