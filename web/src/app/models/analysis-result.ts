// Copia en TypeScript de lo que responde la API (AnalysisResult y Verdict en Java).
// Si cambias el record en Java, cambia también este archivo.

export type Verdict = 'SAFE' | 'SUSPICIOUS' | 'DANGEROUS';

export interface AnalysisResult {
  url: string;
  verdict: Verdict;
  score: number;
  reasons: string[];
}
