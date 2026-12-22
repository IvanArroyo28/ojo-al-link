package io.github.ivanarroyo28.ojoallink.presentation.analyze

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import io.github.ivanarroyo28.ojoallink.ui.theme.InkDeep
import kotlin.math.min

// Hasta dónde se mueve la pupila sin salirse del ojo. El dibujo mide 60 x 60.
private const val MAX_X = 7f
private const val MAX_Y = 3f

/** Hacia dónde mira la pupila según qué tan lejos está el toque del centro del ojo. */
fun gaze(delta: Offset, reach: Float): Offset {
    val distance = delta.getDistance()
    if (distance == 0f) return Offset.Zero
    val strength = min(1f, distance / reach)
    return Offset(delta.x / distance * strength * MAX_X, delta.y / distance * strength * MAX_Y)
}

/**
 * La "O" de Ojo al Link. Mira hacia donde tocaste y, mientras se analiza,
 * va de lado a lado como si leyera el enlace.
 */
@Composable
fun Eye(touch: Offset?, isReading: Boolean, modifier: Modifier = Modifier) {
    var center by remember { mutableStateOf(Offset.Zero) }
    var reach by remember { mutableStateOf(1f) }

    val target = touch?.let { gaze(it - center, reach) } ?: Offset.Zero
    val look by animateOffsetAsState(target, tween(durationMillis = 180), label = "mirada")

    Canvas(
        modifier.onGloballyPositioned { coordinates ->
            val bounds = coordinates.boundsInRoot()
            center = bounds.center
            reach = (bounds.width * 3f).coerceAtLeast(1f)
        },
    ) {
        val unit = size.minDimension / 60f
        drawCircle(Color.White, radius = 26f * unit, style = Stroke(width = 8f * unit))
        val eye = Path().apply {
            moveTo(12f * unit, 30f * unit)
            quadraticTo(30f * unit, 11f * unit, 48f * unit, 30f * unit)
            quadraticTo(30f * unit, 49f * unit, 12f * unit, 30f * unit)
            close()
        }
        drawPath(eye, Color.White)
    }
    if (isReading) {
        ReadingPupil(modifier)
    } else {
        Pupil(look, modifier)
    }
}

@Composable
private fun ReadingPupil(modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "leyendo")
    val x by transition.animateFloat(
        initialValue = -MAX_X,
        targetValue = MAX_X,
        animationSpec = infiniteRepeatable(tween(durationMillis = 700), RepeatMode.Reverse),
        label = "x",
    )
    Pupil(Offset(x, 1f), modifier)
}

@Composable
private fun Pupil(look: Offset, modifier: Modifier) {
    Canvas(modifier) {
        val unit = size.minDimension / 60f
        drawCircle(InkDeep, radius = 5.5f * unit, center = this.center + look * unit)
    }
}
