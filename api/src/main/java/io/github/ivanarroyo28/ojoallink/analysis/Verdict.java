package io.github.ivanarroyo28.ojoallink.analysis;

public enum Verdict {
    SAFE, SUSPICIOUS, DANGEROUS;

    // Desde qué puntaje cambia el veredicto. Si luego quieres ajustarlos, solo se tocan aquí.
    static final int SUSPICIOUS_FROM = 30;
    static final int DANGEROUS_FROM = 60;

    public static Verdict fromScore(int score) {
        if (score >= DANGEROUS_FROM) {
            return DANGEROUS;
        }
        if (score >= SUSPICIOUS_FROM) {
            return SUSPICIOUS;
        }
        return SAFE;
    }
}
