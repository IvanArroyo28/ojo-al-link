package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Detecta acortadores de enlaces (bit.ly, tinyurl...). No son malos por sí mismos,
 * pero esconden a qué página te llevan, y por eso los usan mucho en mensajes de phishing.
 */
@Component
public class ShortenerRule implements UrlRule {

    static final int POINTS = 30;
    static final String REASON =
            "El enlace usa un acortador, que esconde a qué página te lleva de verdad.";

    // Set: buscar en él es inmediato, sin recorrer la lista entera.
    static final Set<String> SHORTENERS = Set.of(
            "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd", "buff.ly",
            "cutt.ly", "rebrand.ly", "shorturl.at", "tiny.cc", "rb.gy", "t.ly",
            "s.id", "bl.ink", "lnkd.in", "short.io", "v.gd", "tr.im", "x.co"
    );

    @Override
    public Optional<Finding> check(URI url) {
        String host = url.getHost().toLowerCase(Locale.ROOT);
        if (host.startsWith("www.")) {
            host = host.substring("www.".length());
        }
        if (SHORTENERS.contains(host)) {
            return Optional.of(new Finding(POINTS, REASON));
        }
        return Optional.empty();
    }
}
