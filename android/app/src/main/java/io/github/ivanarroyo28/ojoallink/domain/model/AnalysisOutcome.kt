package io.github.ivanarroyo28.ojoallink.domain.model

// El resultado de pedir un análisis: éxito o error.
sealed interface AnalysisOutcome {
    data class Success(val result: AnalysisResult) : AnalysisOutcome
    data class Failure(val error: AnalysisError) : AnalysisOutcome
}
