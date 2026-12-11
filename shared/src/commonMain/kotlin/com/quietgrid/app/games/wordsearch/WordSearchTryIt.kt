package com.quietgrid.app.games.wordsearch

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.wordsearch.WSCellRef
import com.quietgrid.engine.wordsearch.WSHiddenWord
import com.quietgrid.engine.wordsearch.WSWordEntry
import com.quietgrid.engine.wordsearch.WordSearchPuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordsearch_tryit_hidden
import com.quietgrid.shared.resources.wordsearch_tryit_step_first
import com.quietgrid.shared.resources.wordsearch_tryit_step_hidden
import com.quietgrid.shared.resources.wordsearch_tryit_step_second
import com.quietgrid.shared.resources.wordsearch_tryit_word_1
import com.quietgrid.shared.resources.wordsearch_tryit_word_2
import org.jetbrains.compose.resources.stringResource

enum class WordSearchTryItStep { FIRST, SECOND, HIDDEN }

private const val TRY_IT_FIRST_ID = "first"
private const val TRY_IT_SECOND_ID = "second"

private fun rowCells(row: Int, length: Int): List<WSCellRef> = List(length) { WSCellRef(row, it) }

private fun letters(word: String): List<String> = word.map { it.toString() }

fun wordSearchTryItPuzzle(first: String, hidden: String, second: String): WordSearchPuzzleEntry {
    val cols = maxOf(first.length, hidden.length, second.length)
    return WordSearchPuzzleEntry(
        id = "tryit",
        difficulty = Difficulty.EASY.key,
        rows = 3,
        cols = cols,
        themeId = "tryit",
        grid = listOf(first, hidden, second).map { letters(it) + List(cols - it.length) { "" } },
        words = listOf(
            WSWordEntry(TRY_IT_FIRST_ID, first, rowCells(0, first.length)),
            WSWordEntry(TRY_IT_SECOND_ID, second, rowCells(2, second.length)),
        ),
        hiddenWord = WSHiddenWord(hidden, clue = "", positions = rowCells(1, hidden.length)),
    )
}

fun wordSearchTryItSession(puzzle: WordSearchPuzzleEntry): WordSearchSession = WordSearchSession(
    puzzle = puzzle,
    foundWordIds = emptyList(),
    tempSelection = null,
    hiddenWordMode = false,
    hiddenWordProgress = emptyList(),
    hiddenWordSolved = false,
    accuracyDrops = 0,
)

fun wordSearchTryItCurrentStep(session: WordSearchSession): WordSearchTryItStep? = when {
    session.hiddenWordSolved -> null
    TRY_IT_FIRST_ID !in session.foundWordIds -> WordSearchTryItStep.FIRST
    TRY_IT_SECOND_ID !in session.foundWordIds -> WordSearchTryItStep.SECOND
    else -> WordSearchTryItStep.HIDDEN
}

fun wordSearchTryItTargets(session: WordSearchSession): List<WSCellRef> = when (wordSearchTryItCurrentStep(session)) {
    WordSearchTryItStep.FIRST -> session.puzzle.words.first { it.id == TRY_IT_FIRST_ID }.positions
    WordSearchTryItStep.SECOND -> session.puzzle.words.first { it.id == TRY_IT_SECOND_ID }.positions
    WordSearchTryItStep.HIDDEN -> listOfNotNull(session.puzzle.hiddenWord.positions.getOrNull(session.hiddenWordProgress.size))
    null -> emptyList()
}

private fun WordSearchTryItStep.lineRes() = when (this) {
    WordSearchTryItStep.FIRST -> Res.string.wordsearch_tryit_step_first
    WordSearchTryItStep.SECOND -> Res.string.wordsearch_tryit_step_second
    WordSearchTryItStep.HIDDEN -> Res.string.wordsearch_tryit_step_hidden
}

val WordSearchTryIt = TryItExample(firstLineRes = Res.string.wordsearch_tryit_step_first) { state -> WordSearchTryItBoard(state) }

@Composable
private fun WordSearchTryItBoard(state: TryItState) {
    val first = stringResource(Res.string.wordsearch_tryit_word_1).uppercase()
    val hidden = stringResource(Res.string.wordsearch_tryit_hidden).uppercase()
    val second = stringResource(Res.string.wordsearch_tryit_word_2).uppercase()
    val puzzle = remember(first, hidden, second) { wordSearchTryItPuzzle(first, hidden, second) }
    val haptics = rememberHapticController()
    var session by remember(puzzle) { mutableStateOf(wordSearchTryItSession(puzzle)) }

    fun advance(next: WordSearchSession) {
        session = next
        val step = wordSearchTryItCurrentStep(next)
        if (step == null) {
            haptics.correctFeedback()
            state.markSolved()
            return
        }
        haptics.tapFeedback()
        state.lineRes = step.lineRes()
    }

    fun hiddenTap(row: Int, col: Int) {
        val current = session
        val next = wsInputHiddenWordCell(current, WSCellRef(row, col))
        if (next == null || next.hiddenWordProgress.size < current.hiddenWordProgress.size) {
            haptics.incorrectFeedback()
            if (next != null) session = next
            return
        }
        advance(next)
    }

    Box(Modifier.fillMaxWidth().aspectRatio(puzzle.cols / puzzle.rows.toFloat())) {
        WordSearchGrid(
            puzzle = puzzle,
            foundWordIds = session.foundWordIds,
            tempSelection = session.tempSelection,
            hiddenWordMode = session.hiddenWordMode,
            hiddenWordProgress = session.hiddenWordProgress,
            onCellTap = { row, col -> if (session.hiddenWordMode) hiddenTap(row, col) },
            onCellDragStart = { row, col ->
                if (!session.hiddenWordMode) wsBeginSelection(session, WSCellRef(row, col))?.let { session = it }
            },
            onCellDragMove = { row, col ->
                if (!session.hiddenWordMode) wsUpdateSelection(session, WSCellRef(row, col))?.let { session = it }
            },
            onCellDragEnd = {
                val before = session.foundWordIds.size
                val next = wsCommitSelection(session)
                if (next != null) {
                    if (next.foundWordIds.size > before) advance(next) else session = next
                }
            },
            onHiddenWordTap = { row, col -> hiddenTap(row, col) },
            nextMoveTargetCells = wordSearchTryItTargets(session),
        )
    }
}
