package io.github.ivanarroyo28.ojoallink.analysis;
import jakarta.validation.constraints.NotBlank;


public record AnalyzeRequest(@NotBlank String url) {
}
