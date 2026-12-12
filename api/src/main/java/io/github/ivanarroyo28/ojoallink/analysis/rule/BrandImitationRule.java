package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.IDN;
import java.net.URI;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Detecta dominios que usan o imitan el nombre de una marca conocida sin ser su dominio oficial:
 *   bancolombia-seguro.com     usa el nombre tal cual
 *   bancol0mbia.com            cambia una letra (distancia de Levenshtein 1)
 *   bancolombía.com            le pone tilde (llega como xn--bancolomba-s8a)
 *   bancolombia.com.verifica.co  pone la marca como subdominio de otro dominio
 */
@Component
public class BrandImitationRule implements UrlRule {

    static final int POINTS = 60;

    /*
     * Una marca: el nombre que se busca en el dominio y sus dominios oficiales.
     * Es una lista inicial, con bancos y servicios que más imitan en Colombia.
     * Google y Amazon no están porque tienen un dominio por país (google.es, amazon.co.uk...)
     * y darían falsas alarmas; para agregarlas habría que listar todos sus dominios.
     */
    record Brand(String name, List<String> officialDomains) {
    }

    static final List<Brand> BRANDS = List.of(
            new Brand("bancolombia", List.of("bancolombia.com", "grupobancolombia.com")),
            new Brand("nequi", List.of("nequi.com.co")),
            new Brand("daviplata", List.of("daviplata.com")),
            new Brand("davivienda", List.of("davivienda.com")),
            new Brand("bbva", List.of("bbva.com.co", "bbva.com")),
            new Brand("bancodebogota", List.of("bancodebogota.com", "bancodebogota.com.co")),
            new Brand("dian", List.of("dian.gov.co")),
            new Brand("mercadolibre", List.of(
                    "mercadolibre.com.co", "mercadolibre.com", "mercadolibre.com.mx", "mercadolibre.com.ar")),
            new Brand("rappi", List.of("rappi.com.co", "rappi.com")),
            new Brand("paypal", List.of("paypal.com", "paypal.me")),
            new Brand("netflix", List.of("netflix.com")),
            new Brand("microsoft", List.of("microsoft.com")),
            new Brand("apple", List.of("apple.com")),
            new Brand("facebook", List.of("facebook.com", "facebook.net")),
            new Brand("instagram", List.of("instagram.com")),
            new Brand("whatsapp", List.of("whatsapp.com", "whatsapp.net"))
    );

    @Override
    public Optional<Finding> check(URI url) {
        String host = url.getHost().toLowerCase(Locale.ROOT);

        for (Brand brand : BRANDS) {
            if (isOfficial(host, brand)) {
                continue;
            }
            // Partimos el dominio en palabras: "bancolombia-seguro.com" → bancolombia, seguro, com
            for (String word : host.split("[.-]")) {
                if (looksLike(toPlainLetters(word), brand.name())) {
                    return Optional.of(new Finding(POINTS, reason(brand)));
                }
            }
        }
        return Optional.empty();
    }

    // bancolombia.com y sucursal.bancolombia.com son oficiales; bancolombia.com.evil.co no.
    static boolean isOfficial(String host, Brand brand) {
        for (String official : brand.officialDomains()) {
            if (host.equals(official) || host.endsWith("." + official)) {
                return true;
            }
        }
        return false;
    }

    static boolean looksLike(String word, String brandName) {
        if (word.equals(brandName)) {
            return true;
        }
        // Con nombres cortos, una letra de diferencia da muchas falsas alarmas
        // (apple → apply, bbva → bbc), así que solo comparamos nombres de 6 letras o más.
        if (brandName.length() < 6) {
            return false;
        }
        int allowed = brandName.length() >= 9 ? 2 : 1;
        return Levenshtein.distance(word, brandName) <= allowed;
    }

    /*
     * "xn--bancolomba-s8a" → "bancolombía" → "bancolombia".
     * IDN.toUnicode deshace el punycode; Normalizer separa la tilde de la letra (í = i + ´)
     * y el replaceAll borra esas marcas sueltas (\p{M}).
     */
    static String toPlainLetters(String word) {
        String unicode = IDN.toUnicode(word);
        return Normalizer.normalize(unicode, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private static String reason(Brand brand) {
        return "El dominio usa o imita el nombre de " + brand.name()
                + ", pero no es su dominio oficial (" + brand.officialDomains().getFirst() + ").";
    }
}
