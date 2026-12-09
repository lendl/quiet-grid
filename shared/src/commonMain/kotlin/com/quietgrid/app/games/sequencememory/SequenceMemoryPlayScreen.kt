package com.quietgrid.app.games.sequencememory

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.sequencememory_round_label
import com.quietgrid.shared.resources.sequencememory_status_repeat
import com.quietgrid.shared.resources.sequencememory_status_watch
import com.quietgrid.shared.resources.sequencememory_status_wrong
import org.jetbrains.compose.resources.stringResource

@Composable
fun SequenceMemoryPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (SequenceMemoryResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        SequenceMemoryPlayViewModel(
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.appForeground,
            graph.motionSettings,
            graph.badgeRepository,
            difficulty,
            resume,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session
    val haptics = rememberHapticController()
    LaunchedEffect(viewModel.roundCompleteTrigger) {
        if (viewModel.roundCompleteTrigger > 0) haptics.correctFeedback()
    }
    LaunchedEffect(viewModel.wrongTapTrigger) {
        if (viewModel.wrongTapTrigger > 0) haptics.incorrectFeedback()
    }

    GamePlayScaffold(
        gameId = GameId.SEQUENCEMEMORY,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        finishing = finishing,
        difficulty = session?.let { Difficulty.fromKey(it.difficulty) },
        info = if (session == null) {
            emptyList()
        } else {
            val statusRes = when (session.phase) {
                SequenceMemoryPhase.SHOWING -> Res.string.sequencememory_status_watch
                SequenceMemoryPhase.INPUT, SequenceMemoryPhase.WON -> Res.string.sequencememory_status_repeat
                SequenceMemoryPhase.FAILED -> Res.string.sequencememory_status_wrong
            }
            listOf(
                InfoItem.Label(stringResource(Res.string.sequencememory_round_label, session.sequence.size, sequenceMemoryConfig(session).targetLength)),
                InfoItem.Label(stringResource(statusRes), emphasized = true),
            )
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = !resume, zoomable = false, showFrame = false) {
                if (session != null) {
                    val config = sequenceMemoryConfig(session)
                    Box(Modifier.padding(24.dp)) {
                        SequenceMemoryGrid(
                            padCount = config.padCount,
                            columns = config.columns,
                            litPad = viewModel.litPad,
                            wrongPad = session.wrongPad,
                            enabled = session.phase == SequenceMemoryPhase.INPUT,
                            onPadTap = { pad ->
                                haptics.tapFeedback()
                                viewModel.onPadTap(pad)
                            },
                        )
                    }
                }
            }
        },
    )
}
