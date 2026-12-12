package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Optional;

/**
 * El truco de la @: en https://bancolombia.com@evil.co el navegador ignora todo lo que va
 * antes de la @ (lo toma como usuario) y abre evil.co. Una persona solo ve "bancolombia.com".
 */
@Component
public class UserInfoRule implements UrlRule {

    static final int POINTS = 40;
    static final String REASON =
            "El enlace tiene una @: el navegador ignora lo que va antes y te lleva a otro sitio.";

    @Override
    public Optional<Finding> check(URI url) {
        if (url.getRawUserInfo() != null) {
            return Optional.of(new Finding(POINTS, REASON));
        }
        return Optional.empty();
    }
}
