package com.quietgrid.app.games.matchingpairs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.standardDifficultyLabelRes
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.challenger_solved_label
import com.quietgrid.shared.resources.challenger_tier_label
import com.quietgrid.shared.resources.matchingpairs_pairs_found
import org.jetbrains.compose.resources.stringResource

@Composable
fun MatchingPairsChallengerPlayScreen(
    onFinished: (ChallengerResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        MatchingPairsChallengerViewModel(
            graph.bundledFiles,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.appForeground,
        )
    }

    CollectPuzzleResult(viewModel.result, onFinished)
    PlatformBackHandler { viewModel.endRun() }
    MatchingPairsFlipFeedback(viewModel.lastFlip)

    val session = viewModel.session
    val board = session?.puzzleSession

    val info = if (session == null || board == null) {
        emptyList()
    } else {
        listOf(
            InfoItem.Label("${stringResource(Res.string.challenger_tier_label)}: ${stringResource(standardDifficultyLabelRes(session.tier))}"),
            InfoItem.Label("${stringResource(Res.string.challenger_solved_label)}: ${session.puzzlesSolved}"),
            InfoItem.Label(stringResource(Res.string.matchingpairs_pairs_found, board.play.pairsFound, board.puzzle.pairCount)),
        )
    }

    GamePlayScaffold(
        gameId = GameId.MATCHINGPAIRS,
        timer = session?.let { PlayTimer.Countdown(it.secondsRemaining.toInt()) },
        onBack = viewModel::endRun,
        onEndPuzzle = viewModel::endRun,
        info = info,
        boardAspectRatio = board?.let { it.puzzle.cols.toFloat() / it.puzzle.rows } ?: 1f,
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = true,
                zoomable = false,
                showFrame = false,
            ) {
                board?.let { current ->
                    key(current.puzzle.id) {
                        MatchingPairsGrid(
                            rows = current.puzzle.rows,
                            cols = current.puzzle.cols,
                            faces = current.puzzle.faces,
                            play = current.play,
                            onCardTap = viewModel::onCardTap,
                        )
                    }
                }
            }
        },
    )
}
