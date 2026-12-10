package com.quietgrid.app.games.game2048

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.QuickStartContent
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.session.FinishKind
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.game2048_score_value
import kotlin.math.abs
import kotlin.math.max
import org.jetbrains.compose.resources.stringResource

private val SWIPE_THRESHOLD_DP = 24.dp

@Composable
fun Game2048PlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (Game2048Result) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        Game2048PlayViewModel(
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.badgeRepository,
            graph.appForeground,
            graph.motionSettings,
            difficulty,
            resume,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session

    Game2048PlayLayout(
        board = session?.board,
        lastMove = viewModel.lastMove,
        playFresh = !resume,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        onSwipe = viewModel::onSwipe,
        finishing = finishing,
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        info = if (session == null) {
            emptyList()
        } else {
            listOf(InfoItem.Label(stringResource(Res.string.game2048_score_value, session.board.score), emphasized = true))
        },
    )
}

@Composable
fun Game2048PlayLayout(
    board: Game2048Board?,
    lastMove: Game2048MoveResult?,
    playFresh: Boolean,
    timer: PlayTimer?,
    onBack: () -> Unit,
    onEndPuzzle: () -> Unit,
    onSwipe: (Game2048Direction) -> Unit,
    info: List<InfoItem>,
    finishing: FinishKind? = null,
    difficulty: Difficulty? = null,
    rulesContent: QuickStartContent? = null,
) {
    val haptics = rememberHapticController()
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    val density = LocalDensity.current
    val thresholdPx = with(density) { SWIPE_THRESHOLD_DP.toPx() }

    GamePlayScaffold(
        gameId = GameId.GAME_2048,
        timer = timer,
        onBack = onBack,
        onEndPuzzle = onEndPuzzle,
        finishing = finishing,
        modifier = Modifier.pointerInput(Unit) {
            var totalDrag = Offset.Zero
            detectDragGestures(
                onDragStart = { totalDrag = Offset.Zero },
                onDrag = { change, dragAmount ->
                    totalDrag += dragAmount
                    change.consume()
                },
                onDragEnd = {
                    val dx = totalDrag.x
                    val dy = totalDrag.y
                    if (max(abs(dx), abs(dy)) > thresholdPx) {
                        val direction = if (abs(dx) > abs(dy)) {
                            if (dx > 0) Game2048Direction.RIGHT else Game2048Direction.LEFT
                        } else {
                            if (dy > 0) Game2048Direction.DOWN else Game2048Direction.UP
                        }
                        haptics.tapFeedback()
                        currentOnSwipe(direction)
                    }
                },
            )
        },
        difficulty = difficulty,
        info = info,
        rulesContent = rulesContent,
        board = {
            PuzzleBoardContainer(visible = board != null, playFresh = playFresh, zoomable = false, showFrame = false) {
                if (board != null) {
                    Game2048Grid(board = board, lastMove = lastMove)
                }
            }
        },
    )
}
