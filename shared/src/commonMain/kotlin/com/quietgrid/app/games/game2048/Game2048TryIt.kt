package com.quietgrid.app.games.game2048

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.game2048_tryit_step_join
import com.quietgrid.shared.resources.game2048_tryit_step_slide
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private const val TRY_IT_SIZE = 2
private const val TRY_IT_SEED = 2048
private const val TRY_IT_RESET_MS = 1200L
private val TRY_IT_SWIPE_THRESHOLD = 24.dp

private val TRY_IT_PUZZLE = Game2048Puzzle(
    difficulty = Difficulty.EASY.key,
    size = TRY_IT_SIZE,
    fourSpawnChance = 0.0,
    targetTile = 8,
)

fun game2048TryItStart(): Game2048Board = Game2048Board(
    size = TRY_IT_SIZE,
    tiles = listOf(listOf(2, 2), listOf(4, null)),
    score = 0,
    moveCount = 0,
    status = Game2048Status.PLAYING,
)

fun game2048TryItReadyToJoin(board: Game2048Board): Boolean = board.tiles.flatten().count { it == 4 } >= 2

fun game2048TryItSwipe(board: Game2048Board, direction: Game2048Direction, random: Random): Game2048MoveResult =
    applyGame2048MoveDetailed(board, TRY_IT_PUZZLE, direction, random)

val Game2048TryIt = TryItExample(firstLineRes = Res.string.game2048_tryit_step_slide) { state -> Game2048TryItBoard(state) }

@Composable
private fun Game2048TryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    val random = remember { Random(TRY_IT_SEED) }
    var board by remember { mutableStateOf(game2048TryItStart()) }
    var lastMove by remember { mutableStateOf<Game2048MoveResult?>(null) }
    val currentBoard by rememberUpdatedState(board)
    val thresholdPx = with(LocalDensity.current) { TRY_IT_SWIPE_THRESHOLD.toPx() }

    LaunchedEffect(board.status) {
        if (board.status == Game2048Status.LOST) {
            haptics.incorrectFeedback()
            delay(TRY_IT_RESET_MS)
            board = game2048TryItStart()
            lastMove = null
            state.lineRes = Res.string.game2048_tryit_step_slide
        }
    }

    fun swipe(direction: Game2048Direction) {
        val result = game2048TryItSwipe(currentBoard, direction, random)
        if (result.board == currentBoard) return
        board = result.board
        lastMove = result
        when (result.board.status) {
            Game2048Status.WON -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            Game2048Status.PLAYING -> {
                haptics.tapFeedback()
                state.lineRes = if (game2048TryItReadyToJoin(result.board)) {
                    Res.string.game2048_tryit_step_join
                } else {
                    Res.string.game2048_tryit_step_slide
                }
            }
            Game2048Status.LOST -> Unit
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) {
                var total = Offset.Zero
                detectDragGestures(
                    onDragStart = { total = Offset.Zero },
                    onDrag = { change, amount ->
                        total += amount
                        change.consume()
                    },
                    onDragEnd = {
                        if (maxOf(abs(total.x), abs(total.y)) > thresholdPx) {
                            val direction = if (abs(total.x) > abs(total.y)) {
                                if (total.x > 0) Game2048Direction.RIGHT else Game2048Direction.LEFT
                            } else {
                                if (total.y > 0) Game2048Direction.DOWN else Game2048Direction.UP
                            }
                            swipe(direction)
                        }
                    },
                )
            },
    ) {
        Game2048Grid(board = board, lastMove = lastMove)
    }
}
