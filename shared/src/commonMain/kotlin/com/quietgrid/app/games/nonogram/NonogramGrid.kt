package com.quietgrid.app.games.nonogram

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.components.LocalPinchZoomEnabled
import com.quietgrid.engine.nonogram.NonogramGrid
import com.quietgrid.engine.nonogram.isNonogramLineComplete
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max

private val TILE_RADIUS = 6.dp
private val TILE_INSET = 2.dp
private val CLUE_GRID_GAP = 4.dp
private val ROW_TILE_PADDING = 6.dp
private val COL_TILE_PADDING = 4.dp
private val THIN_LINE = 1.dp
private val GUIDE_LINE = 2.dp
private val FILL_INSET = 1.dp
private val FILL_RADIUS = 2.dp
private val CROSS_MIN_STROKE = 1.5.dp
private val HINT_TARGET_BORDER = 2.dp
private val ERROR_BORDER = 1.5.dp
private val CHIP_LIFT = 44.dp
private val CHIP_PADDING_H = 10.dp
private val CHIP_PADDING_V = 4.dp
private val MINIMAP_SIZE = 45.dp
private val MINIMAP_MIN_SIZE = 24.dp
private val MINIMAP_MARGIN = 4.dp
private val MINIMAP_RADIUS = 4.dp
private val MINIMAP_VIEW_STROKE = 1.5.dp
private val ASPECT_REFERENCE_WIDTH = 360.dp
private val ASPECT_REFERENCE_HEIGHT = 100_000.dp
private val LARGE_CLUE_MIN_CELL = 28.dp
private val MEDIUM_CLUE_MIN_CELL = 22.dp
private const val LARGE_CLUE_SP = 14f
private const val MEDIUM_CLUE_SP = 13f
private const val SMALL_CLUE_SP = 11f
private const val CHIP_TEXT_SP = 15f
private const val NUMBER_GAP_PER_SP = 0.5f
private const val CLUE_AREA_MAX_FRACTION = 0.4f
private const val CROSS_FRACTION = 0.4f
private const val CROSS_STROKE_FRACTION = 0.08f
private const val ACTIVE_TINT_ALPHA = 0.06f
private const val PREVIEW_ALPHA = 0.45f
private const val DONE_ALPHA = 0.5f
private const val HINT_TARGET_ALPHA = 0.28f
private const val HINT_EVIDENCE_ALPHA = 0.14f
private const val MINIMAP_FILL_ALPHA = 0.6f
private const val MAX_ZOOM = 3f
private const val GUIDE_EVERY = 5

private class NonogramBoardLayout(
    val fontSize: TextUnit,
    val numberGap: Dp,
    val rowClueWidth: Dp,
    val colClueHeight: Dp,
    val cellSize: Dp,
) {
    val gridX: Dp get() = rowClueWidth + CLUE_GRID_GAP
    val gridY: Dp get() = colClueHeight + CLUE_GRID_GAP
}

private data class NonogramGeometry(
    val gridX: Float,
    val gridY: Float,
    val cell: Float,
    val rows: Int,
    val cols: Int,
) {
    val gridWidth: Float get() = cell * cols
    val gridHeight: Float get() = cell * rows

    fun cellAt(position: Offset, zoom: NonogramZoom): Pair<Int, Int>? {
        val x = position.x - gridX
        val y = position.y - gridY
        if (x < 0f || y < 0f || x >= gridWidth || y >= gridHeight) return null
        val col = floor((x - zoom.offset.x) / (cell * zoom.scale)).toInt()
        val row = floor((y - zoom.offset.y) / (cell * zoom.scale)).toInt()
        return if (row in 0 until rows && col in 0 until cols) row to col else null
    }

    fun run(start: Pair<Int, Int>, position: Offset, zoom: NonogramZoom, alongRow: Boolean): List<Pair<Int, Int>> {
        val (row, col) = start
        return if (alongRow) {
            steps(col, indexAt(position.x - gridX, zoom.offset.x, zoom.scale, cols)).map { row to it }
        } else {
            steps(row, indexAt(position.y - gridY, zoom.offset.y, zoom.scale, rows)).map { it to col }
        }
    }

    private fun indexAt(local: Float, offset: Float, scale: Float, count: Int): Int =
        floor((local - offset) / (cell * scale)).toInt().coerceIn(0, count - 1)

    private fun steps(from: Int, to: Int): List<Int> = if (to >= from) (from..to).toList() else (from downTo to).toList()
}

private data class NonogramZoom(val scale: Float = 1f, val offset: Offset = Offset.Zero) {
    fun clamped(geometry: NonogramGeometry): NonogramZoom = copy(
        offset = Offset(
            offset.x.coerceIn(geometry.gridWidth * (1f - scale), 0f),
            offset.y.coerceIn(geometry.gridHeight * (1f - scale), 0f),
        ),
    )

    fun zoomedBy(factor: Float, focus: Offset, pan: Offset, geometry: NonogramGeometry): NonogramZoom {
        val nextScale = (scale * factor).coerceIn(1f, MAX_ZOOM)
        val moved = focus - (focus - offset) * (nextScale / scale) + pan
        return NonogramZoom(nextScale, moved).clamped(geometry)
    }
}

private class NonogramDragPreview(val cells: List<Pair<Int, Int>>, val pointer: Offset)

private enum class NonogramGesturePhase { PENDING, DRAG, ZOOM }

private enum class ClueTileState { DEFAULT, ACTIVE, DONE, WRONG }

private class NonogramBoardColors(scheme: ColorScheme) {
    val surface = scheme.surface
    val surfaceContainer = scheme.surfaceContainer
    val surfaceContainerHigh = scheme.surfaceContainerHigh
    val onSurface = scheme.onSurface
    val onSurfaceVariant = scheme.onSurfaceVariant
    val outlineVariant = scheme.outlineVariant
    val primary = scheme.primary
    val primaryContainer = scheme.primaryContainer
    val onPrimaryContainer = scheme.onPrimaryContainer
    val tertiary = scheme.tertiary
    val error = scheme.error
    val errorContainer = scheme.errorContainer
    val inverseSurface = scheme.inverseSurface
    val inverseOnSurface = scheme.inverseOnSurface
}

private class NonogramDrawModel(
    val puzzle: NonogramPuzzle,
    val board: NonogramGrid,
    val inputMode: NonogramInputMode,
    val numbers: Map<Int, TextLayoutResult>,
    val colors: NonogramBoardColors,
    val progress: NonogramClueProgress?,
    val completedRows: List<Boolean>,
    val completedCols: List<Boolean>,
    val activeCell: Pair<Int, Int>?,
    val showMistakes: Boolean,
    val hintEvidenceCells: Set<Pair<Int, Int>>,
    val hintTargetCells: Map<Pair<Int, Int>, Int>,
    val hintGhostCells: Map<Pair<Int, Int>, Int>,
) {
    fun tileState(isRow: Boolean, index: Int): ClueTileState {
        val lineProgress = if (isRow) progress?.rows?.getOrNull(index) else progress?.cols?.getOrNull(index)
        val activeIndex = if (isRow) activeCell?.first else activeCell?.second
        return when {
            showMistakes && progress != null && lineProgress == null -> ClueTileState.WRONG
            activeIndex == index -> ClueTileState.ACTIVE
            if (isRow) completedRows[index] else completedCols[index] -> ClueTileState.DONE
            else -> ClueTileState.DEFAULT
        }
    }

    fun numberDone(isRow: Boolean, index: Int, clueIndex: Int): Boolean {
        val lineProgress = if (isRow) progress?.rows?.getOrNull(index) else progress?.cols?.getOrNull(index)
        return lineProgress?.getOrNull(clueIndex) == true
    }
}

private fun clueTextStyle(fontSize: TextUnit) = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Bold)

private fun nonogramBoardLayout(
    puzzle: NonogramPuzzle,
    maxWidth: Dp,
    maxHeight: Dp,
    density: Density,
    measure: (String, TextUnit) -> IntSize,
): NonogramBoardLayout {
    fun layoutAt(fontSp: Float): NonogramBoardLayout {
        val fontSize = fontSp.sp
        val gap = (fontSp * NUMBER_GAP_PER_SP).dp
        val widths = mutableMapOf<Int, Dp>()
        fun widthOf(number: Int): Dp = widths.getOrPut(number) { with(density) { measure(number.toString(), fontSize).width.toDp() } }
        val lineHeight = with(density) { measure("0", fontSize).height.toDp() }
        val rowNeeded = puzzle.rowClues.maxOf { clue -> clue.fold(0.dp) { sum, number -> sum + widthOf(number) } + gap * (clue.size - 1) } +
            ROW_TILE_PADDING * 2
        val colNeeded = lineHeight * puzzle.colClues.maxOf { it.size } + COL_TILE_PADDING * 2
        val rowArea = rowNeeded.coerceAtMost(maxWidth * CLUE_AREA_MAX_FRACTION)
        val colArea = colNeeded.coerceAtMost(maxHeight * CLUE_AREA_MAX_FRACTION)
        val cell = min((maxWidth - rowArea - CLUE_GRID_GAP) / puzzle.cols, (maxHeight - colArea - CLUE_GRID_GAP) / puzzle.rows)
        return NonogramBoardLayout(fontSize, gap, rowArea, colArea, cell.coerceAtLeast(0.dp))
    }
    val large = layoutAt(LARGE_CLUE_SP)
    if (large.cellSize >= LARGE_CLUE_MIN_CELL) return large
    val medium = layoutAt(MEDIUM_CLUE_SP)
    if (medium.cellSize >= MEDIUM_CLUE_MIN_CELL) return medium
    return layoutAt(SMALL_CLUE_SP)
}

@Composable
fun rememberNonogramBoardAspectRatio(puzzle: NonogramPuzzle?, padding: Dp): Float {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(puzzle, padding, density) {
        if (puzzle == null) return@remember 1f
        val layout = nonogramBoardLayout(puzzle, ASPECT_REFERENCE_WIDTH - padding * 2, ASPECT_REFERENCE_HEIGHT, density) { text, fontSize ->
            textMeasurer.measure(text, clueTextStyle(fontSize)).size
        }
        (layout.gridX + layout.cellSize * puzzle.cols + padding * 2) / (layout.gridY + layout.cellSize * puzzle.rows + padding * 2)
    }
}

@Composable
fun NonogramBoard(
    puzzle: NonogramPuzzle,
    board: NonogramGrid,
    inputMode: NonogramInputMode,
    onTap: (row: Int, col: Int) -> Unit,
    onDragPaint: (cells: List<Pair<Int, Int>>) -> Unit,
    modifier: Modifier = Modifier,
    clueProgress: NonogramClueProgress? = null,
    activeCell: Pair<Int, Int>? = null,
    showMistakes: Boolean = false,
    zoomable: Boolean = false,
    hintEvidenceCells: Set<Pair<Int, Int>> = emptySet(),
    hintTargetCells: Map<Pair<Int, Int>, Int> = emptyMap(),
    hintGhostCells: Map<Pair<Int, Int>, Int> = emptyMap(),
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme
    val colors = remember(scheme) { NonogramBoardColors(scheme) }
    val zoomEnabled = zoomable && LocalPinchZoomEnabled.current
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnDragPaint by rememberUpdatedState(onDragPaint)
    val completedRows = remember(board, puzzle) { puzzle.rowClues.indices.map { r -> isNonogramLineComplete(board[r], puzzle.rowClues[r]) } }
    val completedCols = remember(board, puzzle) {
        puzzle.colClues.indices.map { c -> isNonogramLineComplete(board.map { it[c] }, puzzle.colClues[c]) }
    }
    var zoom by remember(puzzle.id) { mutableStateOf(NonogramZoom()) }
    var drag by remember(puzzle.id) { mutableStateOf<NonogramDragPreview?>(null) }

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val layout = remember(puzzle, maxWidth, maxHeight, density) {
            nonogramBoardLayout(puzzle, maxWidth, maxHeight, density) { text, fontSize -> textMeasurer.measure(text, clueTextStyle(fontSize)).size }
        }
        val numbers = remember(puzzle, layout.fontSize, textMeasurer) {
            (puzzle.rowClues + puzzle.colClues).flatten().toSet().associateWith { textMeasurer.measure(it.toString(), clueTextStyle(layout.fontSize)) }
        }
        val geometry = with(density) { NonogramGeometry(layout.gridX.toPx(), layout.gridY.toPx(), layout.cellSize.toPx(), puzzle.rows, puzzle.cols) }
        val model = NonogramDrawModel(
            puzzle, board, inputMode, numbers, colors, clueProgress, completedRows, completedCols,
            activeCell, showMistakes, hintEvidenceCells, hintTargetCells, hintGhostCells,
        )
        fun currentZoom(): NonogramZoom = if (zoomEnabled) zoom.clamped(geometry) else NonogramZoom()

        Canvas(
            Modifier
                .size(layout.gridX + layout.cellSize * puzzle.cols, layout.gridY + layout.cellSize * puzzle.rows)
                .pointerInput(puzzle, geometry, zoomEnabled) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val start = geometry.cellAt(down.position, currentZoom())
                        var phase = NonogramGesturePhase.PENDING
                        var alongRow = true
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                if (pressed.isEmpty()) break
                                if (zoomEnabled && pressed.size >= 2) {
                                    phase = NonogramGesturePhase.ZOOM
                                    drag = null
                                    val focus = event.calculateCentroid() - Offset(geometry.gridX, geometry.gridY)
                                    zoom = currentZoom().zoomedBy(event.calculateZoom(), focus, event.calculatePan(), geometry)
                                    event.changes.forEach { it.consume() }
                                    continue
                                }
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (phase == NonogramGesturePhase.ZOOM || change == null || !change.pressed) {
                                    event.changes.forEach { it.consume() }
                                    continue
                                }
                                if (phase == NonogramGesturePhase.PENDING && start != null) {
                                    val delta = change.position - down.position
                                    if (delta.getDistance() > touchSlop) {
                                        phase = NonogramGesturePhase.DRAG
                                        alongRow = abs(delta.x) > abs(delta.y)
                                    }
                                }
                                if (phase == NonogramGesturePhase.DRAG && start != null) {
                                    drag = NonogramDragPreview(geometry.run(start, change.position, currentZoom(), alongRow), change.position)
                                }
                                change.consume()
                            }
                            when (phase) {
                                NonogramGesturePhase.PENDING -> start?.let { (row, col) -> currentOnTap(row, col) }
                                NonogramGesturePhase.DRAG -> drag?.cells?.let { currentOnDragPaint(it) }
                                NonogramGesturePhase.ZOOM -> Unit
                            }
                        } finally {
                            drag = null
                        }
                    }
                },
        ) {
            val currentZoom = currentZoom()
            val preview = drag
            val rowArea = layout.rowClueWidth.toPx()
            val colArea = layout.colClueHeight.toPx()
            drawColumnClues(model, geometry, currentZoom, colArea)
            drawRowClues(model, geometry, currentZoom, rowArea, layout.numberGap.toPx())
            drawCells(model, geometry, currentZoom, preview)
            drawGridEdge(geometry, currentZoom, colors)
            if (currentZoom.scale > 1f) drawMinimap(model, geometry, currentZoom, rowArea, colArea)
            if (preview != null) drawRunChip(textMeasurer, preview, colors)
        }
    }
}

private fun DrawScope.drawClueTile(rect: Rect, state: ClueTileState, colors: NonogramBoardColors) {
    val background = when (state) {
        ClueTileState.WRONG -> colors.errorContainer
        ClueTileState.ACTIVE -> colors.primaryContainer
        ClueTileState.DONE -> colors.surfaceContainer
        ClueTileState.DEFAULT -> colors.surfaceContainerHigh
    }
    val radius = CornerRadius(TILE_RADIUS.toPx())
    drawRoundRect(background, rect.topLeft, rect.size, radius)
    if (state == ClueTileState.WRONG) {
        val border = ERROR_BORDER.toPx()
        drawRoundRect(
            colors.error,
            Offset(rect.left + border / 2f, rect.top + border / 2f),
            Size(rect.width - border, rect.height - border),
            radius,
            style = Stroke(border),
        )
    }
}

private fun DrawScope.drawClueNumber(text: TextLayoutResult, topLeft: Offset, state: ClueTileState, done: Boolean, colors: NonogramBoardColors) {
    val color = when {
        state == ClueTileState.WRONG -> colors.error
        done || state == ClueTileState.DONE -> colors.onSurfaceVariant.copy(alpha = DONE_ALPHA)
        state == ClueTileState.ACTIVE -> colors.onPrimaryContainer
        else -> colors.onSurface
    }
    drawText(text, color = color, topLeft = topLeft, textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None)
}

private fun DrawScope.drawColumnClues(model: NonogramDrawModel, geometry: NonogramGeometry, zoom: NonogramZoom, colArea: Float) {
    val scaledCell = geometry.cell * zoom.scale
    val inset = TILE_INSET.toPx()
    val padding = COL_TILE_PADDING.toPx()
    clipRect(geometry.gridX, 0f, geometry.gridX + geometry.gridWidth, colArea) {
        for (col in 0 until geometry.cols) {
            val left = geometry.gridX + zoom.offset.x + col * scaledCell
            if (left + scaledCell < geometry.gridX || left > geometry.gridX + geometry.gridWidth) continue
            val rect = Rect(left + inset, 0f, left + scaledCell - inset, colArea)
            val state = model.tileState(isRow = false, col)
            drawClueTile(rect, state, model.colors)
            val clue = model.puzzle.colClues[col]
            var bottom = colArea - padding
            for (k in clue.indices.reversed()) {
                val text = model.numbers.getValue(clue[k])
                bottom -= text.size.height
                drawClueNumber(text, Offset(rect.center.x - text.size.width / 2f, bottom), state, model.numberDone(false, col, k), model.colors)
            }
        }
    }
}

private fun DrawScope.drawRowClues(model: NonogramDrawModel, geometry: NonogramGeometry, zoom: NonogramZoom, rowArea: Float, numberGap: Float) {
    val scaledCell = geometry.cell * zoom.scale
    val inset = TILE_INSET.toPx()
    val padding = ROW_TILE_PADDING.toPx()
    clipRect(0f, geometry.gridY, rowArea, geometry.gridY + geometry.gridHeight) {
        for (row in 0 until geometry.rows) {
            val top = geometry.gridY + zoom.offset.y + row * scaledCell
            if (top + scaledCell < geometry.gridY || top > geometry.gridY + geometry.gridHeight) continue
            val rect = Rect(0f, top + inset, rowArea, top + scaledCell - inset)
            val state = model.tileState(isRow = true, row)
            drawClueTile(rect, state, model.colors)
            val clue = model.puzzle.rowClues[row]
            var right = rowArea - padding
            for (k in clue.indices.reversed()) {
                val text = model.numbers.getValue(clue[k])
                right -= text.size.width
                drawClueNumber(text, Offset(right, rect.center.y - text.size.height / 2f), state, model.numberDone(true, row, k), model.colors)
                right -= numberGap
            }
        }
    }
}

private fun DrawScope.drawCross(x: Float, y: Float, size: Float, color: Color) {
    val half = size * CROSS_FRACTION / 2f
    val centerX = x + size / 2f
    val centerY = y + size / 2f
    val stroke = max(CROSS_MIN_STROKE.toPx(), size * CROSS_STROKE_FRACTION)
    drawLine(color, Offset(centerX - half, centerY - half), Offset(centerX + half, centerY + half), stroke, StrokeCap.Round)
    drawLine(color, Offset(centerX - half, centerY + half), Offset(centerX + half, centerY - half), stroke, StrokeCap.Round)
}

private fun DrawScope.drawFill(x: Float, y: Float, size: Float, color: Color) {
    val inset = FILL_INSET.toPx()
    drawRoundRect(color, Offset(x + inset, y + inset), Size(size - inset * 2, size - inset * 2), CornerRadius(FILL_RADIUS.toPx()))
}

private fun DrawScope.drawCells(model: NonogramDrawModel, geometry: NonogramGeometry, zoom: NonogramZoom, preview: NonogramDragPreview?) {
    val colors = model.colors
    val cell = geometry.cell * zoom.scale
    val rows = geometry.rows
    val cols = geometry.cols
    val firstCol = floor(-zoom.offset.x / cell).toInt().coerceIn(0, cols - 1)
    val lastCol = floor((geometry.gridWidth - zoom.offset.x) / cell).toInt().coerceIn(0, cols - 1)
    val firstRow = floor(-zoom.offset.y / cell).toInt().coerceIn(0, rows - 1)
    val lastRow = floor((geometry.gridHeight - zoom.offset.y) / cell).toInt().coerceIn(0, rows - 1)
    val activeTint = colors.primary.copy(alpha = ACTIVE_TINT_ALPHA)
    val targetTint = colors.tertiary.copy(alpha = HINT_TARGET_ALPHA)
    val evidenceTint = colors.tertiary.copy(alpha = HINT_EVIDENCE_ALPHA)
    val thin = THIN_LINE.toPx()
    val guide = GUIDE_LINE.toPx()
    val targetBorder = HINT_TARGET_BORDER.toPx()
    clipRect(geometry.gridX, geometry.gridY, geometry.gridX + geometry.gridWidth, geometry.gridY + geometry.gridHeight) {
        drawRect(colors.surface, Offset(geometry.gridX, geometry.gridY), Size(geometry.gridWidth, geometry.gridHeight))
        translate(geometry.gridX + zoom.offset.x, geometry.gridY + zoom.offset.y) {
            for (row in firstRow..lastRow) {
                for (col in firstCol..lastCol) {
                    val value = model.board[row][col]
                    val key = row to col
                    val active = model.activeCell?.let { (activeRow, activeCol) -> row == activeRow || col == activeCol } == true
                    val tint = when {
                        value == 1 -> null
                        key in model.hintTargetCells -> targetTint
                        key in model.hintEvidenceCells -> evidenceTint
                        active && value == null -> activeTint
                        else -> null
                    }
                    if (tint != null) drawRect(tint, Offset(col * cell, row * cell), Size(cell, cell))
                }
            }
            val width = cols * cell
            val height = rows * cell
            for (i in 1 until cols) if (i % GUIDE_EVERY != 0) drawLine(colors.outlineVariant, Offset(i * cell, 0f), Offset(i * cell, height), thin)
            for (i in 1 until rows) if (i % GUIDE_EVERY != 0) drawLine(colors.outlineVariant, Offset(0f, i * cell), Offset(width, i * cell), thin)
            for (i in 1 until cols) if (i % GUIDE_EVERY == 0) drawLine(colors.onSurfaceVariant, Offset(i * cell, 0f), Offset(i * cell, height), guide)
            for (i in 1 until rows) if (i % GUIDE_EVERY == 0) drawLine(colors.onSurfaceVariant, Offset(0f, i * cell), Offset(width, i * cell), guide)
            for (row in firstRow..lastRow) {
                for (col in firstCol..lastCol) {
                    val value = model.board[row][col]
                    val target = model.hintTargetCells[row to col]
                    val ghost = model.hintGhostCells[row to col]
                    val x = col * cell
                    val y = row * cell
                    when {
                        value == 1 -> drawFill(x, y, cell, colors.primary)
                        value == 0 -> drawCross(x, y, cell, colors.onSurfaceVariant)
                        target == 0 -> drawCross(x, y, cell, colors.tertiary)
                        ghost == 1 -> drawFill(x, y, cell, colors.primary.copy(alpha = PREVIEW_ALPHA))
                        ghost == 0 -> drawCross(x, y, cell, colors.onSurfaceVariant.copy(alpha = PREVIEW_ALPHA))
                    }
                    if (target != null) {
                        drawRect(
                            colors.tertiary,
                            Offset(x + targetBorder / 2f, y + targetBorder / 2f),
                            Size(cell - targetBorder, cell - targetBorder),
                            style = Stroke(targetBorder),
                        )
                    }
                }
            }
            preview?.cells?.forEach { (row, col) ->
                if (model.board[row][col] == null) {
                    if (model.inputMode == NonogramInputMode.FILL) {
                        drawFill(col * cell, row * cell, cell, colors.primary.copy(alpha = PREVIEW_ALPHA))
                    } else {
                        drawCross(col * cell, row * cell, cell, colors.onSurfaceVariant.copy(alpha = PREVIEW_ALPHA))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGridEdge(geometry: NonogramGeometry, zoom: NonogramZoom, colors: NonogramBoardColors) {
    val stroke = GUIDE_LINE.toPx()
    val outside = stroke / 2f
    clipRect(
        geometry.gridX - outside,
        geometry.gridY - outside,
        geometry.gridX + geometry.gridWidth + outside,
        geometry.gridY + geometry.gridHeight + outside,
    ) {
        drawRect(
            colors.onSurfaceVariant,
            Offset(geometry.gridX + zoom.offset.x, geometry.gridY + zoom.offset.y),
            Size(geometry.gridWidth * zoom.scale, geometry.gridHeight * zoom.scale),
            style = Stroke(stroke),
        )
    }
}

private fun DrawScope.drawMinimap(model: NonogramDrawModel, geometry: NonogramGeometry, zoom: NonogramZoom, rowArea: Float, colArea: Float) {
    val margin = MINIMAP_MARGIN.toPx()
    val side = minOf(MINIMAP_SIZE.toPx(), rowArea - margin * 2, colArea - margin * 2)
    if (side < MINIMAP_MIN_SIZE.toPx()) return
    val aspect = geometry.cols.toFloat() / geometry.rows
    val width = if (aspect >= 1f) side else side * aspect
    val height = if (aspect >= 1f) side / aspect else side
    val left = (rowArea - width) / 2f
    val top = (colArea - height) / 2f
    val colors = model.colors
    drawRoundRect(colors.surfaceContainerHigh, Offset(left, top), Size(width, height), CornerRadius(MINIMAP_RADIUS.toPx()))
    val cellWidth = width / geometry.cols
    val cellHeight = height / geometry.rows
    val fill = colors.onSurfaceVariant.copy(alpha = MINIMAP_FILL_ALPHA)
    for (row in 0 until geometry.rows) {
        for (col in 0 until geometry.cols) {
            if (model.board[row][col] == 1) drawRect(fill, Offset(left + col * cellWidth, top + row * cellHeight), Size(cellWidth, cellHeight))
        }
    }
    val viewLeft = -zoom.offset.x / (geometry.gridWidth * zoom.scale)
    val viewTop = -zoom.offset.y / (geometry.gridHeight * zoom.scale)
    val stroke = MINIMAP_VIEW_STROKE.toPx()
    drawRect(
        colors.primary,
        Offset(left + viewLeft * width, top + viewTop * height),
        Size(width / zoom.scale, height / zoom.scale),
        style = Stroke(stroke),
    )
}

private fun DrawScope.drawRunChip(textMeasurer: TextMeasurer, preview: NonogramDragPreview, colors: NonogramBoardColors) {
    val text = textMeasurer.measure(preview.cells.size.toString(), TextStyle(fontSize = CHIP_TEXT_SP.sp, fontWeight = FontWeight.Bold))
    val paddingH = CHIP_PADDING_H.toPx()
    val paddingV = CHIP_PADDING_V.toPx()
    val width = text.size.width + paddingH * 2
    val height = text.size.height + paddingV * 2
    val left = (preview.pointer.x - width / 2f).coerceIn(0f, (size.width - width).coerceAtLeast(0f))
    val top = (preview.pointer.y - CHIP_LIFT.toPx() - height).coerceAtLeast(0f)
    drawRoundRect(colors.inverseSurface, Offset(left, top), Size(width, height), CornerRadius(height / 2f))
    drawText(text, color = colors.inverseOnSurface, topLeft = Offset(left + paddingH, top + paddingV))
}
