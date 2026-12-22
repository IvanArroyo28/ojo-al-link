package io.github.ivanarroyo28.ojoallink.presentation.analyze

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkPartsTest {

    private fun assertHost(expected: String, url: String) {
        val parts = linkParts(url)
        assertEquals(expected, parts.host)
        assertEquals(url, parts.before + parts.host + parts.after)
    }

    @Test
    fun `resalta el sitio en un enlace normal`() {
        assertHost("www.bancolombia.com", "https://www.bancolombia.com")
        assertHost("bit.ly", "bit.ly/3abc")
    }

    @Test
    fun `con el truco de la arroba el sitio es lo que va despues`() {
        assertHost("pagina-falsa.example", "http://bancolombia.com@pagina-falsa.example")
        assertHost("192.168.0.5", "http://bancolombia.com@192.168.0.5:8080/login")
    }

    @Test
    fun `una arroba o un banco despues del sitio no cambian el sitio`() {
        assertHost("evil.example", "https://evil.example?x=@bancolombia.com")
        assertHost("evil.example", "https://evil.example\\@bancolombia.com")
        assertHost("evil.example", "https://evil.example/https://bancolombia.com")
    }
}
