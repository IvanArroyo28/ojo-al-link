package io.github.ivanarroyo28.ojoallink.analysis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Casos raros de IP y dominios (bloque 1 de "pulir Ojo al Link").
 *
 * Los navegadores abren direcciones IP escritas de formas poco comunes
 * (con punto al final, en hexadecimal, en octal o "cortas" como 127.1).
 * Un atacante puede usarlas para que el enlace no parezca una IP, así que
 * debemos analizarlas y marcarlas, no responder 400.
 *
 * Y al revés: "hola" o "localhost" no son enlaces de internet, así que
 * deben dar 400 en vez de salir como "seguros".
 */
@SpringBootTest
class UrlEdgeCasesTest {

    @Autowired
    private UrlAnalyzer analyzer;

    // 1. Formas de IP que hoy dan 400 y el navegador sí abre.
    @ParameterizedTest
    @ValueSource(strings = {
            "http://192.168.0.5./",     // punto al final
            "http://0xc0.0xa8.0.5/",    // partes en hexadecimal
            "http://0300.0250.0.5/",    // partes en octal (el 0 inicial)
            "http://127.1/",            // forma corta: 127.0.0.1
            "http://1.2.3/"             // forma corta: 1.2.0.3
    })
    void unusualIpFormsAreDangerous(String url) {
        assertEquals(Verdict.DANGEROUS, analyzer.analyze(url).verdict());
    }

    // El navegador convierte esas formas a la IP normal. Nosotros también.
    @ParameterizedTest
    @CsvSource({
            "http://192.168.0.5./,   192.168.0.5",
            "http://0xc0.0xa8.0.5/,  192.168.0.5",
            "http://0300.0250.0.5/,  192.168.0.5",
            "http://127.1/,          127.0.0.1",
            "http://1.2.3/,          1.2.0.3"
    })
    void unusualIpFormsAreNormalized(String url, String expectedHost) {
        assertEquals(expectedHost, UrlAnalyzer.parse(url).getHost());
    }

    // 2. IP imposibles: siguen siendo inválidas.
    @ParameterizedTest
    @ValueSource(strings = {
            "http://999.999.999.999/",  // cada parte va de 0 a 255
            "http://1.2.3.4.5/"         // una IPv4 tiene como mucho 4 partes
    })
    void impossibleIpsAreRejected(String url) {
        assertThrows(InvalidUrlException.class, () -> analyzer.analyze(url));
    }

    // 3. Dominios sin final (.com, .co...): no son enlaces de internet.
    @ParameterizedTest
    @ValueSource(strings = {"hola", "http://hola/", "localhost", "example.c"})
    void domainsWithoutEndingAreRejected(String url) {
        assertThrows(InvalidUrlException.class, () -> analyzer.analyze(url));
    }

    // 4. Lo que ya funciona no se debe dañar.
    @ParameterizedTest
    @ValueSource(strings = {
            "bancolombía.com",
            "http://[::1]/",
            "192.168.0.5:8080/login",
            "https://www.google.com."
    })
    void casesThatAlreadyWorkKeepWorking(String url) {
        assertDoesNotThrow(() -> analyzer.analyze(url));
    }

    @Test
    void ipWithPortIsStillDangerous() {
        assertEquals(Verdict.DANGEROUS, analyzer.analyze("192.168.0.5:8080/login").verdict());
    }
}
