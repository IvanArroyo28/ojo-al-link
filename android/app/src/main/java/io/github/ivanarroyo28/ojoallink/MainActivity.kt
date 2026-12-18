package io.github.ivanarroyo28.ojoallink

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.ivanarroyo28.ojoallink.presentation.analyze.AnalyzeScreen
import io.github.ivanarroyo28.ojoallink.presentation.analyze.AnalyzeViewModel
import io.github.ivanarroyo28.ojoallink.ui.theme.OjoAlLinkTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Hilt crea el ViewModel con su caso de uso ya listo.
    private val viewModel: AnalyzeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Solo la primera vez: si giras el teléfono, el ViewModel ya tiene el resultado.
        if (savedInstanceState == null) handleSharedLink(intent)
        setContent {
            OjoAlLinkTheme {
                // collectAsStateWithLifecycle deja de escuchar cuando la app no está en pantalla.
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AnalyzeScreen(
                        state = state,
                        onUrlChange = viewModel::onUrlChange,
                        onAnalyze = viewModel::analyze,
                        onExample = viewModel::analyzeExample,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    // Si la app ya estaba abierta, el nuevo enlace compartido llega por aquí.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleSharedLink(intent)
    }

    private fun handleSharedLink(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        viewModel.onSharedText(text)
    }
}
