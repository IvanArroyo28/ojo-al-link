package io.github.ivanarroyo28.ojoallink.domain.usecase

import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome
import io.github.ivanarroyo28.ojoallink.domain.repository.UrlAnalysisRepository

// Analiza un enlace: limpia el texto y, si hay algo, se lo pasa al repositorio.
class AnalyzeUrlUseCase(private val repository: UrlAnalysisRepository) {
    suspend operator fun invoke(rawUrl: String): AnalysisOutcome {
        val url = rawUrl.trim()
        if (url.isEmpty()) return AnalysisOutcome.Failure(AnalysisError.EmptyUrl)
        return repository.analyze(url)
    }
}
