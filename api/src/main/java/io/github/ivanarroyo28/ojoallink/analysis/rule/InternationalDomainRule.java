package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;

/**
 * Detecta dominios con letras especiales: tildes (bancolombía.com) o letras de otros
 * alfabetos que se ven iguales a las latinas (una "а" cirílica en lugar de la "a").
 * Cuando llegan aquí ya vienen en punycode, así que toda parte del dominio que empieza
 * por "xn--" tenía al menos una de esas letras.
 */
@Component
public class InternationalDomainRule implements UrlRule {

    static final int POINTS = 30;
    static final String REASON =
            "El dominio usa letras especiales (con tilde o de otro alfabeto) que pueden imitar a una marca conocida.";

    private static final String PUNYCODE_PREFIX = "xn--";

    @Override
    public Optional<Finding> check(URI url) {
        String host = url.getHost().toLowerCase(Locale.ROOT);
        for (String label : host.split("\\.")) {
            if (label.startsWith(PUNYCODE_PREFIX)) {
                return Optional.of(new Finding(POINTS, REASON));
            }
        }
        return Optional.empty();
    }
}
