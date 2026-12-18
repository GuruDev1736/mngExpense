package com.guruprasad.mngexpense.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 0 → 1 once, when the page is first shown; then [onPlayed], and with [played] it stays at 1. The
 * caller keeps [played], above the pager, so going back to a page or rotating doesn't replay it. With animations turned off in the phone's settings it jumps to 1.
 */
@Composable
internal fun rememberIntro(active: Boolean, played: Boolean, millis: Int, onPlayed: () -> Unit): () -> Float {
    val progress = remember { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(active) {
        if (active && !played) {
            progress.animateTo(1f, tween(millis, easing = LinearEasing))
            onPlayed()
        }
    }
    return { progress.value }
}

private val Overshoot = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

/** The part of this progress between [from] and [to], as its own 0 → 1. */
private fun Float.part(from: Float, to: Float) = ((this - from) / (to - from)).coerceIn(0f, 1f)

private fun Float.smooth(from: Float, to: Float) = FastOutSlowInEasing.transform(part(from, to))
private fun Float.pop(from: Float, to: Float) = Overshoot.transform(part(from, to))

private fun DrawScope.ringArc(color: Color, startFromTop: Float, sweep: Float, stroke: Float) {
    if (sweep <= 0f) return
    val inset = stroke / 2
    drawArc(
        color, startAngle = startFromTop - 90f, sweepAngle = sweep, useCenter = false,
        topLeft = Offset(inset, inset), size = Size(size.width - stroke, size.height - stroke),
        style = Stroke(stroke)
    )
}

// ---- 1. Welcome: the app icon draws itself ----

private class IconArc(val color: Color, val start: Float, val end: Float, val icon: ImageVector)

/** The segments of the app icon's ring, in degrees clockwise from the top. */
private val IconArcs = listOf(
    IconArc(Brand.Green, 2.5f, 115.5f, Icons.Filled.Restaurant),
    IconArc(Brand.Amber, 120.5f, 197.5f, Icons.Filled.Receipt),
    IconArc(Brand.Orange, 202.5f, 262.5f, Icons.Filled.DirectionsCar),
    IconArc(Brand.Pink, 267.5f, 315.5f, Icons.Filled.Movie),
    IconArc(Brand.Blue, 320.5f, 357.5f, Icons.Filled.ShoppingBag)
)

/** The ₹ coin pops in, the ring draws itself around it, and each segment's category appears. */
@Composable
internal fun WelcomeArt(intro: () -> Float, palette: PagePalette, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        val side = maxWidth
        val ring = side * 0.64f
        Canvas(Modifier.size(ring)) {
            val p = intro()
            val stroke = size.width * 0.143f
            val turn = 360f * p.smooth(0.15f, 0.8f)
            ringArc(palette.text.copy(alpha = 0.10f), 0f, 360f, stroke)
            IconArcs.forEach { ringArc(it.color, it.start, (turn - it.start).coerceIn(0f, it.end - it.start), stroke) }
            rupeeCoin(p.pop(0f, 0.2f))
        }
        val chip = side * 0.145f
        IconArcs.forEach { arc ->
            val angle = ((arc.start + arc.end) / 2 - 90f) * PI.toFloat() / 180f
            // Each chip pops in as the ring reaches the end of its segment
            val at = 0.15f + 0.6f * arc.end / 360f
            Box(
                Modifier
                    .offset(x = side * 0.425f * cos(angle), y = side * 0.425f * sin(angle))
                    .size(chip)
                    .graphicsLayer {
                        val s = intro().pop(at, at + 0.22f)
                        scaleX = s; scaleY = s; alpha = s.coerceIn(0f, 1f)
                    }
                    .background(arc.color, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(arc.icon, contentDescription = null, tint = Brand.Ink, modifier = Modifier.size(chip * 0.52f)) }
        }
    }
}

/** The coin in the middle of the app icon, [scale]d around its centre. */
private fun DrawScope.rupeeCoin(scale: Float) {
    if (scale <= 0f) return
    // The launcher icon's own coordinates: the ring is 56 wide around (54, 54)
    val unit = size.width / 56f * scale
    fun at(x: Float, y: Float) = Offset(center.x + (x - 54f) * unit, center.y + (y - 54f) * unit)
    drawCircle(Color.White, radius = 17f * unit)
    val ink = Color(0xFF1B1F3B)
    val stroke = 3.4f * unit
    drawLine(ink, at(46f, 43f), at(62f, 43f), stroke, StrokeCap.Round)
    drawLine(ink, at(46f, 49f), at(62f, 49f), stroke, StrokeCap.Round)
    val path = Path().apply {
        at(50f, 43f).let { moveTo(it.x, it.y) }
        val a = at(58.5f, 43f); val b = at(58.5f, 55f); val c = at(50f, 55f)
        cubicTo(a.x, a.y, b.x, b.y, c.x, c.y)
        at(47f, 55f).let { lineTo(it.x, it.y) }
        at(59.5f, 65f).let { lineTo(it.x, it.y) }
    }
    drawPath(path, ink, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

// ---- 2. Privacy: expenses slide into the phone, and it locks ----

@Composable
internal fun PrivacyArt(intro: () -> Float, palette: PagePalette, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        val side = maxWidth
        val phone = side * 0.5f
        val shape = RoundedCornerShape(phone * 0.15f)
        Column(
            Modifier
                .size(phone, side * 0.94f)
                .clip(shape)
                .background(palette.card)
                .border(phone * 0.035f, if (palette.lightBackground) Brand.Ink else Brand.Sky, shape)
                .padding(horizontal = phone * 0.1f, vertical = phone * 0.14f)
        ) {
            Box(
                Modifier.align(Alignment.CenterHorizontally).size(phone * 0.26f, phone * 0.045f)
                    .background(palette.onCard.copy(alpha = 0.25f), CircleShape)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(side * 0.035f), modifier = Modifier.offset(y = -side * 0.1f)) {
            listOf(IconArcs[0] to -1, IconArcs[2] to 1, IconArcs[4] to -1).forEachIndexed { i, (arc, from) ->
                val start = i * 0.16f
                Row(
                    Modifier
                        .width(side * 0.6f)
                        .graphicsLayer {
                            val s = intro().smooth(start, start + 0.35f)
                            translationX = from * (1 - s) * side.toPx() * 0.6f
                            alpha = s
                            // Narrower once inside: the card settles into the screen
                            val fit = 1f - 0.31f * intro().smooth(start + 0.25f, start + 0.45f)
                            scaleX = fit; scaleY = fit
                        }
                        .background(if (palette.lightBackground) Color(0xFFEFF2FF) else Color(0xFF33457A), RoundedCornerShape(side * 0.045f))
                        .padding(side * 0.032f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(side * 0.1f).background(arc.color, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(arc.icon, contentDescription = null, tint = Brand.Ink, modifier = Modifier.size(side * 0.055f))
                    }
                    Spacer(Modifier.width(side * 0.03f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(side * 0.018f)) {
                        Box(Modifier.fillMaxWidth(0.85f).size(side * 0.022f).background(palette.onCard.copy(alpha = 0.55f), CircleShape))
                        Box(Modifier.fillMaxWidth(0.5f).size(side * 0.022f).background(palette.onCard.copy(alpha = 0.25f), CircleShape))
                    }
                    Spacer(Modifier.width(side * 0.04f))
                    Box(Modifier.size(side * 0.085f, side * 0.03f).background(palette.onCard.copy(alpha = 0.7f), CircleShape))
                }
            }
        }
        Canvas(
            Modifier.offset(y = side * 0.29f).size(side * 0.25f).graphicsLayer {
                val s = intro().pop(0.6f, 0.78f)
                scaleX = s; scaleY = s
            }
        ) { lock(closed = intro().smooth(0.82f, 1f)) }
    }
}

/** A padlock on a green disc; its shackle drops as [closed] goes 0 → 1. */
private fun DrawScope.lock(closed: Float) {
    val w = size.width
    drawCircle(Brand.Green)
    val bodyTop = w * 0.48f
    val lift = w * 0.1f * (1 - closed)
    val shackle = Path().apply {
        val left = w * 0.37f; val right = w * 0.63f; val top = w * 0.23f - lift
        moveTo(left, bodyTop + w * 0.02f)
        lineTo(left, top + (right - left) / 2)
        arcTo(androidx.compose.ui.geometry.Rect(left, top, right, top + (right - left)), 180f, 180f, false)
        // Open: the right leg hangs in the air
        lineTo(right, bodyTop + w * 0.02f - lift * 1.2f)
    }
    drawPath(shackle, Color.White, style = Stroke(w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawRoundRect(
        Color.White, topLeft = Offset(w * 0.28f, bodyTop), size = Size(w * 0.44f, w * 0.31f),
        cornerRadius = CornerRadius(w * 0.06f)
    )
    drawCircle(Brand.Green, radius = w * 0.045f, center = Offset(w / 2, bodyTop + w * 0.155f))
}

// ---- 3. Try it: a ring that grows with every tap ----

/** A ring of [amounts] (colour → amount), each segment moving smoothly to its new share. */
@Composable
internal fun DemoRing(amounts: List<Pair<Color, Float>>, track: Color, modifier: Modifier = Modifier) {
    val total = amounts.sumOf { it.second.toDouble() }.toFloat()
    val shares = amounts.map { (color, amount) ->
        val share by animateFloatAsState(if (total > 0) amount / total else 0f, tween(500), label = "share")
        color to share
    }
    Canvas(modifier.aspectRatio(1f).fillMaxSize()) {
        val stroke = size.width * 0.14f
        ringArc(track, 0f, 360f, stroke)
        val several = shares.count { it.second > 0.001f } > 1
        var start = 0f
        shares.forEach { (color, share) ->
            val sweep = share * 360f
            val gap = if (several) 3f.coerceAtMost(sweep / 2) else 0f
            ringArc(color, start + gap / 2, sweep - gap, stroke)
            start += sweep
        }
    }
}
