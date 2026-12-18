package io.github.ivanarroyo28.ojoallink.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

// Retrofit crea la implementación de esta interfaz: cada función es una llamada HTTP.
interface OjoAlLinkApi {
    @POST("api/analyze")
    suspend fun analyze(@Body request: AnalyzeRequestDto): AnalysisResponseDto
}
