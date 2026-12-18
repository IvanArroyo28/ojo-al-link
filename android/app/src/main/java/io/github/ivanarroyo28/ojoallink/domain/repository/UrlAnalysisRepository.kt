package io.github.ivanarroyo28.ojoallink.domain.repository

import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome

// Lo que el dominio necesita de afuera: analizar un enlace.
interface UrlAnalysisRepository {
    suspend fun analyze(url: String): AnalysisOutcome
}
