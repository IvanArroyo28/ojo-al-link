package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
public class IpAddressRule implements UrlRule {

    static final int POINTS = 40;
    static final String REASON =
            "El enlace usa una dirección IP en vez de un nombre de dominio, algo típico de páginas falsas.";

    /*
     * Los navegadores tratan como IP cualquier dominio cuya ÚLTIMA parte sea un número.
     * Así, la IP 192.168.0.5 también se puede escribir como:
     *   3232235521        (un solo número decimal)
     *   0xC0A80001        (hexadecimal)
     * Y 010.0.0.1 no es 10.0.0.1 sino 8.0.0.1, porque el 0 inicial lo vuelve octal.
     * Por eso no basta con buscar "cuatro grupos de números": miramos la última parte.
     * Si es un número decimal, o "0x" seguido de dígitos hexadecimales, es una IP.
     */
    private static final Pattern NUMBER = Pattern.compile("^(\\d+|0[xX][0-9a-fA-F]*)$");

    @Override
    public Optional<Finding> check(URI url) {
        String host = url.getHost();
        boolean isIpv6 = host.startsWith("["); // URI entrega las IPv6 entre corchetes: [::1]

        if (isIpv6 || endsInNumber(host)) {
            return Optional.of(new Finding(POINTS, REASON));
        }
        return Optional.empty();
    }

    static boolean endsInNumber(String host) {
        String lastLabel = host.substring(host.lastIndexOf('.') + 1);
        return NUMBER.matcher(lastLabel).matches();
    }
}
