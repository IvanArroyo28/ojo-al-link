package io.github.ivanarroyo28.ojoallink.presentation.share

import org.junit.Assert.assertEquals
import org.junit.Test

class SharedTextTest {

    @Test
    fun `saca el enlace de un mensaje`() {
        assertEquals("https://bit.ly/3abc", extractLink("Gánate un premio aquí https://bit.ly/3abc antes de hoy"))
    }

    @Test
    fun `quita la puntuacion pegada al final`() {
        assertEquals("https://bancolombia.com/login", extractLink("Entra ya (https://bancolombia.com/login)."))
    }

    @Test
    fun `si hay varios enlaces toma el primero`() {
        assertEquals("http://a.example", extractLink("http://a.example y https://b.example"))
    }

    @Test
    fun `sin http devuelve el texto limpio`() {
        assertEquals("bancolombia.com", extractLink("  bancolombia.com \n"))
    }
}
