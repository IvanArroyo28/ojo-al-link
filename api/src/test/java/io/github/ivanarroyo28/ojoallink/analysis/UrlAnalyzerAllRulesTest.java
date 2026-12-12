package io.github.ivanarroyo28.ojoallink.analysis;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Prueba con todas las reglas juntas, como las arma Spring en la app real.
 * UrlAnalyzerTest usa solo 3 reglas a propósito; esta revisa casos reales de punta a punta.
 */
@SpringBootTest
class UrlAnalyzerAllRulesTest {

    @Autowired
    private UrlAnalyzer analyzer;

    @Test
    void officialBankSiteIsSafe() {
        assertEquals(Verdict.SAFE, analyzer.analyze("https://www.bancolombia.com/personas").verdict());
    }

    @Test
    void fakeBankDomainIsDangerous() {
        assertEquals(Verdict.DANGEROUS, analyzer.analyze("https://bancolombia-seguro.com").verdict());
    }

    @Test
    void shortenerIsSuspicious() {
        assertEquals(Verdict.SUSPICIOUS, analyzer.analyze("https://bit.ly/3abcXYZ").verdict());
    }

    @Test
    void atSignTrickIsDangerous() {
        // http (20) + @ (40) = 60
        assertEquals(Verdict.DANGEROUS, analyzer.analyze("http://bancolombia.com@evil.co").verdict());
    }

    @Test
    void manyTricksTogetherReachTheMaximum() {
        AnalysisResult result =
                analyzer.analyze("http://login.nequi.com.co.verifica-tu-cuenta-ya.xyz/entrar");

        assertEquals(Verdict.DANGEROUS, result.verdict());
        assertEquals(100, result.score());
    }
}
