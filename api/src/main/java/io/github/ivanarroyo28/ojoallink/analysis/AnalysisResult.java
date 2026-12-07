package io.github.ivanarroyo28.ojoallink.analysis;
import java.util.List;

public record AnalysisResult(
        String url,
        Verdict verdict,
        int score,
        List<String> reasons
) {
}
