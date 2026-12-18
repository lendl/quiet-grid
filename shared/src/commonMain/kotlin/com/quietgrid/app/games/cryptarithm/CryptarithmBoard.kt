package com.quietgrid.app.games.cryptarithm

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.LocalReduceMotion
import kotlinx.coroutines.launch

private const val SHAKE_MS = 300
private const val SETTLE_MS = 260
private const val FLASH_MS = 320
private const val GLYPH_TEXT_SCALE = 0.8f
private const val SUPERSCRIPT_SCALE = 0.6f
private const val BAR_THICKNESS = 0.09f

private class CryptarithmBoardMotion {
    val shake = mutableStateMapOf<Int, Float>()
    val settle = mutableStateMapOf<Int, Float>()
    var flashLetter: Char? = null
    var flashAlpha by mutableFloatStateOf(0f)
}

@Composable
private fun rememberCryptarithmBoardMotion(
    lineEvents: List<CryptarithmLineEvent>,
    flash: CryptarithmFlash?,
): CryptarithmBoardMotion {
    val motion = remember { CryptarithmBoardMotion() }
    val reduceMotion = LocalReduceMotion.current
    var seenLine by remember { mutableIntStateOf(lineEvents.maxOfOrNull { it.id } ?: 0) }
    var seenFlash by remember { mutableIntStateOf(flash?.id ?: 0) }
    LaunchedEffect(lineEvents) {
        val fresh = lineEvents.filter { it.id > seenLine }
        seenLine = maxOf(seenLine, lineEvents.maxOfOrNull { it.id } ?: 0)
        if (reduceMotion) return@LaunchedEffect
        fresh.forEach { event ->
            launch {
                if (event.correct) {
                    animate(1.08f, 1f, animationSpec = tween(SETTLE_MS, easing = FastOutSlowInEasing)) { value, _ ->
                        motion.settle[event.equationIndex] = value
                    }
                    motion.settle.remove(event.equationIndex)
                } else {
                    animate(
                        0f,
                        0f,
                        animationSpec = keyframes {
                            durationMillis = SHAKE_MS
                            -0.14f at 50
                            0.14f at 110
                            -0.09f at 170
                            0.09f at 230
                        },
                    ) { value, _ -> motion.shake[event.equationIndex] = value }
                    motion.shake.remove(event.equationIndex)
                }
            }
        }
    }
    LaunchedEffect(flash) {
        val current = flash ?: return@LaunchedEffect
        if (current.id <= seenFlash) return@LaunchedEffect
        seenFlash = current.id
        if (reduceMotion) return@LaunchedEffect
        motion.flashLetter = current.letter
        animate(0.55f, 0f, animationSpec = tween(FLASH_MS)) { value, _ -> motion.flashAlpha = value }
        motion.flashLetter = null
    }
    return motion
}

private fun CryptarithmGlyph.equationIndices(): List<Int> = listOfNotNull(equationIndex, crossEquationIndex)

@Composable
fun CryptarithmBoard(
    grid: CryptarithmGlyphGrid,
    digits: Map<Char, Int>,
    selected: Char?,
    highlight: CryptarithmHighlight?,
    lineEvents: List<CryptarithmLineEvent>,
    flash: CryptarithmFlash?,
    onLetter: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = rememberCryptarithmBoardMotion(lineEvents, flash)
    val currentOnLetter by rememberUpdatedState(onLetter)
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val glyph: Dp = cryptarithmGlyphSize(grid, maxWidth.value, maxHeight.value).dp
        val density = LocalDensity.current
        val textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        val fontSize = with(density) { (glyph * GLYPH_TEXT_SCALE).toSp() }
        Box(Modifier.size(glyph * grid.columns, glyph * grid.rows)) {
            Canvas(Modifier.fillMaxSize()) {
                val cell = glyph.toPx()
                val stroke = cell * BAR_THICKNESS
                grid.bars.forEach { bar ->
                    val y = if (bar.over) bar.row * cell + cell * 0.12f else (bar.row + 1) * cell
                    val shift = (motion.shake[bar.equationIndex] ?: 0f) * cell
                    drawLine(
                        color = colors.onSurface,
                        start = Offset(bar.fromCol * cell + shift, y),
                        end = Offset((bar.toCol + 1) * cell + shift, y),
                        strokeWidth = stroke,
                    )
                }
            }
            grid.glyphs.forEach { item ->
                val letter = item.kind == CryptarithmGlyphKind.LETTER
                val digit = if (letter) digits[item.char] else null
                val shake = item.equationIndices().firstNotNullOfOrNull { motion.shake[it] } ?: 0f
                val settle = item.equationIndices().firstNotNullOfOrNull { motion.settle[it] } ?: 1f
                val inHint = highlight != null && (item.char in highlight.letters && letter || item.equationIndices().any { it in highlight.equations })
                val background = when {
                    letter && item.char == selected -> colors.primaryContainer
                    inHint -> colors.tertiaryContainer.copy(alpha = 0.7f)
                    else -> null
                }
                val flashTint = if (letter && item.char == motion.flashLetter) motion.flashAlpha else 0f
                Box(
                    modifier = Modifier
                        .offset(glyph * item.col, glyph * item.row)
                        .size(glyph)
                        .graphicsLayer {
                            translationX = shake * glyph.toPx()
                            scaleX = settle
                            scaleY = settle
                        }
                        .padding(glyph * 0.04f)
                        .then(background?.let { Modifier.background(it, RoundedCornerShape(glyph * 0.18f)) } ?: Modifier)
                        .then(
                            if (flashTint > 0f) Modifier.background(colors.primary.copy(alpha = flashTint), RoundedCornerShape(glyph * 0.18f)) else Modifier,
                        )
                        .then(
                            if (letter) {
                                Modifier.clickable(
                                    interactionSource = null,
                                    indication = null,
                                    role = Role.Button,
                                ) { currentOnLetter(item.char) }
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = if (item.superscript) Alignment.TopCenter else Alignment.Center,
                ) {
                    Text(
                        text = digit?.toString() ?: item.char.toString(),
                        style = textStyle,
                        fontSize = if (item.superscript) fontSize * SUPERSCRIPT_SCALE else fontSize,
                        lineHeight = fontSize,
                        color = if (digit != null) colors.primary else colors.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
