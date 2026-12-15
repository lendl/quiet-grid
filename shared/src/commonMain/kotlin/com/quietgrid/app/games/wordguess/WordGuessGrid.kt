package com.quietgrid.app.games.wordguess

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.quietgrid.engine.wordguess.LetterState
import kotlinx.coroutines.delay

private const val WORD_GUESS_TILE_STAGGER_MS = 60L
private val MAX_TILE_SIZE = 48.dp
private val TILE_GAP = 6.dp
private val TILE_ICON_SIZE = 12.dp

@Composable
fun WordGuessTile(
    letter: Char?,
    state: LetterState?,
    isActiveRow: Boolean,
    animateOnReveal: Boolean,
    revealDelayMs: Long,
    tileSize: Dp = MAX_TILE_SIZE,
    letterStyle: TextStyle = MaterialTheme.typography.titleLarge,
    iconSize: Dp = TILE_ICON_SIZE,
) {
    var revealed by remember { mutableStateOf(false) }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(state) {
        when {
            state == null -> revealed = false
            !animateOnReveal -> revealed = true
            else -> {
                revealed = false
                delay(revealDelayMs)
                scale.animateTo(1.15f, animationSpec = tween(120))
                revealed = true
                scale.animateTo(1f, animationSpec = tween(120))
            }
        }
    }
    val displayState = if (revealed) state else null
    val (background, foreground) = wordGuessLetterColors(displayState)
    val icon = wordGuessLetterIcon(displayState)
    val borderWidth = if (isActiveRow) 2.dp else 1.dp
    val borderColor = if (isActiveRow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .size(tileSize)
            .graphicsLayer(scaleX = scale.value, scaleY = scale.value)
            .background(background, RoundedCornerShape(6.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (letter != null) {
            Text(
                text = letter.uppercaseChar().toString(),
                style = letterStyle,
                fontWeight = FontWeight.Bold,
                color = foreground,
            )
        }
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = foreground,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(iconSize / 6)
                    .size(iconSize),
            )
        }
    }
}

@Composable
fun WordGuessGrid(
    wordLength: Int,
    maxGuesses: Int,
    guesses: List<WordGuessGuessRow>,
    currentInput: String,
    modifier: Modifier = Modifier,
) {
    val initialGuessCount = remember { guesses.size }
    BoxWithConstraints(modifier) {
        val widthPerTile = (maxWidth - TILE_GAP * (wordLength - 1)) / wordLength
        val heightPerTile = (maxHeight - TILE_GAP * (maxGuesses - 1)) / maxGuesses
        val tileSize = min(MAX_TILE_SIZE, min(widthPerTile, heightPerTile))
        Column(verticalArrangement = Arrangement.spacedBy(TILE_GAP)) {
            for (rowIndex in 0 until maxGuesses) {
                val submitted = guesses.getOrNull(rowIndex)
                val isCurrentRow = submitted == null && rowIndex == guesses.size
                val animateRow = rowIndex >= initialGuessCount
                Row(horizontalArrangement = Arrangement.spacedBy(TILE_GAP)) {
                    for (colIndex in 0 until wordLength) {
                        val letter = when {
                            submitted != null -> submitted.guess.getOrNull(colIndex)
                            isCurrentRow -> currentInput.getOrNull(colIndex)
                            else -> null
                        }
                        val state = submitted?.feedback?.getOrNull(colIndex)
                        WordGuessTile(
                            letter = letter,
                            state = state,
                            isActiveRow = isCurrentRow,
                            animateOnReveal = animateRow,
                            revealDelayMs = colIndex * WORD_GUESS_TILE_STAGGER_MS,
                            tileSize = tileSize,
                        )
                    }
                }
            }
        }
    }
}
