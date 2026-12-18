package io.github.ivanarroyo28.ojoallink.data.remote

import kotlinx.serialization.Serializable

// Los errores de la API llegan como "Problem Details": el texto para la persona va en "detail".
@Serializable
data class ProblemDetailDto(val detail: String? = null)
