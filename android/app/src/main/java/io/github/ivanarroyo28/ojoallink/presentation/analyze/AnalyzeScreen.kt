package io.github.ivanarroyo28.ojoallink.presentation.analyze

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ivanarroyo28.ojoallink.R
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisError
import io.github.ivanarroyo28.ojoallink.domain.model.AnalysisResult
import io.github.ivanarroyo28.ojoallink.domain.model.Verdict
import io.github.ivanarroyo28.ojoallink.ui.theme.AtkinsonMono
import io.github.ivanarroyo28.ojoallink.ui.theme.Blue
import io.github.ivanarroyo28.ojoallink.ui.theme.BlueNight
import io.github.ivanarroyo28.ojoallink.ui.theme.Danger
import io.github.ivanarroyo28.ojoallink.ui.theme.Ink
import io.github.ivanarroyo28.ojoallink.ui.theme.InkDeep
import io.github.ivanarroyo28.ojoallink.ui.theme.InkSoft
import io.github.ivanarroyo28.ojoallink.ui.theme.OjoAlLinkTheme
import io.github.ivanarroyo28.ojoallink.ui.theme.Safe
import io.github.ivanarroyo28.ojoallink.ui.theme.Warning
import kotlinx.coroutines.delay

// Después de este tiempo avisamos que el hosting gratis está despertando.
private const val SLOW_AFTER_MS = 4_000L

private val CornerShape = RoundedCornerShape(6.dp)

/**
 * La pantalla principal. Recibe el estado y avisa los eventos hacia arriba.
 * Lo único que recuerda es dónde tocaste, para que el ojo mire hacia allá.
 */
@Composable
fun AnalyzeScreen(
    state: AnalyzeUiState,
    onUrlChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onExample: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var touch by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Initial: miramos el toque antes que los botones, sin quitárselo a nadie.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        touch = awaitPointerEvent(PointerEventPass.Initial).changes.first().position
                    }
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Header(state, touch, onUrlChange, onAnalyze, onExample)
            state.result?.let { result ->
                ResultSection(result, Modifier.padding(20.dp))
            }
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(
    state: AnalyzeUiState,
    touch: Offset?,
    onUrlChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onExample: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    // Guarda el teclado para que se vea el resultado.
    val submit = {
        focusManager.clearFocus()
        onAnalyze()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(BlueNight, Blue, BlueNight)))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Wordmark(touch, isReading = state.isLoading)
        Text(
            stringResource(R.string.analyze_intro),
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.analyze_url_label),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                // El campo ya dice su nombre al lector de pantalla.
                modifier = Modifier.clearAndSetSemantics {},
            )
            UrlField(state, onUrlChange, submit)
            Button(
                onClick = submit,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CornerShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = InkDeep,
                    contentColor = Color.White,
                    disabledContainerColor = InkDeep.copy(alpha = 0.7f),
                    disabledContentColor = Color.White,
                ),
            ) {
                Text(stringResource(if (state.isLoading) R.string.analyze_loading else R.string.analyze_button))
            }
        }

        state.error?.let { error ->
            Text(errorMessage(error), color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
        if (state.isLoading) SlowNotice()

        Column {
            Text(
                stringResource(R.string.examples_title),
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                EXAMPLE_LINKS.forEach { example ->
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            onExample(example.url)
                        },
                        enabled = !state.isLoading,
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color.White,
                            disabledContentColor = Color.White.copy(alpha = 0.7f),
                        ),
                    ) {
                        Text(example.label, textDecoration = TextDecoration.Underline)
                    }
                }
            }
        }
    }
}

// El nombre de la app con el ojo en la "O". El lector de pantalla lo lee completo.
@Composable
private fun Wordmark(touch: Offset?, isReading: Boolean) {
    val name = stringResource(R.string.analyze_title)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = name
            heading()
        },
    ) {
        Box(Modifier.size(44.dp)) {
            Eye(touch, isReading, Modifier.size(44.dp))
        }
        Text(
            // La primera letra es el ojo.
            text = name.drop(1),
            color = Color.White,
            modifier = Modifier.padding(start = 2.dp),
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 48.sp, letterSpacing = (-1.5).sp),
        )
    }
}

@Composable
private fun UrlField(state: AnalyzeUiState, onUrlChange: (String) -> Unit, onGo: () -> Unit) {
    val label = stringResource(R.string.analyze_url_label)
    OutlinedTextField(
        value = state.url,
        onValueChange = onUrlChange,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        placeholder = { Text("https://...", fontFamily = AtkinsonMono) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = AtkinsonMono),
        singleLine = true,
        isError = state.error != null,
        shape = CornerShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            errorTextColor = Ink,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = Warning,
            unfocusedBorderColor = Color.White,
            errorBorderColor = Warning,
            cursorColor = Blue,
            errorCursorColor = Blue,
            focusedPlaceholderColor = InkSoft,
            unfocusedPlaceholderColor = InkSoft,
            errorPlaceholderColor = InkSoft,
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Go,
            autoCorrectEnabled = false,
        ),
        keyboardActions = KeyboardActions(onGo = { onGo() }),
    )
}

@Composable
private fun SlowNotice() {
    var isSlow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SLOW_AFTER_MS)
        isSlow = true
    }
    if (isSlow) {
        Text(
            stringResource(R.string.analyze_slow),
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun ResultSection(result: AnalysisResult, modifier: Modifier = Modifier) {
    val look = verdictLook(result.verdict)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        VerdictBanner(look)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionTitle(R.string.result_link)
            HighlightedLink(result.url, look)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SectionTitle(R.string.result_score)
                Text(
                    stringResource(R.string.result_score_value, result.score),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            ScoreMeter(result.score, look.tone)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(R.string.result_reasons)
            result.reasons.forEach { reason ->
                Text(
                    "• $reason",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        Text(
            stringResource(R.string.result_note),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun SectionTitle(@StringRes text: Int) {
    Text(
        stringResource(text),
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun VerdictBanner(look: VerdictLook) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(look.tone, CornerShape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "${look.icon} ${stringResource(look.label)}",
            color = look.onTone,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(stringResource(look.advice), color = look.onTone, style = MaterialTheme.typography.bodyLarge)
    }
}

// El enlace va como texto, nunca como link: no queremos que alguien lo abra por error.
@Composable
private fun HighlightedLink(url: String, look: VerdictLook) {
    val parts = linkParts(url)
    Text(
        text = buildAnnotatedString {
            append(parts.before)
            withStyle(SpanStyle(color = look.onTone, background = look.tone, fontWeight = FontWeight.Bold)) {
                append(parts.host)
            }
            append(parts.after)
        },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFamily = AtkinsonMono,
        fontSize = 20.sp,
        lineHeight = 30.sp,
    )
}

// Las dos rayas marcan dónde cambia el veredicto: 30 y 60. El número ya va escrito encima.
@Composable
private fun ScoreMeter(score: Int, tone: Color) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val gap = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(3.dp))
            .drawBehind {
                drawRect(track)
                drawRect(tone, size = Size(size.width * score.coerceIn(0, 100) / 100f, size.height))
                val line = Size(3.dp.toPx(), size.height)
                drawRect(gap, topLeft = Offset(size.width * 0.3f, 0f), size = line)
                drawRect(gap, topLeft = Offset(size.width * 0.6f, 0f), size = line)
            },
    )
}

// El color ayuda, pero el texto y el ícono también dicen el veredicto, para quien no distingue colores.
private data class VerdictLook(
    val tone: Color,
    val onTone: Color,
    val icon: String,
    @StringRes val label: Int,
    @StringRes val advice: Int,
)

private fun verdictLook(verdict: Verdict): VerdictLook = when (verdict) {
    Verdict.SAFE -> VerdictLook(Safe, Color.White, "✓", R.string.verdict_safe, R.string.advice_safe)
    Verdict.SUSPICIOUS ->
        VerdictLook(Warning, Ink, "!", R.string.verdict_suspicious, R.string.advice_suspicious)
    Verdict.DANGEROUS ->
        VerdictLook(Danger, Color.White, "✕", R.string.verdict_dangerous, R.string.advice_dangerous)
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

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun AnalyzeScreenResultPreview() {
    val result = AnalysisResult(
        url = "http://bancolombia.com@pagina-falsa.example",
        verdict = Verdict.DANGEROUS,
        score = 85,
        reasons = listOf("Usa el truco de la @.", "No usa HTTPS."),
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
