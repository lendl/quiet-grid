package com.quietgrid.app.games.minesweeper

import androidx.compose.foundation.layout.Box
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
import com.quietgrid.app.ui.seasonal.rememberHalloweenActive
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_hint_all_mines_accounted_for_body
import com.quietgrid.shared.resources.minesweeper_hint_cell
import com.quietgrid.shared.resources.minesweeper_hint_clue_pair_body
import com.quietgrid.shared.resources.minesweeper_hint_full_clue_resolution_body
import com.quietgrid.shared.resources.minesweeper_hint_guaranteed_safe_tile_body
import com.quietgrid.shared.resources.minesweeper_hint_guess_body
import com.quietgrid.shared.resources.minesweeper_hint_guess_title
import com.quietgrid.shared.resources.minesweeper_hint_hide
import com.quietgrid.shared.resources.minesweeper_hint_mine_one
import com.quietgrid.shared.resources.minesweeper_hint_mine_other
import com.quietgrid.shared.resources.minesweeper_hint_mines_left_body
import com.quietgrid.shared.resources.minesweeper_hint_only_one_possible_mine_body
import com.quietgrid.shared.resources.minesweeper_hint_show
import com.quietgrid.shared.resources.minesweeper_hint_single_mine_logic_body
import com.quietgrid.shared.resources.minesweeper_hint_tile_one
import com.quietgrid.shared.resources.minesweeper_hint_tile_other
import com.quietgrid.shared.resources.minesweeper_hint_title_all_mines_accounted_for
import com.quietgrid.shared.resources.minesweeper_hint_title_clue_pair
import com.quietgrid.shared.resources.minesweeper_hint_title_full_clue_resolution
import com.quietgrid.shared.resources.minesweeper_hint_title_guaranteed_safe_tile
import com.quietgrid.shared.resources.minesweeper_hint_title_mines_left
import com.quietgrid.shared.resources.minesweeper_hint_title_only_one_possible_mine
import com.quietgrid.shared.resources.minesweeper_hint_title_single_mine_logic
import com.quietgrid.shared.resources.minesweeper_mines_left_count
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource

@Composable
fun MinesweeperPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (MinesweeperResult) -> Unit,
) {
    val viewModel = appViewModel { graph ->
        MinesweeperPlayViewModel(
            graph.sessionRepository,
            graph.statsRepository,
            graph.playHistoryRepository,
            graph.badgeRepository,
            graph.appForeground,
            graph.motionSettings,
            difficulty,
            resume,
            betaGamesEnabled = { graph.settingsRepository.settings.first().betaGamesEnabled },
            startInputMode = { minesweeperInputModeOf(graph.gamePreferencesRepository.startInputMode(GameId.MINESWEEPER)) },
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session
    val haptics = rememberHapticController()
    val halloween = rememberHalloweenActive()

    val hint = viewModel.nextMoveHint
    GamePlayScaffold(
        gameId = GameId.MINESWEEPER,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        finishing = finishing,
        foldRows = session?.puzzle?.rows,
        foldCols = session?.puzzle?.cols,
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        boardAspectRatio = session?.let { minesweeperBoardAspectRatio(it.puzzle) } ?: 1f,
        hint = PlayHintAction(
            active = hint != null,
            busy = viewModel.isComputingHint,
            contentDescription = stringResource(if (hint != null) Res.string.minesweeper_hint_hide else Res.string.minesweeper_hint_show),
            onClick = { viewModel.toggleNextMoveHint() },
        ),
        hintMessage = hint?.let { current ->
            val (title, body) = resolveMinesweeperHintText(current)
            PlayHintMessage(title, body)
        },
        info = if (session == null) {
            emptyList()
        } else {
            val minesLeft = maxOf(0, session.board.mines - countFlaggedMinesweeperCells(session.board))
            listOf(InfoItem.Label(stringResource(Res.string.minesweeper_mines_left_count, minesLeft), emphasized = true))
        },
        dockHeight = ::playModeDockHeight,
        dock = { sizeClass ->
            if (session != null) {
                MinesweeperModeDock(sizeClass, viewModel.inputMode, flagModeAvailable = true, onModeChange = viewModel::selectInputMode)
            }
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = !resume) {
                if (session != null) {
                    Box(Modifier.padding(8.dp)) {
                        MinesweeperGrid(
                            board = session.board,
                            onTap = { row, col -> haptics.tapFeedback(); viewModel.onCellPress(row, col, longPress = false) },
                            onLongPress = { row, col -> haptics.tapFeedback(); viewModel.onCellPress(row, col, longPress = true) },
                            hintEvidenceCells = hint?.evidenceCells?.toSet() ?: emptySet(),
                            hintTargetCells = hint?.targetCells?.toSet() ?: emptySet(),
                            halloween = halloween,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun minesweeperCellLabel(cell: Pair<Int, Int>): String =
    stringResource(Res.string.minesweeper_hint_cell, cell.first + 1, cell.second + 1)

@Composable
private fun resolveMinesweeperHintText(hint: MinesweeperNextMoveHint): Pair<String, String> {
    if (hint is MinesweeperGuessHint) {
        return stringResource(Res.string.minesweeper_hint_guess_title) to stringResource(Res.string.minesweeper_hint_guess_body)
    }
    val pattern = hint as MinesweeperPatternHint
    val tileLabel = stringResource(if (pattern.targetCells.size == 1) Res.string.minesweeper_hint_tile_one else Res.string.minesweeper_hint_tile_other)
    val mineLabel = stringResource(if (pattern.mineCount == 1) Res.string.minesweeper_hint_mine_one else Res.string.minesweeper_hint_mine_other)
    val clueLabel = pattern.clueCell?.let { minesweeperCellLabel(it) }
    val secondaryClueLabel = pattern.secondaryClueCell?.let { minesweeperCellLabel(it) }

    val title = stringResource(
        when (pattern.pattern) {
            MinesweeperHintPattern.ONLY_ONE_POSSIBLE_MINE -> Res.string.minesweeper_hint_title_only_one_possible_mine
            MinesweeperHintPattern.GUARANTEED_SAFE_TILE -> Res.string.minesweeper_hint_title_guaranteed_safe_tile
            MinesweeperHintPattern.SINGLE_MINE_LOGIC -> Res.string.minesweeper_hint_title_single_mine_logic
            MinesweeperHintPattern.FULL_CLUE_RESOLUTION -> Res.string.minesweeper_hint_title_full_clue_resolution
            MinesweeperHintPattern.ALL_MINES_ACCOUNTED_FOR -> Res.string.minesweeper_hint_title_all_mines_accounted_for
            MinesweeperHintPattern.CLUE_PAIR -> Res.string.minesweeper_hint_title_clue_pair
            MinesweeperHintPattern.MINES_LEFT -> Res.string.minesweeper_hint_title_mines_left
        },
    )
    val body = when (pattern.pattern) {
        MinesweeperHintPattern.SINGLE_MINE_LOGIC -> stringResource(Res.string.minesweeper_hint_single_mine_logic_body, tileLabel)
        MinesweeperHintPattern.ALL_MINES_ACCOUNTED_FOR -> stringResource(
            Res.string.minesweeper_hint_all_mines_accounted_for_body, tileLabel, clueLabel ?: "", pattern.mineCount, mineLabel,
        )
        MinesweeperHintPattern.FULL_CLUE_RESOLUTION -> stringResource(Res.string.minesweeper_hint_full_clue_resolution_body, tileLabel)
        MinesweeperHintPattern.ONLY_ONE_POSSIBLE_MINE -> stringResource(
            Res.string.minesweeper_hint_only_one_possible_mine_body, tileLabel, clueLabel ?: "", secondaryClueLabel ?: "",
        )
        MinesweeperHintPattern.GUARANTEED_SAFE_TILE -> stringResource(Res.string.minesweeper_hint_guaranteed_safe_tile_body, tileLabel)
        MinesweeperHintPattern.CLUE_PAIR -> stringResource(
            Res.string.minesweeper_hint_clue_pair_body, tileLabel, clueLabel ?: "", secondaryClueLabel ?: "",
        )
        MinesweeperHintPattern.MINES_LEFT -> stringResource(Res.string.minesweeper_hint_mines_left_body, tileLabel)
    }
    return title to body
}
