package io.github.ivanarroyo28.ojoallink.health;

/**
 * Respuesta del endpoint de salud: indica que la API está viva.
 *
 * @param status estado del servicio ("ok" si responde).
 * @param app    nombre de la aplicación.
 */
public record HealthResponse(String status, String app) {
}
