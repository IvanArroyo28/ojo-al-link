package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrandImitationRuleTest {

    private final BrandImitationRule rule = new BrandImitationRule();

    private boolean flags(String url) {
        return rule.check(URI.create(url)).isPresent();
    }

    @Test
    void officialDomainsAreNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.bancolombia.com")).isEmpty());
        assertTrue(rule.check(URI.create("https://sucursalpersonas.bancolombia.com/login")).isEmpty());
        assertTrue(rule.check(URI.create("https://www.nequi.com.co")).isEmpty());
        assertTrue(rule.check(URI.create("https://www.dian.gov.co")).isEmpty());
        assertTrue(rule.check(URI.create("https://web.whatsapp.net")).isEmpty());
        assertTrue(rule.check(URI.create("https://paypal.me/ivan")).isEmpty());
    }

    @Test
    void brandNameWithExtraWordsIsFlagged() {
        Optional<Finding> finding = rule.check(URI.create("https://bancolombia-seguro.com"));

        assertTrue(finding.isPresent());
        assertEquals(BrandImitationRule.POINTS, finding.get().points());
        assertTrue(finding.get().reason().contains("bancolombia.com"));
    }

    @Test
    void brandAsSubdomainOfAnotherDomainIsFlagged() {
        assertTrue(flags("https://bancolombia.com.verifica-cuenta.co/login"));
        assertTrue(flags("https://nequi.pagos-seguros.xyz"));
    }

    @Test
    void oneLetterChangedIsFlagged() {
        assertTrue(flags("https://bancol0mbia.com"));
        assertTrue(flags("https://paypa1.com"));
        assertTrue(flags("https://netfIix.com")); // I mayúscula en vez de l
    }

    @Test
    void longBrandsAllowTwoChanges() {
        assertTrue(flags("https://bancolonbiia.com")); // 2 cambios en un nombre de 11 letras
    }

    @Test
    void accentedBrandIsFlagged() {
        // bancolombía.com, ya convertido a punycode por UrlAnalyzer
        assertTrue(flags("https://xn--bancolomba-s8a.com"));
    }

    @Test
    void shortBrandsOnlyMatchExactly() {
        assertTrue(flags("https://apple.com-login.net"));
        assertTrue(rule.check(URI.create("https://apply.com")).isEmpty());
        assertTrue(rule.check(URI.create("https://pineapple.com")).isEmpty());
    }

    @Test
    void unrelatedDomainIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.eltiempo.com")).isEmpty());
        assertTrue(rule.check(URI.create("https://github.com/IvanArroyo28")).isEmpty());
    }

    @Test
    void toPlainLettersRemovesAccents() {
        assertEquals("bancolombia", BrandImitationRule.toPlainLetters("xn--bancolomba-s8a"));
        assertEquals("nequi", BrandImitationRule.toPlainLetters("nequi"));
    }
}
