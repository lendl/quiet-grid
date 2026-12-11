package com.quietgrid.app.games.themeclear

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
import com.quietgrid.engine.themeclear.ThemeClearDictionary
import com.quietgrid.engine.themeclear.ThemeClearPuzzleEntry
import com.quietgrid.engine.themeclear.ThemeClearSelectionState
import com.quietgrid.engine.themeclear.evaluateThemeClearSelection
import com.quietgrid.engine.themeclear.normalizeThemeClearWord
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.themeclear_tryit_miss
import com.quietgrid.shared.resources.themeclear_tryit_step_first
import com.quietgrid.shared.resources.themeclear_tryit_step_last
import com.quietgrid.shared.resources.themeclear_tryit_word_1
import com.quietgrid.shared.resources.themeclear_tryit_word_2
import org.jetbrains.compose.resources.stringResource

fun themeClearTryItPuzzle(bottom: String, top: String): ThemeClearPuzzleEntry {
    val first = normalizeThemeClearWord(bottom)
    val second = normalizeThemeClearWord(top)
    val cols = minOf(first.length, second.length)
    return ThemeClearPuzzleEntry(
        id = "tryit",
        difficulty = Difficulty.EASY.key,
        themeId = "tryit",
        rows = 2,
        cols = cols,
        grid = listOf(second.take(cols), first.take(cols)),
        words = listOf(first.take(cols), second.take(cols)),
    )
}

fun themeClearTryItNextWord(session: ThemeClearSession): String? {
    val found = session.foundWords.map { it.word }.toSet()
    return session.puzzle.words.firstOrNull { it !in found }
}

fun themeClearTryItTap(session: ThemeClearSession, tileId: Int, dictionary: ThemeClearDictionary): Pair<ThemeClearSession, ThemeClearSelectionState> {
    val toggled = tcToggleTile(session, tileId)
    val state = evaluateThemeClearSelection(tcSelectedWord(toggled), tcUnselectedLetters(toggled), dictionary)
    return when (state) {
        ThemeClearSelectionState.ACCEPT, ThemeClearSelectionState.PENDING -> tcAcceptSelection(toggled) to state
        ThemeClearSelectionState.NO_MATCH -> tcClearSelection(toggled) to state
        else -> toggled to state
    }
}

val ThemeClearTryIt = TryItExample(firstLineRes = Res.string.themeclear_tryit_step_first) { state -> ThemeClearTryItBoard(state) }

@Composable
private fun ThemeClearTryItBoard(state: TryItState) {
    val bottom = stringResource(Res.string.themeclear_tryit_word_1)
    val top = stringResource(Res.string.themeclear_tryit_word_2)
    val puzzle = remember(bottom, top) { themeClearTryItPuzzle(bottom, top) }
    val dictionary = remember(puzzle) { ThemeClearDictionary(puzzle.words) }
    val haptics = rememberHapticController()
    var session by remember(puzzle) { mutableStateOf(themeClearNewSession(puzzle)) }

    fun tap(tileId: Int) {
        val (next, selection) = themeClearTryItTap(session, tileId, dictionary)
        session = next
        when {
            tcIsCleared(next) -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            selection == ThemeClearSelectionState.NO_MATCH -> {
                haptics.incorrectFeedback()
                state.lineRes = Res.string.themeclear_tryit_miss
            }
            next.foundWords.isNotEmpty() && next.selection.isEmpty() -> {
                haptics.tapFeedback()
                state.lineRes = Res.string.themeclear_tryit_step_last
            }
            else -> haptics.tapFeedback()
        }
    }

    val hintWord = themeClearTryItNextWord(session)
    val hintTiles = hintWord?.let { word -> tcTilesForWord(session, word).filter { it !in session.selection } }.orEmpty()

    Box(Modifier.fillMaxWidth().aspectRatio(puzzle.cols / puzzle.rows.toFloat())) {
        ThemeClearGrid(
            session = session,
            hintTileIds = hintTiles,
            onTileTap = { tap(it) },
        )
    }
}
