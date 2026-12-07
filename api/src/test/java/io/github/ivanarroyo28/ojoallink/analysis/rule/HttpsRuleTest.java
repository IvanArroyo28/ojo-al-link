package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpsRuleTest {

    private final HttpsRule rule = new HttpsRule();

    @Test
    void httpsLinkHasNoFinding() {
        assertTrue(rule.check(URI.create("https://www.bancolombia.com")).isEmpty());
    }

    @Test
    void httpLinkIsFlagged() {
        Optional<Finding> finding = rule.check(URI.create("http://example.com"));

        assertTrue(finding.isPresent());
        assertEquals(HttpsRule.POINTS, finding.get().points());
    }

    @Test
    void schemeIsCaseInsensitive() {
        assertTrue(rule.check(URI.create("HTTPS://example.com")).isEmpty());
    }
}
