package com.quietgrid.app.games.hexminesweeper

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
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
import com.quietgrid.app.ui.minesweeper.minesweeperInputModeOf
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.PlayHintAction
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.app.ui.play.playModeDockHeight
import com.quietgrid.engine.minesweeper.MinesweeperTechnique
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_hint_cell
import com.quietgrid.shared.resources.minesweeper_hint_clue_pair_body
import com.quietgrid.shared.resources.minesweeper_hint_clue_pair_mines_body
import com.quietgrid.shared.resources.minesweeper_hint_forced_mines_body
import com.quietgrid.shared.resources.minesweeper_hint_full_clue_resolution_body
import com.quietgrid.shared.resources.minesweeper_hint_guess_body
import com.quietgrid.shared.resources.minesweeper_hint_guess_title
import com.quietgrid.shared.resources.minesweeper_hint_hide
import com.quietgrid.shared.resources.minesweeper_hint_mines_left_body
import com.quietgrid.shared.resources.minesweeper_hint_mines_left_mines_body
import com.quietgrid.shared.resources.minesweeper_hint_show
import com.quietgrid.shared.resources.minesweeper_hint_tile_one
import com.quietgrid.shared.resources.minesweeper_hint_tile_other
import com.quietgrid.shared.resources.minesweeper_hint_title_clue_pair
import com.quietgrid.shared.resources.minesweeper_hint_title_forced_mines
import com.quietgrid.shared.resources.minesweeper_hint_title_full_clue_resolution
import com.quietgrid.shared.resources.minesweeper_hint_title_mines_left
import com.quietgrid.shared.resources.minesweeper_mines_left_count
import org.jetbrains.compose.resources.stringResource

@Composable
fun HexMinesweeperPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (HexMinesweeperResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        HexMinesweeperPlayViewModel(
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.badgeRepository,
            graph.appForeground,
            graph.motionSettings,
            difficulty,
            resume,
            startInputMode = { minesweeperInputModeOf(graph.gamePreferencesRepository.startInputMode(GameId.HEXMINESWEEPER)) },
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session
    val haptics = rememberHapticController()
    val hint = viewModel.hint

    GamePlayScaffold(
        gameId = GameId.HEXMINESWEEPER,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        finishing = finishing,
        foldRows = session?.puzzle?.rows,
        foldCols = session?.puzzle?.cols,
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        boardAspectRatio = session?.let { hexMinesweeperAspectRatio(it.puzzle.rows, it.puzzle.cols) } ?: 1f,
        hint = PlayHintAction(
            active = hint != null,
            busy = viewModel.isComputingHint,
            contentDescription = stringResource(if (hint != null) Res.string.minesweeper_hint_hide else Res.string.minesweeper_hint_show),
            onClick = { viewModel.toggleHint() },
        ),
        hintMessage = hint?.let { current ->
            val (title, body) = hexMinesweeperHintText(current)
            PlayHintMessage(title, body)
        },
        info = if (session == null) {
            emptyList()
        } else {
            val minesLeft = maxOf(0, session.board.mines - countFlaggedHexMinesweeperCells(session.board))
            listOf(InfoItem.Label(stringResource(Res.string.minesweeper_mines_left_count, minesLeft), emphasized = true))
        },
        dockHeight = ::playModeDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                HexMinesweeperModeDock(sizeClass, viewModel.inputMode, onModeChange = viewModel::selectInputMode)
            }
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = !resume) {
                if (session != null) {
                    HexMinesweeperGrid(
                        board = session.board,
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        onTap = { row, col -> haptics.tapFeedback(); viewModel.onCellPress(row, col, longPress = false) },
                        onLongPress = { row, col -> haptics.tapFeedback(); viewModel.onCellPress(row, col, longPress = true) },
                        hintEvidenceCells = hint?.evidenceCells.orEmpty(),
                        hintTargetCells = hint?.targetCells.orEmpty(),
                    )
                }
            }
        },
    )
}

@Composable
private fun hexMinesweeperCellLabel(cell: Pair<Int, Int>?): String =
    cell?.let { stringResource(Res.string.minesweeper_hint_cell, it.first + 1, it.second + 1) }.orEmpty()

@Composable
private fun hexMinesweeperHintText(hint: HexMinesweeperHint): Pair<String, String> {
    if (hint !is HexMinesweeperDeductionHint) {
        return stringResource(Res.string.minesweeper_hint_guess_title) to stringResource(Res.string.minesweeper_hint_guess_body)
    }
    val tiles = stringResource(if (hint.targetCells.size == 1) Res.string.minesweeper_hint_tile_one else Res.string.minesweeper_hint_tile_other)
    val pairArgs = arrayOf(tiles, hexMinesweeperCellLabel(hint.clueCell), hexMinesweeperCellLabel(hint.secondClueCell))
    return when (hint.technique) {
        MinesweeperTechnique.CLUE_COUNT ->
            if (hint.flagsMines) {
                stringResource(Res.string.minesweeper_hint_title_forced_mines) to
                    stringResource(Res.string.minesweeper_hint_forced_mines_body, tiles)
            } else {
                stringResource(Res.string.minesweeper_hint_title_full_clue_resolution) to
                    stringResource(Res.string.minesweeper_hint_full_clue_resolution_body, tiles)
            }
        MinesweeperTechnique.CLUE_PAIR ->
            stringResource(Res.string.minesweeper_hint_title_clue_pair) to
                stringResource(
                    if (hint.flagsMines) Res.string.minesweeper_hint_clue_pair_mines_body else Res.string.minesweeper_hint_clue_pair_body,
                    *pairArgs,
                )
        MinesweeperTechnique.MINE_COUNT ->
            stringResource(Res.string.minesweeper_hint_title_mines_left) to
                stringResource(
                    if (hint.flagsMines) Res.string.minesweeper_hint_mines_left_mines_body else Res.string.minesweeper_hint_mines_left_body,
                    tiles,
                )
    }
}
