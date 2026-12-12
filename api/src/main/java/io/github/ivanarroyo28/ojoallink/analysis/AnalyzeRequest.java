package io.github.ivanarroyo28.ojoallink.analysis;

import jakarta.validation.constraints.NotBlank;

// Lo que ENTRA a POST /api/analyze: {"url": "..."}
// El "message" es lo que verá el usuario si manda el enlace vacío.
public record AnalyzeRequest(@NotBlank(message = AnalyzeRequest.EMPTY_URL) String url) {

    public static final String EMPTY_URL = "Escribe o pega un enlace para analizarlo.";
}
