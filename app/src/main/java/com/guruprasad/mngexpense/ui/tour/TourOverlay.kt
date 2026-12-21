package com.guruprasad.mngexpense.ui.tour

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.guruprasad.mngexpense.R
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Marks a control that a tip can point at. While its tip is shown, it's scrolled into view.
 * Does nothing outside the app (previews).
 */
fun Modifier.tourSpot(spot: Spot): Modifier = composed {
    val tour = LocalTour.current ?: return@composed this
    val owner = remember { Any() }
    val requester = remember { BringIntoViewRequester() }
    val active = tour.current?.spot == spot
    LaunchedEffect(active) { if (active) requester.bringIntoView() }
    DisposableEffect(spot) {
        onDispose { if (tour.targets[spot]?.owner === owner) tour.targets.remove(spot) }
    }
    this
        .bringIntoViewRequester(requester)
        .onGloballyPositioned { tour.targets[spot] = SpotTarget(owner, it.boundsInWindow()) }
}

/**
 * Dims the screen except the control of the current tip, with the tip beside it. Blocks every
 * other touch until Next, Skip or Back. A control that isn't on screen (e.g. the chart before
 * any expense) gets its tip in the middle of the screen instead.
 */
@Composable
fun TourOverlay(tour: TourController) {
    val guide = tour.guide ?: return
    val step = tour.current ?: return
    BackHandler { tour.stop() }

    val density = LocalDensity.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    // Let the screen open and settle first; then show the tip, with or without its control
    var settled by remember(guide, tour.step) { mutableStateOf(false) }
    var gaveUp by remember(guide, tour.step) { mutableStateOf(false) }
    LaunchedEffect(guide, tour.step) {
        delay(350)
        settled = true
        delay(1150)
        gaveUp = true
    }
    val padding = with(density) { 8.dp.toPx() }
    val target = tour.targets[step.spot]?.rect
        ?.takeIf { it.width > 1 && it.height > 1 }
        ?.translate(-origin)
        ?.inflate(padding)
    val ready = settled && (target != null || gaveUp)
    val shown by animateFloatAsState(if (ready) 1f else 0f, label = "tip")
    val hole by animateRectAsState(target ?: Rect.Zero, label = "hole")
    val radius = with(density) { 16.dp.toPx() }
    val ring = MaterialTheme.colorScheme.inversePrimary

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInWindow() }
            .pointerInput(Unit) { detectTapGestures { } } // the screen below waits
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val scrim = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                if (target != null && ready) addRoundRect(RoundRect(hole, CornerRadius(radius)))
            }
            drawPath(scrim, Color.Black.copy(alpha = 0.55f + 0.2f * shown))
            if (target != null && ready) {
                drawRoundRect(ring, hole.topLeft, hole.size, CornerRadius(radius), style = Stroke(2.dp.toPx()), alpha = shown)
            }
        }
        if (!ready) return@Box
        val insetTop = WindowInsets.safeDrawing.getTop(density)
        val insetBottom = WindowInsets.safeDrawing.getBottom(density)
        Layout(
            content = { TipCard(tour, step, guide.steps.size) },
            modifier = Modifier.fillMaxSize().alpha(shown)
        ) { measurables, constraints ->
            val margin = 16.dp.roundToPx()
            val gap = 12.dp.roundToPx()
            val width = min(constraints.maxWidth - 2 * margin, 420.dp.roundToPx())
            val card = measurables.first().measure(Constraints(minWidth = width, maxWidth = width))
            layout(constraints.maxWidth, constraints.maxHeight) {
                val w = constraints.maxWidth
                val h = constraints.maxHeight
                val top = insetTop + margin
                val bottom = h - insetBottom - margin
                val y = when {
                    target == null -> (h - card.height) / 2
                    target.bottom + gap + card.height <= bottom -> target.bottom.roundToInt() + gap
                    else -> max(top, target.top.roundToInt() - gap - card.height)
                }
                val x = if (target == null) (w - card.width) / 2
                else (target.center.x - card.width / 2f).roundToInt().coerceIn(margin, max(margin, w - margin - card.width))
                card.place(x, y)
            }
        }
    }
}

@Composable
private fun TipCard(tour: TourController, step: TourStep, count: Int) {
    val title = stringResource(step.title)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = Modifier.semantics {
            paneTitle = title
            liveRegion = LiveRegionMode.Polite
        }
    ) {
        Column(Modifier.padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (count > 1) {
                Text(
                    stringResource(R.string.tour_step, tour.step + 1, count),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 8.dp))
            Text(
                stringResource(step.text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp)
            )
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                if (!tour.isLast) TextButton(onClick = tour::stop) { Text(stringResource(R.string.tour_skip)) }
                Spacer(Modifier.weight(1f))
                Button(onClick = tour::next) {
                    Text(stringResource(if (tour.isLast) R.string.tour_done else R.string.tour_next))
                }
            }
        }
    }
}
