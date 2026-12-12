package io.github.ivanarroyo28.ojoallink.analysis;

import io.github.ivanarroyo28.ojoallink.analysis.rule.Finding;
import io.github.ivanarroyo28.ojoallink.analysis.rule.HttpsRule;
import io.github.ivanarroyo28.ojoallink.analysis.rule.InternationalDomainRule;
import io.github.ivanarroyo28.ojoallink.analysis.rule.IpAddressRule;
import io.github.ivanarroyo28.ojoallink.analysis.rule.UrlRule;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UrlAnalyzerTest {

    // En el test armamos la lista a mano; en la app real la arma Spring.
    private final UrlAnalyzer analyzer = new UrlAnalyzer(
            List.of(new HttpsRule(), new IpAddressRule(), new InternationalDomainRule()));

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

    @Test
    void accentedDomainIsAnalyzedInsteadOfRejected() {
        // Antes esto lanzaba InvalidUrlException: java.net.URI no acepta tildes en el dominio.
        AnalysisResult result = analyzer.analyze("https://bancolombía.com/login");

        assertEquals(Verdict.SUSPICIOUS, result.verdict());
        assertEquals(30, result.score());
        assertEquals("https://bancolombía.com/login", result.url()); // devolvemos lo que escribió el usuario
    }

    @Test
    void accentedDomainIsConvertedToPunycode() {
        URI uri = UrlAnalyzer.parse("https://bancolombía.com/login?x=1");

        assertEquals("xn--bancolomba-s8a.com", uri.getHost());
        assertEquals("/login", uri.getPath());
        assertEquals("x=1", uri.getQuery());
    }

    @Test
    void accentedDomainKeepsUserInfoAndPort() {
        URI uri = UrlAnalyzer.parse("https://pepe@nequí.com.co:8443/");

        assertEquals("xn--nequ-ypa.com.co", uri.getHost());
        assertEquals("pepe", uri.getUserInfo());
        assertEquals(8443, uri.getPort());
    }

    @Test
    void accentedDomainWithoutSchemeIsAlsoAccepted() {
        AnalysisResult result = analyzer.analyze("bancolombía.com");

        // 20 por no tener HTTPS + 30 por letras especiales
        assertEquals(50, result.score());
        assertEquals(Verdict.SUSPICIOUS, result.verdict());
    }

    @Test
    void ipWrittenAsOneNumberIsDangerous() {
        // Antes salía SAFE con 20 puntos: solo contaba la falta de HTTPS.
        AnalysisResult result = analyzer.analyze("http://3232235521/login");

        assertEquals(Verdict.DANGEROUS, result.verdict());
        assertEquals(60, result.score());
    }
}
