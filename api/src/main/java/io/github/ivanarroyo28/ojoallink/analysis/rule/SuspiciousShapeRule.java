package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Formas que usan los enlaces falsos para confundir o esconder el dominio real:
 *   - muy largos, para que no se lea el final
 *   - con muchos subdominios: login.bancolombia.com.seguro.verifica.co
 *   - con muchos guiones en el dominio: bancolombia-pago-seguro-online.com
 * Cada una suma puntos por separado, y la razón dice cuáles encontró.
 */
@Component
public class SuspiciousShapeRule implements UrlRule {

    static final int POINTS_PER_SIGN = 15;
    static final int MAX_LENGTH = 100;
    static final int MAX_LABELS = 4;    // www.bancolombia.com.co tiene 4 partes y es normal
    static final int MAX_HYPHENS = 2;

    @Override
    public Optional<Finding> check(URI url) {
        String host = url.getHost();
        List<String> signs = new ArrayList<>();

        if (url.toString().length() > MAX_LENGTH) {
            signs.add("es muy largo");
        }
        if (host.split("\\.").length > MAX_LABELS) {
            signs.add("tiene muchos subdominios");
        }
        if (countHyphens(host) > MAX_HYPHENS) {
            signs.add("tiene muchos guiones en el dominio");
        }

        if (signs.isEmpty()) {
            return Optional.empty();
        }
        String reason = "El enlace tiene una forma rara: " + String.join(", ", signs) + ".";
        return Optional.of(new Finding(POINTS_PER_SIGN * signs.size(), reason));
    }

    // Los "xn--" del punycode ya los revisa InternationalDomainRule: no los contamos aquí.
    static int countHyphens(String host) {
        String withoutPunycode = host.toLowerCase().replace("xn--", "");
        return (int) withoutPunycode.chars().filter(c -> c == '-').count();
    }
}
