package io.github.ivanarroyo28.ojoallink.presentation.analyze

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisOutcome
import io.github.ivanarroyo28.ojoallink.domain.usecase.AnalyzeUrlUseCase
import io.github.ivanarroyo28.ojoallink.presentation.share.extractLink
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Guarda el estado de la pantalla y sobrevive cuando giras el teléfono.
 * La pantalla le avisa lo que hizo la persona (escribir, tocar Analizar) y él actualiza el estado.
 */
@HiltViewModel
class AnalyzeViewModel @Inject constructor(
    private val analyzeUrl: AnalyzeUrlUseCase,
) : ViewModel() {

    // Privado y mutable adentro; afuera solo se puede leer.
    private val _uiState = MutableStateFlow(AnalyzeUiState())
    val uiState: StateFlow<AnalyzeUiState> = _uiState.asStateFlow()

    private var analysisJob: Job? = null

    fun onUrlChange(url: String) {
        // Al escribir, el error anterior ya no aplica.
        _uiState.update { it.copy(url = url, error = null) }
    }

    fun analyze() {
        val url = _uiState.value.url
        // Si ya había un análisis en curso, lo cancelamos: solo importa el último.
        analysisJob?.cancel()
        _uiState.update { it.copy(isLoading = true, result = null, error = null) }
        analysisJob = viewModelScope.launch {
            when (val outcome = analyzeUrl(url)) {
                is AnalysisOutcome.Success ->
                    _uiState.update { it.copy(isLoading = false, result = outcome.result) }
                is AnalysisOutcome.Failure ->
                    _uiState.update { it.copy(isLoading = false, error = outcome.error) }
            }
        }
    }

    // Los botones de ejemplo escriben el enlace y lo analizan de una vez.
    fun analyzeExample(url: String) {
        onUrlChange(url)
        analyze()
    }

    // Texto que llegó desde otra app con "Compartir": sacamos el enlace y lo analizamos.
    fun onSharedText(text: String) {
        analyzeExample(extractLink(text))
    }
}
