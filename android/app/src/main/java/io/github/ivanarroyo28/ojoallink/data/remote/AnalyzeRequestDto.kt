package io.github.ivanarroyo28.ojoallink.data.remote

import kotlinx.serialization.Serializable

// Lo que se envía a POST /api/analyze: {"url": "..."}
@Serializable
data class AnalyzeRequestDto(val url: String)
