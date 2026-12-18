package io.github.ivanarroyo28.ojoallink.presentation.share

// Busca el primer enlace http o https dentro de un texto.
private val LINK = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)

// Signos que suelen quedar pegados al final de un enlace dentro de una frase.
private val TRAILING_PUNCTUATION = charArrayOf('.', ',', ';', ':', '!', '?', ')', ']', '"', '\'')

/**
 * Cuando compartes desde WhatsApp o el correo, llega el mensaje entero, no solo el enlace.
 * Esta función saca el primer enlace del texto. Si no hay ninguno con http, devuelve el texto
 * limpio, porque la API también entiende cosas como "bancolombia.com".
 */
fun extractLink(sharedText: String): String {
    val link = LINK.find(sharedText)?.value ?: return sharedText.trim()
    return link.trimEnd(*TRAILING_PUNCTUATION)
}
