package com.quietgrid.app.games.hashi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayHintAction
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.hashi_hint_content_description
import com.quietgrid.shared.resources.hashi_islands_done
import org.jetbrains.compose.resources.stringResource

private const val HASHI_ZOOM_MIN_COLUMNS = 10

@Composable
fun HashiPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (HashiResult) -> Unit,
    journey: JourneyRequest? = null,
    onRestarted: () -> Unit = {},
) {
    val viewModel = appViewModel { graph ->
        HashiPlayViewModel(
            graph.bundledFiles,
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.journeyProgressRepository,
            graph.badgeRepository,
            graph.appForeground,
            graph.motionSettings,
            difficulty,
            resume,
            journey,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    CollectPuzzleResult(viewModel.restarts) { onRestarted() }
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session
    val haptics = rememberHapticController()
    LaunchedEffect(viewModel.lastTapEvent) {
        val event = viewModel.lastTapEvent ?: return@LaunchedEffect
        if (event.blocked) haptics.incorrectFeedback() else haptics.tapFeedback()
    }

    val islandStates = session?.let { hashiIslandStates(it) }
    GamePlayScaffold(
        gameId = GameId.HASHI,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        onRestartPuzzle = if (journey != null) viewModel::restartPuzzle else null,
        restarting = viewModel.restarting,
        finishing = finishing,
        foldRows = session?.puzzle?.rows,
        foldCols = session?.puzzle?.cols,
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        hint = PlayHintAction(
            active = false,
            busy = viewModel.isComputingHint,
            contentDescription = stringResource(Res.string.hashi_hint_content_description),
            onClick = viewModel::onHint,
        ),
        info = if (islandStates == null) {
            emptyList()
        } else {
            listOf(
                InfoItem.Label(
                    stringResource(Res.string.hashi_islands_done, islandStates.count { it == HashiIslandState.COMPLETE }, islandStates.size),
                ),
            )
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = !resume,
                zoomable = (session?.puzzle?.cols ?: 0) >= HASHI_ZOOM_MIN_COLUMNS,
                singleFingerPan = false,
            ) {
                session?.let { current ->
                    HashiGrid(
                        board = current.board,
                        bridges = current.bridges,
                        islandStates = islandStates.orEmpty(),
                        highlight = current.highlight,
                        lastTap = viewModel.lastTapEvent,
                        selectedIsland = viewModel.selectedIsland,
                        onIslandTap = viewModel::onIslandTap,
                        onGapTap = viewModel::onGapTap,
                        onSwipe = viewModel::onSwipe,
                        onEmptyTap = viewModel::onEmptyTap,
                    )
                }
            }
        },
    )
}
