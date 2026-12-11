package com.quietgrid.app.games.blockfill

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_tryit_miss
import com.quietgrid.shared.resources.blockfill_tryit_step_column
import com.quietgrid.shared.resources.blockfill_tryit_step_row
import kotlin.math.roundToInt

private const val TRY_IT_LAST = BLOCKFILL_BOARD_SIZE - 1
private const val TRY_IT_GAP_START = 3
private const val TRY_IT_COLUMN_HEIGHT = 5
private val TRY_IT_LIFT = 56.dp
private const val TRY_IT_FLOATING_ALPHA = 0.9f

private fun tryItShape(id: String): BlockFillPiece = shapeDefToPiece(ALL_SHAPES.first { it.id == id })

fun blockFillTryItStart(): BlockFillBoard = List(BLOCKFILL_BOARD_SIZE) { row ->
    List(BLOCKFILL_BOARD_SIZE) { col ->
        val bottomRow = row == TRY_IT_LAST && col !in TRY_IT_GAP_START..TRY_IT_GAP_START + 1
        val rightColumn = col == TRY_IT_LAST && row < TRY_IT_COLUMN_HEIGHT
        if (bottomRow || rightColumn) BlockFillShapeFamily.STRAIGHT3 else null
    }
}

fun blockFillTryItTray(): List<BlockFillPiece?> = listOf(tryItShape("domino-h"), tryItShape("straight3-v"))

fun blockFillTryItDrop(board: BlockFillBoard, piece: BlockFillPiece, anchorRow: Int, anchorCol: Int): BlockFillBoard? =
    resolvePlacement(board, piece, anchorRow, anchorCol, comboStreak = 0, multiplier = 1)
        ?.takeIf { it.linesCleared > 0 }
        ?.board

val BlockFillTryIt = TryItExample(firstLineRes = Res.string.blockfill_tryit_step_row) { state -> BlockFillTryItBoard(state) }

@Composable
private fun BlockFillTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var board by remember { mutableStateOf(blockFillTryItStart()) }
    var tray by remember { mutableStateOf(blockFillTryItTray()) }
    var boardCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var slotCoordinates by remember { mutableStateOf(mapOf<Int, LayoutCoordinates>()) }
    var containerCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var pointer by remember { mutableStateOf(Offset.Zero) }
    var rejectedDrops by remember { mutableIntStateOf(0) }
    val shakeX = remember { Animatable(0f) }
    val liftPx = with(LocalDensity.current) { TRY_IT_LIFT.toPx() }

    LaunchedEffect(rejectedDrops) {
        if (rejectedDrops == 0) return@LaunchedEffect
        shakeX.snapTo(0f)
        shakeX.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 400
                -10f at 60
                10f at 120
                -6f at 220
                0f at 400
            },
        )
        draggingIndex = null
    }

    fun anchorFor(piece: BlockFillPiece): BlockFillDragAnchor? {
        val coordinates = boardCoordinates ?: return null
        val size = coordinates.size.width / BLOCKFILL_BOARD_SIZE.toFloat()
        if (size <= 0f) return null
        val origin = coordinates.positionInRoot()
        val topLeft = floatingPieceTopLeft(pointer.x, pointer.y, piece.cells, size, liftPx)
        return resolveAnchorCell(topLeft.x, topLeft.y, origin.x, origin.y, size, board, piece.cells)
    }

    val cellPx = boardCoordinates?.size?.width?.div(BLOCKFILL_BOARD_SIZE.toFloat())
    val dragging = draggingIndex?.let { tray.getOrNull(it) }
    val anchor = dragging?.let { anchorFor(it) }
    val preview = if (dragging != null) {
        BlockFillDragPreview(
            pieceCells = dragging.cells,
            family = dragging.family,
            anchor = anchor,
            clearedLines = anchor?.let { previewClearedLines(board, dragging.cells, it.row, it.col) }
                ?: BlockFillClearedLines(emptySet(), emptySet()),
        )
    } else {
        null
    }

    fun drop() {
        val index = draggingIndex ?: return
        val piece = tray.getOrNull(index)
        val target = piece?.let { anchorFor(it) }
        val next = if (piece != null && target != null) blockFillTryItDrop(board, piece, target.row, target.col) else null
        if (next == null) {
            haptics.incorrectFeedback()
            state.lineRes = Res.string.blockfill_tryit_miss
            rejectedDrops++
            return
        }
        draggingIndex = null
        board = next
        tray = tray.mapIndexed { i, p -> if (i == index) null else p }
        if (tray.all { it == null }) {
            haptics.correctFeedback()
            state.markSolved()
        } else {
            haptics.tapFeedback()
            state.lineRes = Res.string.blockfill_tryit_step_column
        }
    }

    Box(Modifier.fillMaxWidth().onGloballyPositioned { containerCoordinates = it }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BlockFillGrid(
                board = board,
                dragPreview = preview,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                onBoardMeasured = { boardCoordinates = it },
            )
            BlockFillTray(
                tray = tray,
                placeablePieces = tray.map { it != null && pieceFitsAnywhere(board, it.cells) },
                draggingPieceIndex = draggingIndex,
                onSlotMeasured = { index, coordinates -> slotCoordinates = slotCoordinates + (index to coordinates) },
                onDragStart = { index, start ->
                    draggingIndex = index
                    pointer = (slotCoordinates[index]?.positionInRoot() ?: Offset.Zero) + start
                },
                onDrag = { amount -> pointer += amount },
                onDragEnd = { drop() },
                onDragCancel = { draggingIndex = null },
            )
        }
        val containerOrigin = containerCoordinates?.positionInRoot()
        if (dragging != null && containerOrigin != null && cellPx != null) {
            BlockFillPieceGlyph(
                piece = dragging,
                cellSize = with(LocalDensity.current) { cellPx.toDp() },
                cellGap = BLOCKFILL_BOARD_TILE_GAP,
                alpha = if (anchor != null) TRY_IT_FLOATING_ALPHA else UNPLACEABLE_PIECE_ALPHA,
                modifier = Modifier
                    .offset {
                        val topLeft = floatingPieceTopLeft(pointer.x, pointer.y, dragging.cells, cellPx, liftPx)
                        IntOffset((topLeft.x - containerOrigin.x).roundToInt(), (topLeft.y - containerOrigin.y).roundToInt())
                    }
                    .graphicsLayer { translationX = shakeX.value },
            )
        }
    }
}
