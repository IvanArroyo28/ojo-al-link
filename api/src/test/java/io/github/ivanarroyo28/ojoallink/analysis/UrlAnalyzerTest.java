package io.github.ivanarroyo28.ojoallink.analysis;

import io.github.ivanarroyo28.ojoallink.analysis.rule.Finding;
import io.github.ivanarroyo28.ojoallink.analysis.rule.HttpsRule;
import io.github.ivanarroyo28.ojoallink.analysis.rule.IpAddressRule;
import io.github.ivanarroyo28.ojoallink.analysis.rule.UrlRule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UrlAnalyzerTest {

    // En el test armamos la lista a mano; en la app real la arma Spring.
    private final UrlAnalyzer analyzer = new UrlAnalyzer(List.of(new HttpsRule(), new IpAddressRule()));

    @Test
    void cleanHttpsLinkIsSafe() {
        AnalysisResult result = analyzer.analyze("https://www.bancolombia.com");

        assertEquals(Verdict.SAFE, result.verdict());
        assertEquals(0, result.score());
        assertEquals(List.of(UrlAnalyzer.NO_FINDINGS), result.reasons());
    }

    @Test
    void httpWithIpIsDangerous() {
        AnalysisResult result = analyzer.analyze("http://192.168.0.5/login");

        assertEquals(Verdict.DANGEROUS, result.verdict());
        assertEquals(60, result.score());
        assertEquals(2, result.reasons().size());
    }

    @Test
    void httpsWithIpIsSuspicious() {
        AnalysisResult result = analyzer.analyze("https://192.168.0.5/login");

        assertEquals(Verdict.SUSPICIOUS, result.verdict());
        assertEquals(40, result.score());
    }

    @Test
    void linkWithoutSchemeIsTreatedAsHttp() {
        AnalysisResult result = analyzer.analyze("example.com");

        assertEquals(20, result.score());
        assertEquals("example.com", result.url()); // devolvemos lo que el usuario escribió
    }

    @Test
    void textThatIsNotALinkIsRejected() {
        assertThrows(InvalidUrlException.class, () -> analyzer.analyze("esto no es un link"));
    }

    @Test
    void scoreNeverGoesAbove100() {
        // Una regla de mentira escrita como lambda: UrlRule tiene un solo método.
        UrlRule big = url -> Optional.of(new Finding(80, "regla de prueba"));
        UrlAnalyzer withBigRules = new UrlAnalyzer(List.of(big, big));

        assertEquals(100, withBigRules.analyze("https://example.com").score());
    }
}
