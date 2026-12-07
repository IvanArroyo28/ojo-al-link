package io.github.ivanarroyo28.ojoallink.analysis.rule;

// Lo que una regla encontró: cuántos puntos de riesgo suma y por qué.
public record Finding(int points, String reason) {
}
