package io.github.ivanarroyo28.ojoallink.presentation.analyze

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.ivanarroyo28.ojoallink.R
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult
import io.github.ivanarroyo28.ojoallink.domain.model.Verdict
import io.github.ivanarroyo28.ojoallink.ui.theme.OjoAlLinkTheme

/**
 * La pantalla principal. No tiene estado propio: recibe el estado y avisa los eventos hacia arriba.
 * Eso permite verla en la vista previa sin ViewModel ni red.
 */
@Composable
fun AnalyzeScreen(
    state: AnalyzeUiState,
    onUrlChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onExample: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.analyze_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.analyze_intro), style = MaterialTheme.typography.bodyMedium)

        OutlinedTextField(
            value = state.url,
            onValueChange = onUrlChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.analyze_url_label)) },
            placeholder = { Text("https://...") },
            singleLine = true,
            isError = state.error != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go,
                autoCorrectEnabled = false,
            ),
            keyboardActions = KeyboardActions(onGo = { onAnalyze() }),
        )

        state.error?.let { error ->
            Text(errorMessage(error), color = MaterialTheme.colorScheme.error)
        }

        Button(onClick = onAnalyze, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (state.isLoading) R.string.analyze_loading else R.string.analyze_button))
        }

        Text(stringResource(R.string.examples_title), style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EXAMPLE_LINKS.forEach { example ->
                SuggestionChip(
                    onClick = { onExample(example.url) },
                    label = { Text(example.label) },
                    enabled = !state.isLoading,
                )
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        state.result?.let { result -> ResultCard(result) }
    }
}

@Composable
private fun ResultCard(result: AnalysisResult, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VerdictBadge(result.verdict)
            Text(
                result.url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(R.string.result_score, result.score), style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { result.score / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = verdictColor(result.verdict),
            )
            Text(stringResource(R.string.result_reasons), style = MaterialTheme.typography.titleSmall)
            result.reasons.forEach { reason ->
                Text("• $reason", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// El color ayuda, pero el texto y el ícono también dicen el veredicto, para quien no distingue colores.
@Composable
private fun VerdictBadge(verdict: Verdict) {
    Surface(color = verdictColor(verdict), contentColor = Color.White, shape = MaterialTheme.shapes.small) {
        Text(
            text = "${verdictIcon(verdict)}  ${stringResource(verdictLabel(verdict))}",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

private fun verdictColor(verdict: Verdict): Color = when (verdict) {
    Verdict.SAFE -> Color(0xFF1B5E20)
    Verdict.SUSPICIOUS -> Color(0xFF8D5A00)
    Verdict.DANGEROUS -> Color(0xFFB71C1C)
}

private fun verdictIcon(verdict: Verdict): String = when (verdict) {
    Verdict.SAFE -> "✓"
    Verdict.SUSPICIOUS -> "!"
    Verdict.DANGEROUS -> "✕"
}

@StringRes
private fun verdictLabel(verdict: Verdict): Int = when (verdict) {
    Verdict.SAFE -> R.string.verdict_safe
    Verdict.SUSPICIOUS -> R.string.verdict_suspicious
    Verdict.DANGEROUS -> R.string.verdict_dangerous
}

@Composable
private fun errorMessage(error: AnalysisError): String = when (error) {
    AnalysisError.EmptyUrl -> stringResource(R.string.error_empty_url)
    is AnalysisError.Rejected -> error.message
    AnalysisError.NoConnection -> stringResource(R.string.error_no_connection)
    AnalysisError.Unknown -> stringResource(R.string.error_unknown)
}

@Preview(showBackground = true)
@Composable
private fun AnalyzeScreenEmptyPreview() {
    OjoAlLinkTheme {
        AnalyzeScreen(state = AnalyzeUiState(), onUrlChange = {}, onAnalyze = {}, onExample = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyzeScreenResultPreview() {
    val result = AnalysisResult(
        url = "https://bancolombia-seguro.example/login",
        verdict = Verdict.DANGEROUS,
        score = 70,
        reasons = listOf("Imita a la marca Bancolombia.", "Usa un dominio que no es el oficial."),
    )
    OjoAlLinkTheme {
        AnalyzeScreen(
            state = AnalyzeUiState(url = result.url, result = result),
            onUrlChange = {},
            onAnalyze = {},
            onExample = {},
        )
    }
}
