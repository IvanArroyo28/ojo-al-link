package io.github.ivanarroyo28.ojoallink.data.repository

import io.github.ivanarroyo28.ojoallink.data.remote.AnalysisResponseDto
import io.github.ivanarroyo28.ojoallink.data.remote.AnalyzeRequestDto
import io.github.ivanarroyo28.ojoallink.data.remote.OjoAlLinkApi
import io.github.ivanarroyo28.ojoallink.data.remote.ProblemDetailDto
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult
import io.github.ivanarroyo28.ojoallink.domain.model.Verdict
import io.github.ivanarroyo28.ojoallink.domain.repository.UrlAnalysisRepository
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Cumple el contrato del dominio llamando a la API con Retrofit.
 * Aquí se traducen las excepciones de red a los errores que la pantalla entiende.
 */
class RemoteUrlAnalysisRepository @Inject constructor(
    private val api: OjoAlLinkApi,
    private val json: Json,
) : UrlAnalysisRepository {

    override suspend fun analyze(url: String): AnalysisOutcome =
        try {
            val result = api.analyze(AnalyzeRequestDto(url)).toDomain()
            if (result != null) {
                AnalysisOutcome.Success(result)
            } else {
                AnalysisOutcome.Failure(AnalysisError.Unknown)
            }
        } catch (e: HttpException) {
            // La API respondió, pero con un error (400, 500...).
            AnalysisOutcome.Failure(e.toAnalysisError())
        } catch (e: IOException) {
            // No hubo respuesta: sin internet, API apagada o se acabó el tiempo.
            AnalysisOutcome.Failure(AnalysisError.NoConnection)
        } catch (e: SerializationException) {
            // Llegó algo que no es el JSON que esperábamos.
            AnalysisOutcome.Failure(AnalysisError.Unknown)
        }

    // Los 4xx son culpa del enlace: mostramos el "detail" que manda la API.
    private fun HttpException.toAnalysisError(): AnalysisError {
        if (code() !in 400..499) return AnalysisError.Unknown
        val body = response()?.errorBody()?.string().orEmpty()
        val detail = try {
            json.decodeFromString<ProblemDetailDto>(body).detail
        } catch (e: SerializationException) {
            null
        }
        return if (detail.isNullOrBlank()) AnalysisError.Unknown else AnalysisError.Rejected(detail)
    }
}

// De la forma de la API a la forma del dominio. Si el veredicto no existe, devuelve null.
private fun AnalysisResponseDto.toDomain(): AnalysisResult? {
    val verdict = Verdict.entries.firstOrNull { it.name == verdict } ?: return null
    return AnalysisResult(url = url, verdict = verdict, score = score, reasons = reasons)
}
