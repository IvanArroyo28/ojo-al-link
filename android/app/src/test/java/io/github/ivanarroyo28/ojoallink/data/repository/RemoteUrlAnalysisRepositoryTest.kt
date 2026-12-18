package io.github.ivanarroyo28.ojoallink.data.repository

import io.github.ivanarroyo28.ojoallink.data.remote.OjoAlLinkApi
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult
import io.github.ivanarroyo28.ojoallink.domain.model.Verdict
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Prueba el repositorio contra un servidor falso (MockWebServer) que corre en la misma prueba.
 * Así se revisa el JSON y los errores de verdad, sin depender de que la API esté encendida.
 */
class RemoteUrlAnalysisRepositoryTest {

    private val json = Json { ignoreUnknownKeys = true }
    private lateinit var server: MockWebServer
    private lateinit var repository: RemoteUrlAnalysisRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val client = OkHttpClient.Builder()
            .readTimeout(1, TimeUnit.SECONDS)
            .build()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OjoAlLinkApi::class.java)
        repository = RemoteUrlAnalysisRepository(api, json)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun respond(code: Int, body: String) {
        server.enqueue(
            MockResponse.Builder()
                .code(code)
                .addHeader("Content-Type", "application/json")
                .body(body)
                .build()
        )
    }

    @Test
    fun `envia el enlace en el cuerpo y lee la respuesta`() = runTest {
        respond(
            200,
            """{"url":"http://bit.ly/x","verdict":"SUSPICIOUS","score":30,"reasons":["Es un acortador"],"extra":1}""",
        )

        val outcome = repository.analyze("http://bit.ly/x")

        val expected = AnalysisResult("http://bit.ly/x", Verdict.SUSPICIOUS, 30, listOf("Es un acortador"))
        assertEquals(AnalysisOutcome.Success(expected), outcome)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/analyze", request.url.encodedPath)
        assertEquals("""{"url":"http://bit.ly/x"}""", request.body?.utf8())
    }

    @Test
    fun `un 400 con detail se vuelve Rejected con ese mensaje`() = runTest {
        respond(400, """{"status":400,"detail":"El enlace no es válido."}""")

        val outcome = repository.analyze("esto no es un link")

        assertEquals(AnalysisOutcome.Failure(AnalysisError.Rejected("El enlace no es válido.")), outcome)
    }

    @Test
    fun `un 500 se vuelve Unknown`() = runTest {
        respond(500, """{"status":500}""")

        assertEquals(AnalysisOutcome.Failure(AnalysisError.Unknown), repository.analyze("https://a.com"))
    }

    @Test
    fun `un veredicto que no conocemos se vuelve Unknown`() = runTest {
        respond(200, """{"url":"https://a.com","verdict":"MAYBE","score":5,"reasons":[]}""")

        assertEquals(AnalysisOutcome.Failure(AnalysisError.Unknown), repository.analyze("https://a.com"))
    }

    @Test
    fun `si el servidor no responde es NoConnection`() = runTest {
        server.close()

        val outcome = repository.analyze("https://a.com")

        assertTrue(outcome == AnalysisOutcome.Failure(AnalysisError.NoConnection))
    }
}
