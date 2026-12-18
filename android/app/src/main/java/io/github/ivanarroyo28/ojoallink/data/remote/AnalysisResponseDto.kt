package io.github.ivanarroyo28.ojoallink.data.remote

import kotlinx.serialization.Serializable

// La respuesta de la API, tal como llega en JSON.
// El veredicto viene como texto: si mañana la API agrega uno nuevo, la app no se cae al leerlo.
@Serializable
data class AnalysisResponseDto(
    val url: String,
    val verdict: String,
    val score: Int,
    val reasons: List<String> = emptyList(),
)
