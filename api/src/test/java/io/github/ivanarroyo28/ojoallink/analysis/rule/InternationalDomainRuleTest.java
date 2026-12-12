package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InternationalDomainRuleTest {

    private final InternationalDomainRule rule = new InternationalDomainRule();

    @Test
    void punycodeDomainIsFlagged() {
        // bancolombía.com ya convertido por UrlAnalyzer
        Optional<Finding> finding = rule.check(URI.create("https://xn--bancolomba-s8a.com"));

        assertTrue(finding.isPresent());
        assertEquals(InternationalDomainRule.POINTS, finding.get().points());
    }

    @Test
    void punycodeInSubdomainIsFlagged() {
        assertTrue(rule.check(URI.create("https://www.xn--nequ-ypa.com.co")).isPresent());
    }

    @Test
    void uppercasePrefixIsFlagged() {
        assertTrue(rule.check(URI.create("https://XN--bancolomba-s8a.com")).isPresent());
    }

    @Test
    void normalDomainIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.bancolombia.com")).isEmpty());
    }

    @Test
    void xnInTheMiddleIsNotFlagged() {
        // Solo cuenta si la parte del dominio EMPIEZA por "xn--"
        assertTrue(rule.check(URI.create("https://boxn--test.com")).isEmpty());
    }
}
