package io.github.ivanarroyo28.ojoallink.analysis;

import io.github.ivanarroyo28.ojoallink.analysis.rule.Finding;
import io.github.ivanarroyo28.ojoallink.analysis.rule.UrlRule;
import org.springframework.stereotype.Service;

import java.net.IDN;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * El "motor": pasa el enlace por todas las reglas, suma los puntos y decide el veredicto.
 * No sabe qué reglas existen; Spring le entrega la lista completa.
 */
@Service
public class UrlAnalyzer {

    static final String NO_FINDINGS = "No encontramos señales de riesgo con las reglas actuales.";
    static final int MAX_SCORE = 100;

    // "https://", "http://", "ftp://"... al inicio del texto
    private static final Pattern HAS_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*://");

    // Final de un dominio de internet: 2 o más letras (com, co, shop) o punycode (xn--p1ai).
    private static final Pattern TOP_LEVEL = Pattern.compile("^([a-z]{2,}|xn--[a-z0-9-]+)$");

    // Última parte con forma de número (192.168.0.5, 3232235521, 0xC0A80001): eso es una IP.
    private static final Pattern NUMERIC_LABEL = Pattern.compile("^(\\d+|0x[0-9a-f]*)$");

    private final List<UrlRule> rules;

    // Spring busca todas las clases @Component que implementan UrlRule y las pasa aquí.
    public UrlAnalyzer(List<UrlRule> rules) {
        this.rules = rules;
    }

    public AnalysisResult analyze(String rawUrl) {
        URI url = parse(rawUrl);

        int score = 0;
        List<String> reasons = new ArrayList<>();
        for (UrlRule rule : rules) {
            Optional<Finding> finding = rule.check(url);
            if (finding.isPresent()) {
                score += finding.get().points();
                reasons.add(finding.get().reason());
            }
        }

        score = Math.min(score, MAX_SCORE);
        if (reasons.isEmpty()) {
            reasons.add(NO_FINDINGS);
        }
        return new AnalysisResult(rawUrl, Verdict.fromScore(score), score, List.copyOf(reasons));
    }

    // Convierte el texto en un URI. Si no se puede, el enlace no es válido.
    static URI parse(String rawUrl) {
        String text = rawUrl.trim();
        if (!HAS_SCHEME.matcher(text).find()) {
            // La gente pega "bancolombia.com" sin protocolo. Sin "https://" no podemos suponer que es seguro.
            text = "http://" + text;
        }
        try {
            URI uri = new URI(text);
            if (uri.getHost() == null) {
                // Puede ser un dominio con tildes u otros alfabetos: intentamos pasarlo a ASCII.
                uri = withAsciiHost(uri);
            }
            if (uri.getHost() == null || !looksLikeInternetHost(uri.getHost())) {
                throw new InvalidUrlException();
            }
            return uri;
        } catch (URISyntaxException | IllegalArgumentException e) {
            // IllegalArgumentException: IDN no pudo convertir el dominio o el puerto no es un número.
            throw new InvalidUrlException();
        }
    }

    /**
     * ¿Este host puede existir en internet? "hola" o "localhost" no: no tienen final (.com, .co...).
     * Las IP sí pasan; de marcarlas como peligrosas se encarga IpAddressRule.
     */
    static boolean looksLikeInternetHost(String host) {
        if (host.startsWith("[")) {
            return true; // IPv6: URI la entrega entre corchetes, [::1]
        }
        String name = host.toLowerCase();
        if (name.endsWith(".")) {
            name = name.substring(0, name.length() - 1); // "google.com." es lo mismo que "google.com"
        }
        String lastLabel = name.substring(name.lastIndexOf('.') + 1);
        if (NUMERIC_LABEL.matcher(lastLabel).matches()) {
            return true; // es una IP
        }
        return name.contains(".") && TOP_LEVEL.matcher(lastLabel).matches();
    }

    /**
     * Lee el host como lo hace el navegador y, si es una IPv4, la devuelve en su forma normal "a.b.c.d".
     *   127.1          → 127.0.0.1   (forma corta: la última parte llena los bytes que faltan)
     *   0xc0.0xa8.0.5  → 192.168.0.5 (partes en hexadecimal)
     *   0300.0250.0.5  → 192.168.0.5 (partes en octal: empiezan con 0)
     * Devuelve null si no es una IP (es un dominio).
     * Lanza IllegalArgumentException si parece IP pero es imposible (999.999.999.999); parse lo vuelve 400.
     */
    static String normalizeIpv4(String host) {
        String[] parts = host.split("\\.", -1);
        if (parts.length > 4) {
            return null;
        }

        long[] numbers = new long[parts.length];
        for (int i = 0; i < parts.length; i++) {
            Long number = parseIpPart(parts[i]);
            if (number == null) {
                return null; // una parte no es número: es un dominio
            }
            numbers[i] = number;
        }

        int last = numbers.length - 1;
        for (int i = 0; i < last; i++) {
            if (numbers[i] > 255) {
                throw new IllegalArgumentException("Parte de IP mayor que 255");
            }
        }
        // La última parte ocupa los bytes que faltan: con 2 partes, 3 bytes; con 4 partes, 1 byte.
        int bytesLeft = 4 - last;
        if (numbers[last] >= 1L << (8 * bytesLeft)) {
            throw new IllegalArgumentException("La última parte de la IP es muy grande");
        }

        long value = numbers[last];
        for (int i = 0; i < last; i++) {
            value += numbers[i] << (8 * (3 - i));
        }
        return (value >> 24 & 255) + "." + (value >> 16 & 255) + "." + (value >> 8 & 255) + "." + (value & 255);
    }

    // "0x1f" → 31 (hexadecimal), "010" → 8 (octal), "10" → 10. Si no es número, null.
    private static Long parseIpPart(String part) {
        String p = part.toLowerCase();
        try {
            if (p.startsWith("0x")) {
                return p.length() == 2 ? 0L : Long.parseLong(p.substring(2), 16);
            }
            if (p.length() > 1 && p.startsWith("0")) {
                return Long.parseLong(p.substring(1), 8);
            }
            return Long.parseLong(p);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * java.net.URI solo acepta dominios en ASCII. Con "bancolombía.com" no da error,
     * pero getHost() devuelve null y nos quedamos sin dominio que revisar.
     * Los navegadores sí abren esos enlaces: convierten el dominio a "punycode"
     * (bancolombía.com → xn--bancolomba-s8a.com). Aquí hacemos lo mismo con IDN.toASCII.
     */
    private static URI withAsciiHost(URI uri) throws URISyntaxException {
        String authority = uri.getAuthority(); // [usuario@]dominio[:puerto]
        if (authority == null) {
            return uri;
        }

        String userInfo = null;
        int at = authority.lastIndexOf('@');
        if (at >= 0) {
            userInfo = authority.substring(0, at);
            authority = authority.substring(at + 1);
        }

        int port = -1;
        int colon = authority.lastIndexOf(':');
        if (colon >= 0) {
            port = Integer.parseInt(authority.substring(colon + 1));
            authority = authority.substring(0, colon);
        }

        // "192.168.0.5." con punto final es la misma dirección que "192.168.0.5".
        String host = authority.endsWith(".") ? authority.substring(0, authority.length() - 1) : authority;
        String ip = normalizeIpv4(host);
        String asciiHost = ip != null ? ip : IDN.toASCII(host);
        return new URI(uri.getScheme(), userInfo, asciiHost, port, uri.getPath(), uri.getQuery(), uri.getFragment());
    }
}
