package com.guruprasad.mngexpense.ui.screens.account

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.guruprasad.mngexpense.ui.screens.onboarding.Brand
import kotlinx.coroutines.delay

/** What the character reacts to. */
internal data class BuddyMood(
    /** -1 (left) to 1 (right): follows the text being typed. Null looks straight ahead. */
    val lookAt: Float? = null,
    /** A password is being typed: hands over the eyes. */
    val hidesEyes: Boolean = false,
    /** ...but it is shown on screen: peeks with one eye. */
    val peeks: Boolean = false,
    val sad: Boolean = false
)

private val Slices = listOf(Brand.Green to 100f, Brand.Amber to 70f, Brand.Orange to 65f, Brand.Pink to 75f, Brand.Blue to 50f)
private val Face = Color(0xFFF7F8FF)
private val HandColor = Color(0xFFFFCB4C)

/** The app's donut chart with a face. Decoration only: a screen reader skips it. */
@Composable
internal fun ChartBuddy(mood: BuddyMood, modifier: Modifier = Modifier) {
    val soft = spring<Float>(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
    val lookX by animateFloatAsState(mood.lookAt ?: 0f, soft, label = "lookX")
    val lookY by animateFloatAsState(if (mood.lookAt != null) 1f else 0f, soft, label = "lookY")
    val leftHand by animateFloatAsState(if (mood.hidesEyes) 1f else 0f, soft, label = "leftHand")
    val rightHand by animateFloatAsState(if (mood.hidesEyes && !mood.peeks) 1f else 0f, soft, label = "rightHand")
    val smile by animateFloatAsState(if (mood.sad) -1f else 1f, soft, label = "smile")
    val eyesOpen = remember { Animatable(1f) }
    val drawn = remember { Animatable(0f) }
    LaunchedEffect(Unit) { drawn.animateTo(1f, tween(900)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200)
            eyesOpen.animateTo(0.1f, tween(80))
            eyesOpen.animateTo(1f, tween(120))
        }
    }
    Canvas(modifier) {
        val r = size.minDimension / 2
        ring(r, drawn.value)
        drawCircle(Face, r * 0.70f)
        // Cheeks
        listOf(-1f, 1f).forEach { drawCircle(Brand.Pink.copy(alpha = 0.45f), r * 0.10f, center + Offset(it * r * 0.44f, r * 0.14f)) }
        // Eyes
        listOf(-1f, 1f).forEach { side ->
            val eye = center + Offset(side * r * 0.24f + lookX * r * 0.09f, -r * 0.10f + lookY * r * 0.08f)
            val w = r * 0.17f
            val h = r * 0.24f * eyesOpen.value
            drawOval(Brand.Ink, eye - Offset(w / 2, h / 2), Size(w, h))
            if (eyesOpen.value > 0.6f) drawCircle(Color.White, r * 0.035f, eye + Offset(r * 0.03f, -r * 0.05f))
        }
        // Mouth
        val mouth = center + Offset(lookX * r * 0.05f, r * 0.27f)
        drawPath(
            Path().apply {
                moveTo(mouth.x - r * 0.15f, mouth.y - smile * r * 0.03f)
                quadraticTo(mouth.x, mouth.y + smile * r * 0.17f, mouth.x + r * 0.15f, mouth.y - smile * r * 0.03f)
            },
            Brand.Ink, style = Stroke(r * 0.055f, cap = StrokeCap.Round)
        )
        hand(-1f, leftHand, r)
        hand(1f, rightHand, r)
    }
}

/** The chart itself, growing in when the screen opens. */
private fun DrawScope.ring(r: Float, drawn: Float) {
    val stroke = r * 0.24f
    val radius = r - stroke / 2
    var start = -90f
    Slices.forEach { (color, sweep) ->
        drawArc(
            color, start, ((sweep - 4f) * drawn).coerceAtLeast(0f), useCenter = false,
            topLeft = center - Offset(radius, radius), size = Size(radius * 2, radius * 2), style = Stroke(stroke)
        )
        start += sweep * drawn
    }
}

/** A small mitten with four fingers. [up] 0: out of sight below, 1: over the eye. */
private fun DrawScope.hand(side: Float, up: Float, r: Float) {
    if (up < 0.02f) return
    val palm = center + Offset(side * r * (0.60f - 0.33f * up), r * (0.85f - 0.80f * up))
    val alpha = (up * 3).coerceIn(0f, 1f)
    // The outline first, slightly bigger, then the hand
    listOf(Brand.Ink to r * 0.03f, HandColor to 0f).forEach { (color, extra) ->
        val paint = color.copy(alpha = alpha)
        repeat(4) { i ->
            val x = (i - 1.5f) * r * 0.115f
            val length = r * if (i == 0 || i == 3) 0.24f else 0.30f
            drawLine(
                paint, palm + Offset(x, 0f), palm + Offset(x * 1.12f, -length),
                strokeWidth = r * 0.10f + extra * 2, cap = StrokeCap.Round
            )
        }
        drawOval(paint, palm - Offset(r * 0.22f + extra, r * 0.13f + extra), Size(r * 0.44f + extra * 2, r * 0.32f + extra * 2))
    }
}
