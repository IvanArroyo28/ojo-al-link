package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IpAddressRuleTest {

    private final IpAddressRule rule = new IpAddressRule();

    @Test
    void ipv4IsFlagged() {
        assertTrue(rule.check(URI.create("http://192.168.0.5/login")).isPresent());
    }

    @Test
    void ipv6IsFlagged() {
        assertTrue(rule.check(URI.create("http://[::1]/login")).isPresent());
    }

    @Test
    void normalDomainIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://www.nequi.com.co")).isEmpty());
    }

    @Test
    void domainWithNumbersIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://123tienda.com")).isEmpty());
        assertTrue(rule.check(URI.create("https://1.2.3.4.example.com")).isEmpty());
    }
}
