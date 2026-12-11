package com.quietgrid.app.games.wordguess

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
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.wordguess.evaluateGuess
import com.quietgrid.engine.wordguess.foldWordGuessKeyboardState
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordguess_tryit_first
import com.quietgrid.shared.resources.wordguess_tryit_lost
import com.quietgrid.shared.resources.wordguess_tryit_step_fit
import com.quietgrid.shared.resources.wordguess_tryit_step_retry
import com.quietgrid.shared.resources.wordguess_tryit_target
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

const val WORD_GUESS_TRY_IT_ROWS = 4
private const val TRY_IT_RESET_MS = 1800L
private val TRY_IT_GRID_MAX_WIDTH = 220.dp
private val TRY_IT_BOARD_MAX_WIDTH = 360.dp

fun wordGuessTryItStart(target: String, first: String, locale: String): WordGuessSession = WordGuessSession(
    puzzleId = "tryit",
    locale = locale,
    difficulty = Difficulty.EASY.key,
    targetWord = target,
    wordLength = target.length,
    guesses = if (first.length == target.length) listOf(WordGuessGuessRow(first, evaluateGuess(target, first))) else emptyList(),
    status = WordGuessStatus.PLAYING,
)

fun wordGuessTryItSubmit(session: WordGuessSession, guess: String): WordGuessSession {
    val updated = (submitWordGuess(session, setOf(guess.lowercase()), guess) as? WordGuessSubmitResult.Updated)?.session ?: return session
    val outOfRows = updated.status == WordGuessStatus.PLAYING && updated.guesses.size >= WORD_GUESS_TRY_IT_ROWS
    return if (outOfRows) updated.copy(status = WordGuessStatus.LOST) else updated
}

val WordGuessTryIt = TryItExample(
    firstLineRes = Res.string.wordguess_tryit_step_fit,
    boardMaxWidth = TRY_IT_BOARD_MAX_WIDTH,
) { state -> WordGuessTryItBoard(state) }

@Composable
private fun WordGuessTryItBoard(state: TryItState) {
    val target = stringResource(Res.string.wordguess_tryit_target).lowercase()
    val first = stringResource(Res.string.wordguess_tryit_first).lowercase()
    val locale = remember { currentWordGuessLocale("") }
    val haptics = rememberHapticController()
    var session by remember(target, first) { mutableStateOf(wordGuessTryItStart(target, first, locale)) }
    var input by remember(target, first) { mutableStateOf("") }

    LaunchedEffect(session.status) {
        if (session.status == WordGuessStatus.LOST) {
            haptics.incorrectFeedback()
            state.lineRes = Res.string.wordguess_tryit_lost
            delay(TRY_IT_RESET_MS)
            session = wordGuessTryItStart(target, first, locale)
            state.lineRes = Res.string.wordguess_tryit_step_fit
        }
    }

    fun submit() {
        if (input.length != session.wordLength || session.status != WordGuessStatus.PLAYING) return
        val next = wordGuessTryItSubmit(session, input)
        input = ""
        session = next
        when (next.status) {
            WordGuessStatus.WON -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            WordGuessStatus.PLAYING -> {
                haptics.tapFeedback()
                state.lineRes = Res.string.wordguess_tryit_step_retry
            }
            WordGuessStatus.LOST -> Unit
        }
    }

    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WordGuessGrid(
            wordLength = session.wordLength,
            maxGuesses = WORD_GUESS_TRY_IT_ROWS,
            guesses = session.guesses,
            currentInput = input,
            modifier = Modifier
                .widthIn(max = TRY_IT_GRID_MAX_WIDTH)
                .fillMaxWidth()
                .aspectRatio(session.wordLength / WORD_GUESS_TRY_IT_ROWS.toFloat()),
        )
        WordGuessKeyboard(
            keyboardState = foldWordGuessKeyboardState(session.guesses.map { it.guess to it.feedback }),
            onLetter = { ch -> if (input.length < session.wordLength) input += ch },
            onBackspace = { input = input.dropLast(1) },
            onEnter = { submit() },
            locale = locale,
        )
    }
}
