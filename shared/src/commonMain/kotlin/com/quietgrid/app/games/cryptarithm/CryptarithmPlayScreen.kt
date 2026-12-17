package com.quietgrid.app.games.cryptarithm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.session.FinishKind
import com.quietgrid.app.ui.components.CollectPuzzleResult
import com.quietgrid.app.ui.components.PuzzleBoardContainer
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.app.ui.play.GamePlayScaffold
import com.quietgrid.app.ui.play.InfoItem
import com.quietgrid.app.ui.play.LocalGamePlayPreferences
import com.quietgrid.app.ui.play.PlayHintAction
import com.quietgrid.app.ui.play.PlayHintMessage
import com.quietgrid.app.ui.play.PlayTimer
import com.quietgrid.engine.cryptarithm.CryptarithmHint
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.cryptarithm_hint_content_description
import com.quietgrid.shared.resources.cryptarithm_letters_filled
import com.quietgrid.shared.resources.cryptarithm_many_answers
import com.quietgrid.shared.resources.cryptarithm_notice_not_true
import com.quietgrid.shared.resources.cryptarithm_notice_not_true_body
import org.jetbrains.compose.resources.stringResource

data class CryptarithmPlayUiState(
    val session: CryptarithmSession?,
    val difficulty: Difficulty,
    val elapsedSeconds: Int,
    val grid: CryptarithmGlyphGrid?,
    val lineEvents: List<CryptarithmLineEvent>,
    val flash: CryptarithmFlash?,
    val hintCopy: CryptarithmHintCopy?,
    val highlight: CryptarithmHighlight?,
    val notice: Boolean,
    val finishing: FinishKind?,
    val inJourney: Boolean,
    val resume: Boolean,
    val hintBusy: Boolean = false,
    val restarting: Boolean = false,
)

class CryptarithmPlayActions(
    val onBack: () -> Unit,
    val onEndPuzzle: () -> Unit,
    val onRestart: () -> Unit,
    val onLetter: (Char) -> Unit,
    val onDigit: (Int) -> Unit,
    val onToggleNotes: () -> Unit,
    val onClear: () -> Unit,
    val onUndo: () -> Unit,
    val onHint: () -> Unit,
    val onDismissHint: () -> Unit,
)

@Composable
private fun resolveCryptarithmHint(copy: CryptarithmHintCopy): PlayHintMessage =
    PlayHintMessage(stringResource(copy.titleRes), stringResource(copy.bodyRes, *copy.args.toTypedArray()))

@Composable
fun CryptarithmPlayContent(state: CryptarithmPlayUiState, actions: CryptarithmPlayActions) {
    val session = state.session
    val grid = state.grid
    val letterCount = session?.puzzle?.letters?.size ?: 0
    val info = if (session == null) {
        emptyList()
    } else {
        listOfNotNull(
            InfoItem.Label(stringResource(Res.string.cryptarithm_letters_filled, cryptarithmFilledCount(session), letterCount)),
            InfoItem.Label(stringResource(Res.string.cryptarithm_many_answers)).takeIf { session.entry.manyAnswers },
        )
    }
    GamePlayScaffold(
        gameId = GameId.CRYPTARITHM,
        timer = PlayTimer.Elapsed(state.elapsedSeconds),
        onBack = actions.onBack,
        onEndPuzzle = actions.onEndPuzzle,
        onRestartPuzzle = if (state.inJourney) actions.onRestart else null,
        restarting = state.restarting,
        finishing = state.finishing,
        foldRows = grid?.rows,
        foldCols = grid?.columns,
        difficulty = state.difficulty,
        hint = PlayHintAction(
            active = state.hintCopy != null,
            busy = state.hintBusy,
            contentDescription = stringResource(Res.string.cryptarithm_hint_content_description),
            onClick = if (state.hintCopy != null) actions.onDismissHint else actions.onHint,
        ),
        hintMessage = state.hintCopy?.let { resolveCryptarithmHint(it) },
        notice = if (state.notice) {
            PlayHintMessage(stringResource(Res.string.cryptarithm_notice_not_true), stringResource(Res.string.cryptarithm_notice_not_true_body))
        } else {
            null
        },
        noticesEnabled = true,
        info = info,
        boardAspectRatio = grid?.takeIf { it.rows > 0 }?.let { it.columns.toFloat() / it.rows } ?: 1f,
        rulesContent = CryptarithmQuickStart,
        wideDock = true,
        dockHeight = { cryptarithmDockHeight(it, letterCount) },
        dock = { sizeClass ->
            if (session != null) {
                CryptarithmDock(
                    sizeClass,
                    cryptarithmDockModel(session, actions.onLetter, actions.onDigit, actions.onToggleNotes, actions.onClear, actions.onUndo),
                )
            }
        },
        board = {
            PuzzleBoardContainer(visible = session != null, playFresh = !state.resume, showFrame = false, zoomable = true) {
                if (session != null && grid != null) {
                    CryptarithmBoard(
                        grid = grid,
                        digits = session.digits,
                        selected = session.selected,
                        highlight = state.highlight,
                        lineEvents = state.lineEvents,
                        flash = state.flash,
                        onLetter = actions.onLetter,
                    )
                }
            }
        },
    )
}

@Composable
fun CryptarithmPlayScreen(
    difficulty: Difficulty,
    resume: Boolean,
    onBack: () -> Unit,
    onFinished: (CryptarithmResult) -> Unit,
    journey: JourneyRequest? = null,
    onRestarted: () -> Unit = {},
) {
    val viewModel = appViewModel { graph ->
        CryptarithmPlayViewModel(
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
    val showMistakes = LocalGamePlayPreferences.current.showMistakes
    SideEffect { viewModel.showMistakes = showMistakes }

    val haptics = rememberHapticController()
    val lineEvents = viewModel.lineEvents
    var seenEvent by remember { mutableIntStateOf(lineEvents.maxOfOrNull { it.id } ?: 0) }
    LaunchedEffect(lineEvents) {
        val fresh = lineEvents.filter { it.id > seenEvent }
        seenEvent = maxOf(seenEvent, lineEvents.maxOfOrNull { it.id } ?: 0)
        if (fresh.any { !it.correct }) haptics.incorrectFeedback()
    }

    val session = viewModel.session
    val hint: CryptarithmHint? = viewModel.hint
    val grid = remember(session?.entry) { session?.entry?.let(::cryptarithmGlyphGrid) }
    CryptarithmPlayContent(
        state = CryptarithmPlayUiState(
            session = session,
            difficulty = session?.let { Difficulty.fromKey(it.entry.difficulty) } ?: difficulty,
            elapsedSeconds = viewModel.elapsedSeconds.toInt(),
            grid = grid,
            lineEvents = lineEvents,
            flash = viewModel.flash,
            hintCopy = if (hint != null && session != null) cryptarithmHintMessage(hint, session.entry) else null,
            highlight = hint?.let(::cryptarithmHintHighlight),
            notice = viewModel.notice,
            finishing = finishing,
            inJourney = viewModel.inJourney,
            resume = resume,
            hintBusy = viewModel.isComputingHint,
            restarting = viewModel.restarting,
        ),
        actions = CryptarithmPlayActions(
            onBack = onBack,
            onEndPuzzle = viewModel::endPuzzle,
            onRestart = viewModel::restartPuzzle,
            onLetter = viewModel::onLetter,
            onDigit = viewModel::onDigit,
            onToggleNotes = viewModel::onToggleNotes,
            onClear = viewModel::onClear,
            onUndo = viewModel::onUndo,
            onHint = viewModel::onHint,
            onDismissHint = viewModel::onDismissHint,
        ),
    )
}
