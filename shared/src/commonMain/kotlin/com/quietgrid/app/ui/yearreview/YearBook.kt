package com.quietgrid.app.ui.yearreview

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.rememberReduceMotion
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_next_page
import com.quietgrid.shared.resources.year_review_previous_page
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

private const val FOLD_MAX_DEGREES = 17f
private const val FOLD_ANGLE_EASE = 1.3f
private const val TURN_BASE_MS = 260
private const val TURN_RANGE_MS = 520
private const val TURN_COMMIT = 0.22f
private const val TURN_FLING_PX_PER_SECOND = 900f
private const val BACK_TAP_SHARE = 0.35f
private const val REVEAL_SECONDS = 4f
private val PAGE_CORNER = 14.dp
private val PAGE_STACK = 7.dp
private val SPINE_WIDTH = 44.dp
private val SHADE = Color(0xFF1B1533)

@Stable
class Reveal(private val seconds: () -> Float) {
    fun at(delay: Float, duration: Float): Float {
        val t = ((seconds() - delay) / duration).coerceIn(0f, 1f)
        return 1f - (1f - t) * (1f - t)
    }
}

@Stable
class YearBookState(val pageCount: Int, startPage: Int = 0) {
    var page by mutableIntStateOf(startPage.coerceIn(0, pageCount - 1))
        private set
    var turning by mutableStateOf<Int?>(null)
        private set
    val turn = Animatable(0f)
    private var settling = false

    val canGoBack: Boolean get() = page > 0
    val canGoForward: Boolean get() = page < pageCount - 1

    suspend fun turnBy(direction: Int) {
        if (!beginTurn(direction)) return
        settle(if (direction > 0) 1f else 0f)
    }

    suspend fun beginTurn(direction: Int): Boolean {
        if (settling || turning != null) return false
        val possible = if (direction > 0) canGoForward else canGoBack
        if (!possible) return false
        turn.snapTo(if (direction > 0) 0f else 1f)
        turning = if (direction > 0) page else page - 1
        return true
    }

    suspend fun dragTo(progress: Float) {
        if (turning != null && !settling) turn.snapTo(progress.coerceIn(0f, 1f))
    }

    suspend fun settle(target: Float) {
        val lifted = turning ?: return
        settling = true
        try {
            turn.animateTo(target, tween(TURN_BASE_MS + (TURN_RANGE_MS * abs(target - turn.value)).toInt(), easing = FastOutSlowInEasing))
        } finally {
            page = if (target == 1f) lifted + 1 else lifted
            turning = null
            settling = false
        }
    }
}

@Composable
fun rememberYearBookState(pageCount: Int): YearBookState = rememberSaveable(
    pageCount,
    saver = Saver(save = { it.page }, restore = { YearBookState(pageCount, it) }),
) { YearBookState(pageCount) }

@Composable
fun YearBook(
    state: YearBookState,
    paperOf: (Int) -> BookPaper,
    modifier: Modifier = Modifier,
    content: @Composable (page: Int, reveal: Reveal) -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    val clocks = remember(state) { List(state.pageCount) { Animatable(0f) } }
    val turning = state.turning

    LaunchedEffect(state.page, turning, reduceMotion) {
        val clock = clocks[state.page]
        if (reduceMotion) {
            clock.snapTo(REVEAL_SECONDS)
        } else if (turning == null) {
            clock.animateTo(REVEAL_SECONDS, tween(((REVEAL_SECONDS - clock.value) * 1000).toInt(), easing = LinearEasing))
        }
    }

    Box(modifier.pageStack(paperOf(state.page).back)) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(end = PAGE_STACK, bottom = PAGE_STACK / 2, top = PAGE_STACK / 2)
                .clip(RoundedCornerShape(topEnd = PAGE_CORNER, bottomEnd = PAGE_CORNER))
                .pageTurnGestures(state, scope)
                .pageTurnActions(state, scope)
                .spineShade(),
        ) {
            val top = turning ?: state.page
            listOfNotNull((top + 1).takeIf { turning != null }, top).forEach { index ->
                key(index) {
                    val paper = paperOf(index)
                    val reveal = remember(state) { Reveal { clocks[index].value } }
                    val lifted = index == turning
                    Box(
                        Modifier
                            .fillMaxSize()
                            .then(if (index != state.page) Modifier.clearAndSetSemantics { } else Modifier)
                            .then(if (lifted) Modifier.liftedPage(state, paper, reduceMotion) else Modifier)
                            .graphicsLayer()
                            .drawBehind { drawRect(paper.paper) },
                    ) { content(index, reveal) }
                }
            }
        }
    }
}

private fun Modifier.liftedPage(state: YearBookState, paper: BookPaper, reduceMotion: Boolean): Modifier =
    if (reduceMotion) graphicsLayer { alpha = 1f - state.turn.value } else drawWithContent { drawLiftedPage(state.turn.value, paper) }

@Composable
private fun Modifier.pageTurnActions(state: YearBookState, scope: CoroutineScope): Modifier {
    val next = stringResource(Res.string.year_review_next_page)
    val previous = stringResource(Res.string.year_review_previous_page)
    return semantics {
        customActions = listOfNotNull(
            CustomAccessibilityAction(next) { scope.launch { state.turnBy(1) }; true }.takeIf { state.canGoForward },
            CustomAccessibilityAction(previous) { scope.launch { state.turnBy(-1) }; true }.takeIf { state.canGoBack },
        )
    }
}

private fun Modifier.pageTurnGestures(state: YearBookState, scope: CoroutineScope): Modifier = this
    .pointerInput(state) {
        detectTapGestures { tap -> scope.launch { state.turnBy(if (tap.x < size.width * BACK_TAP_SHARE) -1 else 1) } }
    }
    .pointerInput(state) {
        var travelled = 0f
        var direction = 0
        val velocity = VelocityTracker()
        fun release(speed: Float) {
            val started = direction
            direction = 0
            if (started == 0) return
            scope.launch {
                val moved = if (started > 0) state.turn.value else 1f - state.turn.value
                val flung = speed * -started > TURN_FLING_PX_PER_SECOND
                val commit = moved > TURN_COMMIT || flung
                state.settle(if (commit == (started > 0)) 1f else 0f)
            }
        }
        detectHorizontalDragGestures(
            onDragStart = {
                travelled = 0f
                direction = 0
                velocity.resetTracking()
            },
            onDragEnd = { release(velocity.calculateVelocity().x) },
            onDragCancel = { release(0f) },
        ) { change, amount ->
            change.consume()
            velocity.addPosition(change.uptimeMillis, change.position)
            travelled += amount
            val wanted = if (travelled < 0) 1 else -1
            if (direction == 0 && state.turning == null && (if (wanted > 0) state.canGoForward else state.canGoBack)) {
                direction = wanted
                scope.launch { state.beginTurn(wanted) }
            }
            val share = travelled / size.width
            val started = direction
            if (started != 0) scope.launch { state.dragTo(if (started > 0) -share else 1f - share) }
        }
    }

private class Fold(val x: Float, val degrees: Float, val kept: Path, val flap: Path)

private fun foldAt(progress: Float, size: Size): Fold {
    val w = size.width
    val h = size.height
    val x = w * (1f - progress)
    val degrees = FOLD_MAX_DEGREES * (1f - progress).pow(FOLD_ANGLE_EASE)
    val angle = degrees * PI.toFloat() / 180f
    val topX = x + h * tan(angle)
    val cut: List<Offset>
    val kept: List<Offset>
    if (topX <= w) {
        cut = listOf(Offset(x, h), Offset(w, h), Offset(w, 0f), Offset(topX, 0f))
        kept = listOf(Offset.Zero, Offset(topX, 0f), Offset(x, h), Offset(0f, h))
    } else {
        val sideY = h - (w - x) / tan(angle)
        cut = listOf(Offset(x, h), Offset(w, h), Offset(w, sideY))
        kept = listOf(Offset.Zero, Offset(w, 0f), Offset(w, sideY), Offset(x, h), Offset(0f, h))
    }
    val folded = cut.map { point ->
        val dx = point.x - x
        val dy = point.y - h
        Offset(-(dx * cos(angle) + dy * sin(angle)), -dx * sin(angle) + dy * cos(angle))
    }
    return Fold(x, degrees, polygon(kept), polygon(folded))
}

private fun polygon(points: List<Offset>): Path = Path().apply {
    points.forEachIndexed { i, point -> if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y) }
    close()
}

private fun ContentDrawScope.drawLiftedPage(progress: Float, paper: BookPaper) {
    if (progress <= 0f) {
        drawContent()
        return
    }
    if (progress >= 1f) return
    val fold = foldAt(progress, size)
    clipPath(fold.kept) { this@drawLiftedPage.drawContent() }
    withTransform({
        translate(fold.x, size.height)
        rotate(fold.degrees, Offset.Zero)
    }) {
        drawFoldShadow()
        drawFlap(fold.flap, paper)
    }
}

private fun DrawScope.drawFoldShadow() {
    val reach = 90.dp.toPx()
    drawRect(
        Brush.horizontalGradient(0f to SHADE.copy(alpha = 0.42f), 0.4f to SHADE.copy(alpha = 0.12f), 1f to Color.Transparent, startX = 0f, endX = reach),
        topLeft = Offset(0f, -size.height * 2),
        size = Size(reach, size.height * 3),
    )
}

private fun DrawScope.drawFlap(flap: Path, paper: BookPaper) {
    listOf(14.dp, 8.dp, 4.dp).forEach { drawPath(flap, SHADE.copy(alpha = 0.07f), style = Stroke(it.toPx())) }
    drawPath(flap, paper.back)
    val reach = 400.dp.toPx()
    val shine = Color.White.copy(alpha = paper.shine)
    drawPath(
        flap,
        Brush.horizontalGradient(
            0f to SHADE.copy(alpha = 0.34f),
            0.04f to SHADE.copy(alpha = 0.10f),
            0.1f to shine,
            0.21f to shine.copy(alpha = 0f),
            0.48f to SHADE.copy(alpha = 0.07f),
            1f to SHADE.copy(alpha = 0.02f),
            startX = 0f,
            endX = -reach,
        ),
    )
}

private fun Modifier.spineShade(width: Dp = SPINE_WIDTH): Modifier = drawWithContent {
    drawContent()
    drawRect(
        Brush.horizontalGradient(0f to SHADE.copy(alpha = 0.34f), 0.32f to SHADE.copy(alpha = 0.10f), 1f to Color.Transparent, startX = 0f, endX = width.toPx()),
        size = Size(width.toPx(), size.height),
    )
}

private fun Modifier.pageStack(edge: Color): Modifier = clip(RoundedCornerShape(topEnd = PAGE_CORNER, bottomEnd = PAGE_CORNER)).drawBehind {
    drawRect(edge)
    val step = 2.dp.toPx()
    var x = size.width - PAGE_STACK.toPx() + step
    while (x < size.width) {
        drawLine(SHADE.copy(alpha = 0.28f), Offset(x, 0f), Offset(x, size.height), 1f)
        x += step
    }
}
