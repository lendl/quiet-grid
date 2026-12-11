package com.quietgrid.app.games.guessbynumbers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.games.wordguess.WordGuessKeyboard
import com.quietgrid.app.games.wordguess.currentWordGuessLocale
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.guessbynumbers_tryit_clue_1
import com.quietgrid.shared.resources.guessbynumbers_tryit_clue_2
import com.quietgrid.shared.resources.guessbynumbers_tryit_lost
import com.quietgrid.shared.resources.guessbynumbers_tryit_step_read
import com.quietgrid.shared.resources.guessbynumbers_tryit_step_retry
import com.quietgrid.shared.resources.guessbynumbers_tryit_target
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

const val GUESS_BY_NUMBERS_TRY_IT_ROWS = 4
private const val TRY_IT_RESET_MS = 1800L
private val TRY_IT_GRID_MAX_WIDTH = 260.dp
private val TRY_IT_BOARD_MAX_WIDTH = 360.dp

fun guessByNumbersTryItStart(target: String, clues: List<String>, locale: String): GuessByNumbersSession = GuessByNumbersSession(
    puzzleId = "tryit",
    locale = locale,
    difficulty = Difficulty.EASY.key,
    targetWord = target,
    wordLength = target.length,
    guesses = clues.filter { it.length == target.length }.map { clue ->
        val (matches, exact) = computeMatchesAndExact(target, clue)
        GuessByNumbersGuessRow(clue, matches, exact)
    },
    status = GuessByNumbersStatus.PLAYING,
)

fun guessByNumbersTryItSubmit(session: GuessByNumbersSession, guess: String): GuessByNumbersSession {
    val result = submitGuessByNumbersGuess(session, setOf(guess.lowercase()), guess) as? GuessByNumbersSubmitResult.Updated
    val updated = result?.session ?: return session
    val outOfRows = updated.status == GuessByNumbersStatus.PLAYING && updated.guesses.size >= GUESS_BY_NUMBERS_TRY_IT_ROWS
    return if (outOfRows) updated.copy(status = GuessByNumbersStatus.LOST) else updated
}

val GuessByNumbersTryIt = TryItExample(
    firstLineRes = Res.string.guessbynumbers_tryit_step_read,
    boardMaxWidth = TRY_IT_BOARD_MAX_WIDTH,
) { state -> GuessByNumbersTryItBoard(state) }

@Composable
private fun GuessByNumbersTryItBoard(state: TryItState) {
    val target = stringResource(Res.string.guessbynumbers_tryit_target).lowercase()
    val clues = listOf(
        stringResource(Res.string.guessbynumbers_tryit_clue_1).lowercase(),
        stringResource(Res.string.guessbynumbers_tryit_clue_2).lowercase(),
    )
    val locale = remember { currentWordGuessLocale("") }
    val haptics = rememberHapticController()
    var session by remember(target, clues) { mutableStateOf(guessByNumbersTryItStart(target, clues, locale)) }
    var input by remember(target, clues) { mutableStateOf("") }

    LaunchedEffect(session.status) {
        if (session.status == GuessByNumbersStatus.LOST) {
            haptics.incorrectFeedback()
            state.lineRes = Res.string.guessbynumbers_tryit_lost
            delay(TRY_IT_RESET_MS)
            session = guessByNumbersTryItStart(target, clues, locale)
            state.lineRes = Res.string.guessbynumbers_tryit_step_read
        }
    }

    fun submit() {
        if (input.length != session.wordLength || session.status != GuessByNumbersStatus.PLAYING) return
        val next = guessByNumbersTryItSubmit(session, input)
        input = ""
        session = next
        when (next.status) {
            GuessByNumbersStatus.WON -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            GuessByNumbersStatus.PLAYING -> {
                haptics.tapFeedback()
                state.lineRes = Res.string.guessbynumbers_tryit_step_retry
            }
            GuessByNumbersStatus.LOST -> Unit
        }
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GuessByNumbersGrid(
            wordLength = session.wordLength,
            maxGuesses = GUESS_BY_NUMBERS_TRY_IT_ROWS,
            guesses = session.guesses,
            currentInput = input,
            modifier = Modifier
                .widthIn(max = TRY_IT_GRID_MAX_WIDTH)
                .fillMaxWidth()
                .aspectRatio((session.wordLength + 2) / GUESS_BY_NUMBERS_TRY_IT_ROWS.toFloat()),
        )
        WordGuessKeyboard(
            keyboardState = emptyMap(),
            onLetter = { ch -> if (input.length < session.wordLength) input += ch },
            onBackspace = { input = input.dropLast(1) },
            onEnter = { submit() },
            locale = locale,
        )
    }
}
