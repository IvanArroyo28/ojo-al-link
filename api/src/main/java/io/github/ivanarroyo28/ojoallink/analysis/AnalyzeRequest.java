package io.github.ivanarroyo28.ojoallink.analysis;

import jakarta.validation.constraints.NotBlank;

// Lo que ENTRA a POST /api/analyze: {"url": "..."}
public record AnalyzeRequest(@NotBlank String url) {
}
