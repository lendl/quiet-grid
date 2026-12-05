package com.quietgrid.app.games.matchingpairs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.engine.matchingpairs.MATCHINGPAIRS_PATTERN_SIDE
import com.quietgrid.engine.matchingpairs.MatchingPairsFace
import com.quietgrid.engine.matchingpairs.MatchingPairsMark
import com.quietgrid.engine.matchingpairs.MatchingPairsPattern
import com.quietgrid.engine.matchingpairs.MatchingPairsShape

private const val PATTERN_PADDING = 0.14f
private const val MARK_SCALE = 0.62f
private const val EMOJI_SCALE = 0.56f

private val PATTERN_COLORS = listOf(
    Color(0xFFE69F00),
    Color(0xFF56B4E9),
    Color(0xFF009E73),
    Color(0xFFD55E00),
    Color(0xFF0072B2),
    Color(0xFFCC79A7),
)
private val PENCIL_MARK = Color(0xFF333333)

data class MatchingPairsPalette(
    val back: Color,
    val backMark: Color,
    val face: Color,
    val patternColors: List<Color>,
)

private val PENCIL_PALETTE = MatchingPairsPalette(
    back = Color(0xFFCFCFCF),
    backMark = Color(0xFF8A8A8A),
    face = Color(0xFFFFFFFF),
    patternColors = List(PATTERN_COLORS.size) { PENCIL_MARK },
)

fun matchingPairsPaletteFor(scheme: ColorScheme, pencil: Boolean): MatchingPairsPalette {
    if (pencil) return PENCIL_PALETTE
    val dark = scheme.background.luminance() < 0.5f
    return MatchingPairsPalette(
        back = scheme.secondaryContainer,
        backMark = scheme.onSecondaryContainer.copy(alpha = 0.35f),
        face = if (dark) Color(0xFFEEEAF4) else scheme.surfaceContainerLowest,
        patternColors = PATTERN_COLORS,
    )
}

@Composable
fun rememberMatchingPairsPalette(): MatchingPairsPalette =
    matchingPairsPaletteFor(MaterialTheme.colorScheme, LocalIsPencilTheme.current)

@Composable
fun MatchingPairsFaceContent(face: MatchingPairsFace, palette: MatchingPairsPalette, modifier: Modifier = Modifier) {
    val icon = face.icon
    val pattern = face.pattern
    when {
        icon != null -> MatchingPairsEmoji(icon, modifier)
        pattern != null -> MatchingPairsPatternCanvas(pattern, palette, modifier)
    }
}

@Composable
private fun MatchingPairsEmoji(icon: String, modifier: Modifier) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val fontSize = with(LocalDensity.current) { (minOf(maxWidth, maxHeight) * EMOJI_SCALE).toSp() }
        BasicText(text = icon, style = TextStyle(fontSize = fontSize, lineHeight = fontSize, textAlign = TextAlign.Center))
    }
}

@Composable
private fun MatchingPairsPatternCanvas(pattern: MatchingPairsPattern, palette: MatchingPairsPalette, modifier: Modifier) {
    val color = palette.patternColors[pattern.color % palette.patternColors.size]
    Canvas(modifier.fillMaxSize()) {
        val side = minOf(size.width, size.height)
        val padding = side * PATTERN_PADDING
        val step = (side - padding * 2) / MATCHINGPAIRS_PATTERN_SIDE
        val origin = Offset((size.width - side) / 2 + padding, (size.height - side) / 2 + padding)
        pattern.marks.forEach { mark -> drawMark(mark, origin, step, color) }
    }
}

@Composable
fun MatchingPairsCardBack(palette: MatchingPairsPalette, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val half = minOf(size.width, size.height) * 0.12f
        val center = Offset(size.width / 2, size.height / 2)
        drawPath(diamondPath(center, half), palette.backMark)
    }
}

private fun DrawScope.drawMark(mark: MatchingPairsMark, origin: Offset, step: Float, color: Color) {
    val row = mark.cell / MATCHINGPAIRS_PATTERN_SIDE
    val col = mark.cell % MATCHINGPAIRS_PATTERN_SIDE
    val center = Offset(origin.x + (col + 0.5f) * step, origin.y + (row + 0.5f) * step)
    val half = step * MARK_SCALE / 2
    when (mark.shape) {
        MatchingPairsShape.DOT -> drawCircle(color, radius = half, center = center)
        MatchingPairsShape.SQUARE -> {
            val squareHalf = half * 0.88f
            drawRect(color, topLeft = Offset(center.x - squareHalf, center.y - squareHalf), size = Size(squareHalf * 2, squareHalf * 2))
        }
        MatchingPairsShape.TRIANGLE -> drawPath(
            Path().apply {
                moveTo(center.x, center.y - half)
                lineTo(center.x + half, center.y + half * 0.8f)
                lineTo(center.x - half, center.y + half * 0.8f)
                close()
            },
            color,
        )
        MatchingPairsShape.DIAMOND -> drawPath(diamondPath(center, half * 1.1f), color)
    }
}

private fun diamondPath(center: Offset, half: Float): Path = Path().apply {
    moveTo(center.x, center.y - half)
    lineTo(center.x + half, center.y)
    lineTo(center.x, center.y + half)
    lineTo(center.x - half, center.y)
    close()
}
