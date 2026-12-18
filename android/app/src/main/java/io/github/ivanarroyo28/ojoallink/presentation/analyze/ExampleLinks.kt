package io.github.ivanarroyo28.ojoallink.presentation.analyze

// Enlaces para probar con un toque, los mismos de la web.
// Los falsos usan el dominio reservado .example, que no existe.
data class ExampleLink(val label: String, val url: String)

val EXAMPLE_LINKS = listOf(
    ExampleLink("Banco real", "https://www.bancolombia.com"),
    ExampleLink("Acortador", "https://bit.ly/3abcXYZ"),
    ExampleLink("Marca falsa", "https://bancolombia-seguro.example/login"),
    ExampleLink("Truco de la @", "http://bancolombia.com@pagina-falsa.example"),
)
