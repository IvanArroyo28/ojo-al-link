package io.github.ivanarroyo28.ojoallink.analysis;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AnalyzeController {

    private final UrlAnalyzer analyzer;

    // Inyección por constructor: Spring crea el UrlAnalyzer y nos lo entrega.
    public AnalyzeController(UrlAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    @PostMapping("/api/analyze")
    public AnalysisResult analyze(@Valid @RequestBody AnalyzeRequest request) {
        // El controlador solo recibe y responde; el análisis lo hace UrlAnalyzer.
        return analyzer.analyze(request.url());
    }
}
