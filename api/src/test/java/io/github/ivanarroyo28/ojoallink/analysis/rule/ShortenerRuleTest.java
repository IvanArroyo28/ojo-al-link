package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortenerRuleTest {

    private final ShortenerRule rule = new ShortenerRule();

    @Test
    void knownShortenerIsFlagged() {
        Optional<Finding> finding = rule.check(URI.create("https://bit.ly/3xYz9"));

        assertTrue(finding.isPresent());
        assertEquals(ShortenerRule.POINTS, finding.get().points());
    }

    @Test
    void shortenerWithWwwIsFlagged() {
        assertTrue(rule.check(URI.create("https://www.tinyurl.com/abc")).isPresent());
    }

    @Test
    void uppercaseHostIsFlagged() {
        assertTrue(rule.check(URI.create("https://BIT.LY/abc")).isPresent());
    }

    @Test
    void normalDomainIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.bancolombia.com")).isEmpty());
    }

    @Test
    void domainThatOnlyEndsLikeAShortenerIsNotFlagged() {
        // "rabbit.ly" termina en "bit.ly" como texto, pero es otro dominio
        assertTrue(rule.check(URI.create("https://rabbit.ly/abc")).isEmpty());
    }
}
