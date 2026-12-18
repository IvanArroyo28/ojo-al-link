package io.github.ivanarroyo28.ojoallink.domain.model

// Los errores que la pantalla sabe mostrar.
sealed interface AnalysisError {
    // El usuario no escribió nada.
    data object EmptyUrl : AnalysisError

    // La API dijo que el enlace no es válido, con su mensaje.
    data class Rejected(val message: String) : AnalysisError

    // No hubo conexión con la API.
    data object NoConnection : AnalysisError

    // Cualquier otra cosa.
    data object Unknown : AnalysisError
}
