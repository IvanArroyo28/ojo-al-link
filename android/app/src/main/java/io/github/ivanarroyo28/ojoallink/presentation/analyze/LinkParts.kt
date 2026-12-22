package io.github.ivanarroyo28.ojoallink.presentation.analyze

/** Un enlace partido en tres para resaltar el sitio al que de verdad lleva. */
data class LinkParts(val before: String, val host: String, val after: String)

private val SCHEME = Regex("^\\s*[a-z][a-z0-9+.-]*://", RegexOption.IGNORE_CASE)
private val PORT = Regex(":\\d*$")
private val HOST_END = charArrayOf('/', '?', '#', '\\')

/**
 * Hace lo mismo que web/src/app/shared/link-parts.ts.
 * Las tres partes juntas siempre dan el enlace original.
 */
fun linkParts(url: String): LinkParts {
    val scheme = SCHEME.find(url)?.value.orEmpty()
    val rest = url.substring(scheme.length)

    // El sitio termina en la primera /, ?, # o \ (el navegador lee \ como /).
    val end = rest.indexOfAny(HOST_END)
    val authority = if (end == -1) rest else rest.substring(0, end)

    // Todo lo que va antes de la última @ es un usuario, no el sitio. Ese es el truco de la @.
    val hostStart = authority.lastIndexOf('@') + 1
    val host = authority.substring(hostStart).replace(PORT, "")

    val from = scheme.length + hostStart
    return LinkParts(url.substring(0, from), host, url.substring(from + host.length))
}
