package com.quietgrid.app.games.blockescape

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.standardDifficultyLabelRes
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockescape_moves
import com.quietgrid.shared.resources.challenger_solved_label
import com.quietgrid.shared.resources.challenger_tier_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun BlockEscapeChallengerPlayScreen(
    onFinished: (ChallengerResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        BlockEscapeChallengerViewModel(
            graph.bundledFiles,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.appForeground,
        )
    }

    CollectPuzzleResult(viewModel.result, onFinished)

    PlatformBackHandler { viewModel.endRun() }

    val session = viewModel.session
    val haptics = rememberHapticController()

    val info = if (session == null) {
        emptyList()
    } else {
        listOf(
            InfoItem.Label("${stringResource(Res.string.challenger_tier_label)}: ${stringResource(standardDifficultyLabelRes(session.tier))}"),
            InfoItem.Label("${stringResource(Res.string.challenger_solved_label)}: ${session.puzzlesSolved}"),
            InfoItem.Label(stringResource(Res.string.blockescape_moves, session.puzzleSession.moves)),
        )
    }

    GamePlayScaffold(
        gameId = GameId.BLOCKESCAPE,
        timer = session?.let { PlayTimer.Countdown(it.secondsRemaining.toInt()) },
        onBack = viewModel::endRun,
        onEndPuzzle = viewModel::endRun,
        info = info,
        dockHeight = ::blockEscapeDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                BlockEscapeDock(
                    sizeClass = sizeClass,
                    canUndo = viewModel.canUndo,
                    onUndo = viewModel::onUndo,
                )
            }
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = true,
                zoomable = false,
            ) {
                session?.let { current ->
                    key(current.puzzleSession.puzzle.id) {
                        BlockEscapeGrid(
                            blocks = current.puzzleSession.blocks,
                            hint = null,
                            onMove = viewModel::onMove,
                            onPickUp = { haptics.tapFeedback() },
                        )
                    }
                }
            }
        },
    )
}
