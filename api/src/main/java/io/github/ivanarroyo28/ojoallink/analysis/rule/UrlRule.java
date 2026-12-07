package io.github.ivanarroyo28.ojoallink.analysis.rule;

import java.net.URI;
import java.util.Optional;

/**
 * Una regla revisa UNA sola señal de riesgo.
 * Si la encuentra, devuelve un Finding; si no, Optional.empty().
 * Para agregar una regla nueva: crea una clase @Component que implemente esta interfaz. Nada más.
 */
public interface UrlRule {

    Optional<Finding> check(URI url);
}
