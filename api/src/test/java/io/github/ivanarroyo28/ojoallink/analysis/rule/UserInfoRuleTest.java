package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserInfoRuleTest {

    private final UserInfoRule rule = new UserInfoRule();

    @Test
    void atSignBeforeTheDomainIsFlagged() {
        URI url = URI.create("https://bancolombia.com@evil.co/login");

        assertEquals("evil.co", url.getHost()); // así lo ve el navegador
        assertTrue(rule.check(url).isPresent());
    }

    @Test
    void atSignInThePathIsNotFlagged() {
        // Una @ después del dominio no engaña: el dominio sigue siendo instagram.com
        assertTrue(rule.check(URI.create("https://www.instagram.com/@ivan")).isEmpty());
    }

    @Test
    void normalLinkIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.bancolombia.com")).isEmpty());
    }
}
