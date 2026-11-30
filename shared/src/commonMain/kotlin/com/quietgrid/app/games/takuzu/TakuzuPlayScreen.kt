package com.quietgrid.app.games.takuzu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.takuzu_hint_avoid_trios_body
import com.quietgrid.shared.resources.takuzu_hint_complete_lines_body
import com.quietgrid.shared.resources.takuzu_hint_digit_plural_suffix
import com.quietgrid.shared.resources.takuzu_hint_eliminate_filled_lines_body
import com.quietgrid.shared.resources.takuzu_hint_find_pairs_body
import com.quietgrid.shared.resources.takuzu_hint_hide
import com.quietgrid.shared.resources.takuzu_hint_kind_column
import com.quietgrid.shared.resources.takuzu_hint_kind_columns
import com.quietgrid.shared.resources.takuzu_hint_kind_row
import com.quietgrid.shared.resources.takuzu_hint_kind_rows
import com.quietgrid.shared.resources.takuzu_hint_line_column
import com.quietgrid.shared.resources.takuzu_hint_line_row
import com.quietgrid.shared.resources.takuzu_hint_paused_body
import com.quietgrid.shared.resources.takuzu_hint_paused_title
import com.quietgrid.shared.resources.takuzu_hint_repair_avoid_trios_body
import com.quietgrid.shared.resources.takuzu_hint_repair_complete_lines_body
import com.quietgrid.shared.resources.takuzu_hint_repair_eliminate_filled_lines_body
import com.quietgrid.shared.resources.takuzu_hint_repair_title
import com.quietgrid.shared.resources.takuzu_hint_reveal_body
import com.quietgrid.shared.resources.takuzu_hint_reveal_title
import com.quietgrid.shared.resources.takuzu_hint_show
import com.quietgrid.shared.resources.takuzu_rule_1_title
import com.quietgrid.shared.resources.takuzu_rule_2_title
import com.quietgrid.shared.resources.takuzu_rule_3_title
import kotlinx.datetime.LocalDate
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.LocalGamePlayPreferences
import com.quietgrid.app.ui.play.PlayHintAction
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.app.ui.play.PlayTimer
import org.jetbrains.compose.resources.stringResource

@Composable
fun TakuzuPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    dailyDate: LocalDate? = null,
    onBack: () -> Unit,
    onFinished: (TakuzuResult) -> Unit,
    journey: JourneyRequest? = null,
    onRestarted: () -> Unit = {},
) {
    val viewModel = appViewModel { graph ->
        TakuzuPlayViewModel(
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
            dailyDate,
            journey,
        )
    }
    CollectPuzzleResult(viewModel.result, onFinished)
    CollectPuzzleResult(viewModel.restarts) { onRestarted() }
    val finishing by viewModel.finishing.collectAsStateWithLifecycle()

    val session = viewModel.session

    val haptics = rememberHapticController()
    val showMistakes = LocalGamePlayPreferences.current.showMistakes
    SideEffect { viewModel.showMistakes = showMistakes }
    var flashTrigger by remember { mutableStateOf(0) }
    LaunchedEffect(viewModel.feedbackEvent) {
        val event = viewModel.feedbackEvent
        if (event != null) {
            if (event.incorrect) {
                haptics.incorrectFeedback()
                flashTrigger++
            } else if (event.correct) {
                haptics.correctFeedback()
            }
        }
    }

    val hint = viewModel.nextMoveHint
    GamePlayScaffold(
        gameId = GameId.TAKUZU,
        timer = PlayTimer.Elapsed(viewModel.elapsedSeconds.toInt()),
        onBack = onBack,
        onEndPuzzle = { viewModel.endPuzzle() },
        onRestartPuzzle = if (journey != null) viewModel::restartPuzzle else null,
        restarting = viewModel.restarting,
        finishing = finishing,
        foldRows = session?.puzzle?.size,
        foldCols = session?.puzzle?.size,
        difficulty = session?.let { Difficulty.fromKey(it.puzzle.difficulty) },
        hint = PlayHintAction(
            active = hint != null,
            busy = viewModel.isComputingHint,
            contentDescription = stringResource(if (hint != null) Res.string.takuzu_hint_hide else Res.string.takuzu_hint_show),
            onClick = { viewModel.toggleNextMoveHint() },
        ),
        hintMessage = hint?.let { current ->
            val (title, body) = resolveTakuzuHintText(current)
            PlayHintMessage(title, body)
        },
        board = {
            PuzzleBoardContainer(
                visible = session != null,
                playFresh = !resume,
                flashTrigger = flashTrigger,
            ) {
                if (session != null) {
                    Box(Modifier.padding(12.dp)) {
                        TakuzuBoard(
                            board = session.board,
                            isGiven = session.isGiven,
                            finishedCells = session.finishedCells,
                            feedbackCorrectRows = viewModel.feedbackCorrectRows,
                            feedbackCorrectCols = viewModel.feedbackCorrectCols,
                            feedbackIncorrectRows = viewModel.feedbackIncorrectRows,
                            feedbackIncorrectCols = viewModel.feedbackIncorrectCols,
                            size = session.puzzle.size,
                            onCellPress = viewModel::onCellPress,
                            hintEvidenceCells = hint?.evidenceCells?.toSet() ?: emptySet(),
                            hintTargetCells = hint?.targetCells?.associate { (r, c, v) -> (r to c) to v } ?: emptyMap(),
                            hintHighlightRows = hint?.highlightRows?.toSet() ?: emptySet(),
                            hintHighlightCols = hint?.highlightCols?.toSet() ?: emptySet(),
                        )
                    }
                }
            }
        },
    )
}

@Composable
fun lineLabel(kind: TakuzuLineKind, index: Int): String = stringResource(
    if (kind == TakuzuLineKind.ROW) Res.string.takuzu_hint_line_row else Res.string.takuzu_hint_line_column,
    index + 1,
)

@Composable
fun lineKindWord(kind: TakuzuLineKind, plural: Boolean): String = stringResource(
    when {
        kind == TakuzuLineKind.ROW && !plural -> Res.string.takuzu_hint_kind_row
        kind == TakuzuLineKind.ROW && plural -> Res.string.takuzu_hint_kind_rows
        kind == TakuzuLineKind.COLUMN && !plural -> Res.string.takuzu_hint_kind_column
        else -> Res.string.takuzu_hint_kind_columns
    },
)

@Composable
fun resolveTakuzuHintText(hint: TakuzuNextMoveHint): Pair<String, String> = when (hint) {
    is TakuzuNextMoveHint.Paused -> stringResource(Res.string.takuzu_hint_paused_title) to stringResource(Res.string.takuzu_hint_paused_body)

    is TakuzuNextMoveHint.FindPairs -> {
        val label = lineLabel(hint.lineKind, hint.lineIndex)
        stringResource(Res.string.takuzu_rule_1_title) to
            stringResource(Res.string.takuzu_hint_find_pairs_body, hint.targetValue, hint.repeatedValue, label)
    }

    is TakuzuNextMoveHint.AvoidTrios -> {
        val label = lineLabel(hint.lineKind, hint.lineIndex)
        stringResource(Res.string.takuzu_rule_1_title) to
            stringResource(Res.string.takuzu_hint_avoid_trios_body, hint.targetValue, label, hint.repeatedValue)
    }

    is TakuzuNextMoveHint.CompleteLines -> {
        val label = lineLabel(hint.lineKind, hint.lineIndex)
        val suffix = if (hint.filledCount == 1) "" else stringResource(Res.string.takuzu_hint_digit_plural_suffix)
        stringResource(Res.string.takuzu_rule_2_title) to
            stringResource(Res.string.takuzu_hint_complete_lines_body, hint.targetValue, label, hint.filledCount, hint.filledValue, suffix)
    }

    is TakuzuNextMoveHint.EliminateFilledLines -> {
        val label = lineLabel(hint.lineKind, hint.lineIndex)
        val matchingLabel = lineLabel(hint.lineKind, hint.matchingLineIndex)
        val kindWord = lineKindWord(hint.lineKind, plural = false)
        stringResource(Res.string.takuzu_rule_3_title) to
            stringResource(Res.string.takuzu_hint_eliminate_filled_lines_body, hint.targetValue, label, matchingLabel, kindWord)
    }

    is TakuzuNextMoveHint.AvoidTriosRepair -> {
        val label = lineLabel(hint.lineKind, hint.lineIndex)
        stringResource(Res.string.takuzu_hint_repair_title, stringResource(Res.string.takuzu_rule_1_title)) to
            stringResource(Res.string.takuzu_hint_repair_avoid_trios_body, label, hint.repeatedValue)
    }

    is TakuzuNextMoveHint.CompleteLinesRepair -> {
        val label = lineLabel(hint.lineKind, hint.lineIndex)
        val suffix = if (hint.filledCount == 1) "" else stringResource(Res.string.takuzu_hint_digit_plural_suffix)
        stringResource(Res.string.takuzu_hint_repair_title, stringResource(Res.string.takuzu_rule_2_title)) to
            stringResource(Res.string.takuzu_hint_repair_complete_lines_body, label, hint.filledCount, hint.filledValue, suffix, hint.limit)
    }

    is TakuzuNextMoveHint.EliminateFilledLinesRepair -> {
        val firstLabel = lineLabel(hint.lineKind, hint.firstLineIndex)
        val secondLabel = lineLabel(hint.lineKind, hint.secondLineIndex)
        val kindWord = lineKindWord(hint.lineKind, plural = true)
        stringResource(Res.string.takuzu_hint_repair_title, stringResource(Res.string.takuzu_rule_3_title)) to
            stringResource(Res.string.takuzu_hint_repair_eliminate_filled_lines_body, kindWord, firstLabel, secondLabel)
    }

    is TakuzuNextMoveHint.RevealFromSolution ->
        stringResource(Res.string.takuzu_hint_reveal_title) to stringResource(Res.string.takuzu_hint_reveal_body, hint.value)
}
