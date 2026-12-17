package com.quietgrid.app.games.cryptarithm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.app.ui.play.heartsInfo
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_letters_filled
import org.jetbrains.compose.resources.stringResource

@Composable
fun CryptarithmChallengerPlayScreen(onFinished: (ChallengerResult) -> Unit) {
    val viewModel = appViewModel { graph ->
        CryptarithmChallengerViewModel(
            graph.bundledFiles,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.appForeground,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    PlatformBackHandler { viewModel.endRun() }

    val haptics = rememberHapticController()
    LaunchedEffect(viewModel.wrongLineTrigger) {
        if (viewModel.wrongLineTrigger > 0) haptics.incorrectFeedback()
    }

    val session = viewModel.session
    val puzzle = session?.puzzleSession
    val grid = remember(puzzle?.entry) { puzzle?.entry?.let(::cryptarithmGlyphGrid) }
    val letterCount = puzzle?.puzzle?.letters?.size ?: 0
    val info = if (session == null || puzzle == null) {
        emptyList()
    } else {
        listOf(
            heartsInfo(session.livesRemaining, CRYPTARITHM_CHALLENGER_CONFIG.startingLives, viewModel.wrongLineTrigger),
            InfoItem.Label(stringResource(Res.string.cryptarithm_letters_filled, cryptarithmFilledCount(puzzle), letterCount)),
        )
    }

    GamePlayScaffold(
        gameId = GameId.CRYPTARITHM,
        timer = session?.let { PlayTimer.Countdown(it.secondsRemaining.toInt()) },
        onBack = viewModel::endRun,
        onEndPuzzle = viewModel::endRun,
        info = info,
        boardAspectRatio = grid?.takeIf { it.rows > 0 }?.let { it.columns.toFloat() / it.rows } ?: 1f,
        rulesContent = CryptarithmQuickStart,
        wideDock = true,
        dockHeight = { cryptarithmDockHeight(it, letterCount) },
        dock = { sizeClass ->
            if (puzzle != null) {
                CryptarithmDock(
                    sizeClass,
                    cryptarithmDockModel(puzzle, viewModel::onLetter, viewModel::onDigit, viewModel::onToggleNotes, viewModel::onClear, viewModel::onUndo),
                )
            }
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = true, showFrame = false, zoomable = true) {
                if (puzzle != null && grid != null) {
                    key(puzzle.entry.id) {
                        CryptarithmBoard(
                            grid = grid,
                            digits = puzzle.digits,
                            selected = puzzle.selected,
                            highlight = null,
                            lineEvents = viewModel.lineEvents,
                            flash = viewModel.flash,
                            onLetter = viewModel::onLetter,
                        )
                    }
                }
            }
        },
    )
}
