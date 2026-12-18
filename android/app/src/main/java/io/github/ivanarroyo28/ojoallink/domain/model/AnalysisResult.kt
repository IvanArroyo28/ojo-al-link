package io.github.ivanarroyo28.ojoallink.domain.model

// Lo que la app sabe de un enlace ya analizado.
data class AnalysisResult(
    val url: String,
    val verdict: Verdict,
    val score: Int,
    val reasons: List<String>,
)
