package io.github.ivanarroyo28.ojoallink.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS: le dice al navegador qué páginas pueden llamar a esta API.
 * En tu PC no hace falta (la web usa un proxy), pero cuando la web y la API estén publicadas
 * en direcciones distintas, el navegador bloquea la llamada si la dirección de la web no está aquí.
 * Las direcciones permitidas se cambian en application.properties, sin tocar código.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public CorsConfig(@Value("${ojoallink.cors.allowed-origins}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST")
                .allowedHeaders("Content-Type");
    }
}
