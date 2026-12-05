package com.quietgrid.app.games.matchingpairs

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
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.engine.matchingpairs.MatchingPairsFlipOutcome
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.matchingpairs_mistakes
import com.quietgrid.shared.resources.matchingpairs_pairs_found
import org.jetbrains.compose.resources.stringResource

@Composable
fun MatchingPairsPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (MatchingPairsResult) -> Unit,
    journey: JourneyRequest? = null,
    onRestarted: () -> Unit = {},
) {
    val viewModel = appViewModel { graph ->
        MatchingPairsPlayViewModel(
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

    MatchingPairsFlipFeedback(viewModel.lastFlip)

    val session = viewModel.session
    val puzzle = session?.puzzle
    GamePlayScaffold(
        gameId = GameId.MATCHINGPAIRS,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        onRestartPuzzle = if (journey != null) viewModel::restartPuzzle else null,
        restarting = viewModel.restarting,
        finishing = finishing,
        foldRows = puzzle?.rows,
        foldCols = puzzle?.cols,
        difficulty = puzzle?.let { Difficulty.fromKey(it.difficulty) },
        boardAspectRatio = puzzle?.let { it.cols.toFloat() / it.rows } ?: 1f,
        info = if (session == null) {
            emptyList()
        } else {
            listOf(
                InfoItem.Label(stringResource(Res.string.matchingpairs_pairs_found, session.play.pairsFound, session.puzzle.pairCount)),
                InfoItem.Label(stringResource(Res.string.matchingpairs_mistakes, session.play.mistakes)),
            )
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = !resume,
                zoomable = false,
                showFrame = false,
            ) {
                session?.let { current ->
                    MatchingPairsGrid(
                        rows = current.puzzle.rows,
                        cols = current.puzzle.cols,
                        faces = current.puzzle.faces,
                        play = current.play,
                        onCardTap = viewModel::onCardTap,
                    )
                }
            }
        },
    )
}

@Composable
fun MatchingPairsFlipFeedback(flip: MatchingPairsFlipEvent?) {
    val haptics = rememberHapticController()
    LaunchedEffect(flip) {
        when (flip?.outcome) {
            MatchingPairsFlipOutcome.MATCH, MatchingPairsFlipOutcome.SOLVED -> haptics.correctFeedback()
            MatchingPairsFlipOutcome.FIRST, MatchingPairsFlipOutcome.MISMATCH, MatchingPairsFlipOutcome.MISTAKE -> haptics.tapFeedback()
            MatchingPairsFlipOutcome.IGNORED, null -> Unit
        }
    }
}
