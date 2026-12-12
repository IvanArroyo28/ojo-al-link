package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuspiciousShapeRuleTest {

    private final SuspiciousShapeRule rule = new SuspiciousShapeRule();

    @Test
    void normalLinkIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.bancolombia.com.co/personas")).isEmpty());
    }

    @Test
    void veryLongLinkIsFlagged() {
        String longPath = "/a".repeat(60);
        Optional<Finding> finding = rule.check(URI.create("https://ejemplo.com" + longPath));

        assertTrue(finding.isPresent());
        assertEquals(SuspiciousShapeRule.POINTS_PER_SIGN, finding.get().points());
        assertTrue(finding.get().reason().contains("muy largo"));
    }

    @Test
    void manySubdomainsAreFlagged() {
        Optional<Finding> finding = rule.check(URI.create("https://login.bancolombia.com.seguro.co"));

        assertTrue(finding.isPresent());
        assertTrue(finding.get().reason().contains("subdominios"));
    }

    @Test
    void manyHyphensAreFlagged() {
        assertTrue(rule.check(URI.create("https://bancolombia-pago-seguro-online.com")).isPresent());
        assertTrue(rule.check(URI.create("https://pago-seguro.com")).isEmpty()); // 1 guion es normal
    }

    @Test
    void punycodeHyphensDoNotCount() {
        assertEquals(1, SuspiciousShapeRule.countHyphens("xn--bancolomba-s8a.com"));
        assertTrue(rule.check(URI.create("https://xn--bancolomba-s8a.com")).isEmpty());
    }

    @Test
    void severalSignsAddUp() {
        Optional<Finding> finding =
                rule.check(URI.create("https://a.b.c.mi-banco-pago-seguro.co/" + "x".repeat(100)));

        assertTrue(finding.isPresent());
        assertEquals(3 * SuspiciousShapeRule.POINTS_PER_SIGN, finding.get().points());
    }
}
