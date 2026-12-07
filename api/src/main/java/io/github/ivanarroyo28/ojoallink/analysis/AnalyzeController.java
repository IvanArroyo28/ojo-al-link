package io.github.ivanarroyo28.ojoallink.analysis;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AnalyzeController {
    @PostMapping ("/api/analyze")      // la anotación para peticiones POST
    public AnalysisResult analyze(@Valid @RequestBody AnalyzeRequest request) {
        return new AnalysisResult(
                request.url(),       // devolvemos el mismo enlace que llegó
                Verdict.SAFE,                 // el veredicto "seguro" del enum
                0,
                List.of("Análisis aún no implementado")
        );
    }
}
