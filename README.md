# ojo-al-link
Detector de enlaces sospechosos (phishing): API en Spring Boot, web en Angular y app Android.

## Partes

- [`api/`](api): API en Java 21 y Spring Boot. Recibe un enlace en `POST /api/analyze` y responde un veredicto (seguro, sospechoso o peligroso), un puntaje de 0 a 100 y las razones.
- [`web/`](web/README.md): pantalla en Angular 22 que usa la API.
- [`android/`](android/README.md): app en Kotlin y Jetpack Compose. Analiza enlaces que pegas o que compartes desde otras apps.

## Qué revisa

HTTPS, IP en vez de dominio, dominios internacionales (punycode), acortadores, imitación de marcas, el truco de la @ y enlaces con forma rara (muy largos, con muchos subdominios o guiones).

## Cómo correrlo

Mira [web/README.md](web/README.md): ahí están los pasos para levantar la API y la web juntas.
