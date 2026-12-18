package io.github.ivanarroyo28.ojoallink.presentation.analyze

import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult
import io.github.ivanarroyo28.ojoallink.domain.model.Verdict
import io.github.ivanarroyo28.ojoallink.domain.repository.UrlAnalysisRepository
import io.github.ivanarroyo28.ojoallink.domain.usecase.AnalyzeUrlUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyzeViewModelTest {

    private val result = AnalysisResult("https://bit.ly/x", Verdict.SUSPICIOUS, 30, listOf("Es un acortador"))

    // Repositorio falso que responde siempre lo mismo y anota qué le pidieron.
    private class FakeRepository(private val answer: AnalysisOutcome) : UrlAnalysisRepository {
        var receivedUrl: String? = null

        override suspend fun analyze(url: String): AnalysisOutcome {
            receivedUrl = url
            return answer
        }
    }

    // viewModelScope usa el hilo principal de Android; en la prueba lo cambiamos por uno controlado.
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(answer: AnalysisOutcome, repo: FakeRepository = FakeRepository(answer)) =
        AnalyzeViewModel(AnalyzeUrlUseCase(repo))

    @Test
    fun `muestra cargando y luego el resultado`() = runTest {
        val vm = viewModel(AnalysisOutcome.Success(result))
        vm.onUrlChange("https://bit.ly/x")

        vm.analyze()
        assertTrue(vm.uiState.value.isLoading)

        advanceUntilIdle()
        assertFalse(vm.uiState.value.isLoading)
        assertEquals(result, vm.uiState.value.result)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `un error del repositorio queda en el estado`() = runTest {
        val vm = viewModel(AnalysisOutcome.Failure(AnalysisError.NoConnection))
        vm.onUrlChange("https://bit.ly/x")

        vm.analyze()
        advanceUntilIdle()

        assertEquals(AnalysisError.NoConnection, vm.uiState.value.error)
        assertNull(vm.uiState.value.result)
    }

    @Test
    fun `sin enlace muestra EmptyUrl`() = runTest {
        val vm = viewModel(AnalysisOutcome.Success(result))

        vm.analyze()
        advanceUntilIdle()

        assertEquals(AnalysisError.EmptyUrl, vm.uiState.value.error)
    }

    @Test
    fun `escribir borra el error anterior`() = runTest {
        val vm = viewModel(AnalysisOutcome.Success(result))
        vm.analyze()
        advanceUntilIdle()

        vm.onUrlChange("h")

        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `un ejemplo escribe el enlace y lo analiza`() = runTest {
        val repo = FakeRepository(AnalysisOutcome.Success(result))
        val vm = viewModel(AnalysisOutcome.Success(result), repo)

        vm.analyzeExample("https://bit.ly/x")
        advanceUntilIdle()

        assertEquals("https://bit.ly/x", vm.uiState.value.url)
        assertEquals("https://bit.ly/x", repo.receivedUrl)
        assertEquals(result, vm.uiState.value.result)
    }

    @Test
    fun `un texto compartido se analiza solo con su enlace`() = runTest {
        val repo = FakeRepository(AnalysisOutcome.Success(result))
        val vm = viewModel(AnalysisOutcome.Success(result), repo)

        vm.onSharedText("Mira esto https://bit.ly/x !")
        advanceUntilIdle()

        assertEquals("https://bit.ly/x", vm.uiState.value.url)
        assertEquals("https://bit.ly/x", repo.receivedUrl)
    }
}
