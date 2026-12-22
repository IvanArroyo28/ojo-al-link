package io.github.ivanarroyo28.ojoallink.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.github.ivanarroyo28.ojoallink.R

// Atkinson Hyperlegible se diseñó para no confundir letras parecidas (I, l y 1; O y 0).
// Es justo el truco que usan los enlaces falsos. Licencia en android/licenses.
val AtkinsonNext = FontFamily(
    Font(R.font.atkinson_next_regular, FontWeight.Normal),
    Font(R.font.atkinson_next_bold, FontWeight.Bold),
    Font(R.font.atkinson_next_extrabold, FontWeight.ExtraBold),
)

val AtkinsonMono = FontFamily(
    Font(R.font.atkinson_mono_regular, FontWeight.Normal),
    Font(R.font.atkinson_mono_bold, FontWeight.Bold),
)

private val Default = Typography()

val Typography = Typography(
    displaySmall = Default.displaySmall.copy(fontFamily = AtkinsonNext, fontWeight = FontWeight.ExtraBold),
    headlineMedium = Default.headlineMedium.copy(fontFamily = AtkinsonNext, fontWeight = FontWeight.ExtraBold),
    titleMedium = Default.titleMedium.copy(fontFamily = AtkinsonNext, fontWeight = FontWeight.Bold),
    bodyLarge = Default.bodyLarge.copy(fontFamily = AtkinsonNext),
    bodyMedium = Default.bodyMedium.copy(fontFamily = AtkinsonNext),
    labelLarge = Default.labelLarge.copy(fontFamily = AtkinsonNext, fontWeight = FontWeight.Bold),
)
