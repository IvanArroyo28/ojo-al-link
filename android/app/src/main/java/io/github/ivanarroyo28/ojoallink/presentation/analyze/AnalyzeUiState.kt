package io.github.ivanarroyo28.ojoallink.presentation.analyze

import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult

// Todo lo que la pantalla necesita para dibujarse. La pantalla solo lee esto; no decide nada.
data class AnalyzeUiState(
    val url: String = "",
    val isLoading: Boolean = false,
    val result: AnalysisResult? = null,
    val error: AnalysisError? = null,
)
