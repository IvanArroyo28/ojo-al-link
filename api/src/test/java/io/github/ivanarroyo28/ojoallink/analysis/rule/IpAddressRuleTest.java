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

    @Test
    void ipAsSingleDecimalNumberIsFlagged() {
        // 3232235521 = 192.168.0.5 escrita como un solo número
        assertTrue(rule.check(URI.create("http://3232235521/login")).isPresent());
    }

    @Test
    void ipInHexadecimalIsFlagged() {
        // 0xC0A80001 = 192.168.0.5 en hexadecimal
        assertTrue(rule.check(URI.create("http://0xC0A80001/login")).isPresent());
        assertTrue(rule.check(URI.create("http://0xc0a80001/login")).isPresent());
    }

    @Test
    void ipWithOctalPartsIsFlagged() {
        // El navegador lee 010 como 8 (octal): esto abre 8.0.0.1
        assertTrue(rule.check(URI.create("http://010.0.0.1/login")).isPresent());
    }

    @Test
    void domainEndingInLettersIsNotFlagged() {
        assertTrue(rule.check(URI.create("https://0xcafe.com")).isEmpty());
        assertTrue(rule.check(URI.create("https://3232235521.co")).isEmpty());
    }
}
