package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Optional;

@Component
public class HttpsRule implements UrlRule {

    static final int POINTS = 20;
    static final String REASON = "El enlace no usa HTTPS, así que la conexión no va cifrada.";

    @Override
    public Optional<Finding> check(URI url) {
        if ("https".equalsIgnoreCase(url.getScheme())) {
            return Optional.empty();
        }
        return Optional.of(new Finding(POINTS, REASON));
    }
}
