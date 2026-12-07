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

    // Cuatro grupos de 1 a 3 dígitos separados por puntos: 192.168.0.5
    private static final Pattern IPV4 = Pattern.compile("^\\d{1,3}(\\.\\d{1,3}){3}$");

    @Override
    public Optional<Finding> check(URI url) {
        String host = url.getHost();
        boolean isIpv4 = IPV4.matcher(host).matches();
        boolean isIpv6 = host.startsWith("["); // URI entrega las IPv6 entre corchetes: [::1]

        if (isIpv4 || isIpv6) {
            return Optional.of(new Finding(POINTS, REASON));
        }
        return Optional.empty();
    }
}
