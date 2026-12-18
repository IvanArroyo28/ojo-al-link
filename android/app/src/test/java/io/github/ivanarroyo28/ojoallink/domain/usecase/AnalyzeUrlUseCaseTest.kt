package io.github.ivanarroyo28.ojoallink.domain.usecase

import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult
import io.github.ivanarroyo28.ojoallink.domain.model.Verdict
import io.github.ivanarroyo28.ojoallink.domain.repository.UrlAnalysisRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnalyzeUrlUseCaseTest {

    // Repositorio falso: guarda lo que le pidieron y responde lo que le digamos.
    private class FakeRepository(private val answer: AnalysisOutcome) : UrlAnalysisRepository {
        var receivedUrl: String? = null

        override suspend fun analyze(url: String): AnalysisOutcome {
            receivedUrl = url
            return answer
        }
    }

    private val safe = AnalysisOutcome.Success(
        AnalysisResult("https://www.bancolombia.com", Verdict.SAFE, 0, emptyList())
    )

    @Test
    fun `quita los espacios antes de llamar al repositorio`() = runTest {
        val repo = FakeRepository(safe)

        AnalyzeUrlUseCase(repo)("  https://www.bancolombia.com  ")

        assertEquals("https://www.bancolombia.com", repo.receivedUrl)
    }

    @Test
    fun `devuelve lo que responde el repositorio`() = runTest {
        val outcome = AnalyzeUrlUseCase(FakeRepository(safe))("https://www.bancolombia.com")

        assertEquals(safe, outcome)
    }

    @Test
    fun `un enlace vacio da EmptyUrl sin llamar al repositorio`() = runTest {
        val repo = FakeRepository(safe)

        val outcome = AnalyzeUrlUseCase(repo)("   ")

        assertEquals(AnalysisOutcome.Failure(AnalysisError.EmptyUrl), outcome)
        assertNull(repo.receivedUrl)
    }
}
