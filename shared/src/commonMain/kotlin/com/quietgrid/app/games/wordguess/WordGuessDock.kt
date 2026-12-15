package com.quietgrid.app.games.wordguess

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.components.FeedbackText
import com.quietgrid.app.ui.play.PlaySizeClass
import com.quietgrid.engine.wordguess.LetterState
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.wordguess_invalid_word_message
import com.quietgrid.shared.resources.wordguess_reveal_word_label
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val MESSAGE_LINE_HEIGHT = 28.dp
private val KEYBOARD_HEIGHT = 164.dp
private val QUICK_RULE_TILE_SIZE = 18.dp
private val QUICK_RULE_ICON_SIZE = 6.dp
private val QUICK_RULE_LETTER_SIZE = 10.sp

@Suppress("UNUSED_PARAMETER")
fun wordGuessDockHeight(sizeClass: PlaySizeClass): Dp = MESSAGE_LINE_HEIGHT + KEYBOARD_HEIGHT

@Composable
fun WordGuessDock(
    revealedWord: String?,
    invalidFlash: Boolean,
    keyboard: (@Composable () -> Unit)?,
    invalidMessageRes: StringResource = Res.string.wordguess_invalid_word_message,
) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(MESSAGE_LINE_HEIGHT), contentAlignment = Alignment.Center) {
            when {
                revealedWord != null -> Text(
                    "${stringResource(Res.string.wordguess_reveal_word_label)}: ${revealedWord.uppercase()}",
                    style = MaterialTheme.typography.titleMedium,
                )
                invalidFlash -> FeedbackText(
                    text = stringResource(invalidMessageRes),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.error),
                    isCorrect = false,
                    isIncorrect = true,
                )
            }
        }
        keyboard?.invoke()
    }
}

@Composable
fun WordGuessQuickRulePicture(word: String, highlightIndex: Int, highlightState: LetterState) =
    WordGuessMiniRow(word, word.indices.map { index -> if (index == highlightIndex) highlightState else null }, isActiveRow = false)

@Composable
fun WordGuessTypedRowPicture(word: String) = WordGuessMiniRow(word, word.map { null }, isActiveRow = true)

@Composable
fun WordGuessScoredRowPicture(word: String, states: List<LetterState>) = WordGuessMiniRow(word, states, isActiveRow = false)

@Composable
private fun WordGuessMiniRow(word: String, states: List<LetterState?>, isActiveRow: Boolean) {
    val letterStyle = MaterialTheme.typography.titleLarge.copy(fontSize = QUICK_RULE_LETTER_SIZE, lineHeight = QUICK_RULE_LETTER_SIZE)
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        word.forEachIndexed { index, letter ->
            WordGuessTile(
                letter = letter,
                state = states[index],
                isActiveRow = isActiveRow,
                animateOnReveal = false,
                revealDelayMs = 0L,
                tileSize = QUICK_RULE_TILE_SIZE,
                letterStyle = letterStyle,
                iconSize = QUICK_RULE_ICON_SIZE,
            )
        }
    }
}
