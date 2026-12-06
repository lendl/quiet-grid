package com.quietgrid.app.games.hashi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.quietgrid.engine.hashi.HASHI_MAX_BRIDGES_PER_EDGE
import com.quietgrid.engine.hashi.HashiBoard
import com.quietgrid.engine.hashi.hashiBridgesCross

private val ISLAND_TARGET_RADIUS = 24.dp
private const val GAP_TOLERANCE_CELLS = 0.5f
private val MIN_BRIDGE_STROKE = 1.5.dp
private val MIN_GUIDE_STROKE = 1.dp
private val GRID_STROKE = 1.dp
private const val GUIDE_ALPHA = 0.6f
private const val REMOVED_BRIDGE_ALPHA = 0.3f

@Composable
fun HashiGrid(
    board: HashiBoard,
    bridges: List<Int>,
    islandStates: List<HashiIslandState>,
    highlight: HashiHighlight?,
    lastTap: HashiTapEvent?,
    selectedIsland: Int?,
    onIslandTap: (Int) -> Unit,
    onGapTap: (Int) -> Unit,
    onSwipe: (Int) -> Unit,
    onEmptyTap: () -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val currentBridges by rememberUpdatedState(bridges)
    val currentOnIslandTap by rememberUpdatedState(onIslandTap)
    val currentOnGapTap by rememberUpdatedState(onGapTap)
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    val currentOnEmptyTap by rememberUpdatedState(onEmptyTap)
    var press by remember(board) { mutableStateOf<HashiPress?>(null) }
    val blockedShake = remember(board) { Animatable(0f) }
    LaunchedEffect(lastTap) {
        val tap = lastTap ?: return@LaunchedEffect
        if (!tap.blocked) return@LaunchedEffect
        blockedShake.snapTo(0f)
        blockedShake.animateTo(
            0f,
            animationSpec = keyframes {
                durationMillis = 300
                1f at 60
                -1f at 140
                0.6f at 210
                0f at 300
            },
        )
    }
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bridgeColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.tertiary
    val blockedColor = MaterialTheme.colorScheme.outline
    val guideColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = GUIDE_ALPHA)
    val previewColor = MaterialTheme.colorScheme.primary
    val openFill = MaterialTheme.colorScheme.surface
    val openRing = MaterialTheme.colorScheme.primary
    val openText = MaterialTheme.colorScheme.onSurface
    val completeFill = MaterialTheme.colorScheme.primary
    val completeText = MaterialTheme.colorScheme.onPrimary
    val overFill = MaterialTheme.colorScheme.surfaceVariant
    val overRing = MaterialTheme.colorScheme.outline
    val overText = MaterialTheme.colorScheme.onSurfaceVariant
    val selectedFill = MaterialTheme.colorScheme.primaryContainer
    val selectedText = MaterialTheme.colorScheme.onPrimaryContainer
    val numberStyle = MaterialTheme.typography.titleMedium

    BoxWithConstraints(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
        val cellSize = min(maxWidth / board.cols, maxHeight / board.rows)
        val density = LocalDensity.current
        val cellSizePx = with(density) { cellSize.toPx() }
        val fontSize = with(density) { (cellSizePx * 0.46f).toSp() }
        val textStyle = TextStyle(fontSize = fontSize, fontWeight = FontWeight.SemiBold, fontFamily = numberStyle.fontFamily)
        val blockedEdge = lastTap?.takeIf { it.blocked }?.edge

        Box(
            Modifier
                .size(cellSize * board.cols, cellSize * board.rows)
                .pointerInput(board, cellSizePx) {
                    val islandRadiusCells = maxOf(0.5f, ISLAND_TARGET_RADIUS.toPx() / cellSizePx)
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val downRow = down.position.y / cellSizePx
                        val downCol = down.position.x / cellSizePx
                        val island = resolveHashiIsland(board, downRow, downCol, islandRadiusCells)
                        var current = island?.let { HashiPress(it, moved = false, edge = null) }
                        press = current
                        var moved = false
                        var released = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || change.isConsumed || event.changes.count { it.pressed } > 1) break
                            if (!change.pressed) {
                                released = true
                                break
                            }
                            val delta = change.position - down.position
                            if (!moved && delta.getDistance() > touchSlop) moved = true
                            if (moved && island != null) {
                                val over = resolveHashiIsland(
                                    board,
                                    change.position.y / cellSizePx,
                                    change.position.x / cellSizePx,
                                    islandRadiusCells,
                                )
                                current = HashiPress(island, moved = true, edge = hashiSwipeEdge(board, island, over, delta.x, delta.y))
                                press = current
                                change.consume()
                            }
                        }
                        press = null
                        if (!released) return@awaitEachGesture
                        when {
                            island != null && moved -> current?.edge?.let { currentOnSwipe(it) }
                            island != null -> currentOnIslandTap(island)
                            !moved -> {
                                val edge = resolveHashiTap(board, downRow, downCol, GAP_TOLERANCE_CELLS)
                                if (edge != null) currentOnGapTap(edge) else currentOnEmptyTap()
                            }
                        }
                    }
                }
                .drawWithContent {
                    drawContent()
                    fun center(island: Int): Offset {
                        val spot = board.islands[island]
                        return Offset(cellSizePx * (spot.col + 0.5f), cellSizePx * (spot.row + 0.5f))
                    }

                    val radius = cellSizePx * 0.42f
                    val ring = maxOf(cellSizePx * 0.06f, MIN_BRIDGE_STROKE.toPx())
                    fun inset(start: Offset, end: Offset): Pair<Offset, Offset> {
                        val length = (end - start).getDistance()
                        if (length == 0f) return start to end
                        val step = (end - start) * ((radius + ring) / length)
                        return (start + step) to (end - step)
                    }

                    val counts = currentBridges.toIntArray()
                    val focus = hashiFocus(board, selectedIsland, press)
                    val active = focus.active
                    val target = focus.target
                    val previewEdge = if (active != null && target != null) board.edgeIndex(active, target).takeIf { it >= 0 } else null
                    val previewBlocked = previewEdge != null && counts[previewEdge] == 0 && hashiBridgesCross(board, counts, previewEdge)
                    val previewCount = previewEdge?.let { (counts[it] + 1) % (HASHI_MAX_BRIDGES_PER_EDGE + 1) } ?: 0

                    val gridStroke = GRID_STROKE.toPx()
                    val first = cellSizePx * 0.5f
                    val lastX = cellSizePx * (board.cols - 0.5f)
                    val lastY = cellSizePx * (board.rows - 0.5f)
                    for (row in 0 until board.rows) {
                        val y = cellSizePx * (row + 0.5f)
                        drawLine(gridColor, Offset(first, y), Offset(lastX, y), strokeWidth = gridStroke)
                    }
                    for (col in 0 until board.cols) {
                        val x = cellSizePx * (col + 0.5f)
                        drawLine(gridColor, Offset(x, first), Offset(x, lastY), strokeWidth = gridStroke)
                    }

                    if (active != null) {
                        val guideStroke = maxOf(cellSizePx * 0.035f, MIN_GUIDE_STROKE.toPx())
                        val guideDash = PathEffect.dashPathEffect(floatArrayOf(cellSizePx * 0.1f, cellSizePx * 0.1f))
                        board.edgesOfIsland[active].forEach { edge ->
                            if (counts[edge] > 0 || edge == previewEdge || hashiBridgesCross(board, counts, edge)) return@forEach
                            val (start, end) = inset(center(board.edges[edge].a), center(board.edges[edge].b))
                            drawLine(guideColor, start, end, strokeWidth = guideStroke, pathEffect = guideDash)
                        }
                    }

                    val stroke = maxOf(cellSizePx * 0.07f, MIN_BRIDGE_STROKE.toPx())
                    val gap = cellSizePx * 0.13f
                    val mistakeDash = PathEffect.dashPathEffect(floatArrayOf(cellSizePx * 0.12f, cellSizePx * 0.2f))
                    val previewDash = PathEffect.dashPathEffect(floatArrayOf(cellSizePx * 0.12f, cellSizePx * 0.1f))
                    board.edges.forEachIndexed { index, edge ->
                        val count = currentBridges[index]
                        val hinted = highlight?.edge == index
                        val previewing = index == previewEdge && !previewBlocked
                        val shake = if (index == blockedEdge) blockedShake.value * cellSizePx * 0.08f else 0f
                        if (count == 0 && !hinted && !previewing && shake == 0f) return@forEachIndexed
                        val start = center(edge.a)
                        val end = center(edge.b)
                        val normal = if (edge.horizontal) Offset(0f, 1f) else Offset(1f, 0f)
                        when {
                            previewing && previewCount == 0 ->
                                drawBridge(start, end, normal, count, gap, stroke, bridgeColor.copy(alpha = REMOVED_BRIDGE_ALPHA))
                            previewing -> {
                                val (previewStart, previewEnd) = inset(start, end)
                                drawBridge(previewStart, previewEnd, normal, previewCount, gap, stroke, previewColor, previewDash)
                            }
                            hinted && highlight.isMistake -> drawBridge(start, end, normal, count, gap, stroke, hintColor, mistakeDash)
                            hinted -> drawBridge(start, end, normal, highlight.count, gap, stroke, hintColor)
                            else -> drawBridge(start, end, normal, count, gap, stroke, bridgeColor)
                        }
                        if (shake != 0f) drawBridge(start + normal * shake, end + normal * shake, normal, 1, gap, stroke, blockedColor)
                    }

                    val haloRadius = cellSizePx * 0.5f
                    val haloDash = PathEffect.dashPathEffect(floatArrayOf(cellSizePx * 0.16f, cellSizePx * 0.1f))
                    board.islands.forEachIndexed { index, island ->
                        val c = center(index)
                        val state = islandStates[index]
                        val isActive = index == active
                        val fill = when {
                            isActive -> selectedFill
                            state == HashiIslandState.OPEN -> openFill
                            state == HashiIslandState.COMPLETE -> completeFill
                            else -> overFill
                        }
                        val textColor = when {
                            isActive -> selectedText
                            state == HashiIslandState.OPEN -> openText
                            state == HashiIslandState.COMPLETE -> completeText
                            else -> overText
                        }
                        val ringColor = if (!isActive && state == HashiIslandState.OVERFULL) overRing else openRing
                        drawCircle(fill, radius = radius, center = c)
                        drawCircle(ringColor, radius = radius - ring / 2, center = c, style = Stroke(ring))
                        when {
                            isActive -> drawCircle(openRing, radius = haloRadius, center = c, style = Stroke(ring))
                            index == target -> drawCircle(openRing, radius = haloRadius, center = c, style = Stroke(ring, pathEffect = haloDash))
                        }
                        val layout = textMeasurer.measure(island.count.toString(), textStyle.copy(color = textColor))
                        drawText(layout, topLeft = Offset(c.x - layout.size.width / 2f, c.y - layout.size.height / 2f))
                    }
                },
        )
    }
}

private fun DrawScope.drawBridge(
    start: Offset,
    end: Offset,
    normal: Offset,
    count: Int,
    gap: Float,
    stroke: Float,
    color: Color,
    pathEffect: PathEffect? = null,
) {
    when (count) {
        1 -> drawLine(color, start, end, strokeWidth = stroke, cap = StrokeCap.Round, pathEffect = pathEffect)
        2 -> {
            drawLine(color, start + normal * gap, end + normal * gap, strokeWidth = stroke, cap = StrokeCap.Round, pathEffect = pathEffect)
            drawLine(color, start - normal * gap, end - normal * gap, strokeWidth = stroke, cap = StrokeCap.Round, pathEffect = pathEffect)
        }
    }
}
