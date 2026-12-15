package com.quietgrid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import kotlin.math.roundToInt

const val HINT_GHOST_ALPHA = 0.5f

enum class HintSpotlightTone { FOCUS, CONTEXT, DIMMED }

fun hintSpotlightTone(cell: Pair<Int, Int>, focusCells: Set<Pair<Int, Int>>, contextCells: Set<Pair<Int, Int>>): HintSpotlightTone = when (cell) {
    in focusCells -> HintSpotlightTone.FOCUS
    in contextCells -> HintSpotlightTone.CONTEXT
    else -> HintSpotlightTone.DIMMED
}

data class HintSpotlightColors(val scrim: Color, val contextAlpha: Float, val dimmedAlpha: Float)

@Composable
fun hintSpotlightColors(): HintSpotlightColors =
    if (LocalIsPencilTheme.current) {
        HintSpotlightColors(MaterialTheme.colorScheme.onSurface, contextAlpha = 0.08f, dimmedAlpha = 0.18f)
    } else {
        HintSpotlightColors(MaterialTheme.colorScheme.surface, contextAlpha = 0.35f, dimmedAlpha = 0.65f)
    }

fun DrawScope.drawHintSpotlight(
    gridSize: Int,
    cellSizePx: Float,
    colors: HintSpotlightColors,
    toneOf: (Pair<Int, Int>) -> HintSpotlightTone,
) {
    for (row in 0 until gridSize) {
        for (col in 0 until gridSize) {
            val alpha = when (toneOf(row to col)) {
                HintSpotlightTone.FOCUS -> continue
                HintSpotlightTone.CONTEXT -> colors.contextAlpha
                HintSpotlightTone.DIMMED -> colors.dimmedAlpha
            }
            val left = (cellSizePx * col).roundToInt().toFloat()
            val top = (cellSizePx * row).roundToInt().toFloat()
            val right = (cellSizePx * (col + 1)).roundToInt().toFloat()
            val bottom = (cellSizePx * (row + 1)).roundToInt().toFloat()
            drawRect(colors.scrim.copy(alpha = alpha), Offset(left, top), Size(right - left, bottom - top))
        }
    }
}

@Composable
fun HintGhostOrderBadge(number: Int, cellSize: Dp, modifier: Modifier = Modifier) {
    val badgeSize = cellSize * 0.34f
    val fontSize = with(LocalDensity.current) { (badgeSize * 0.62f).toSp() }
    Box(
        modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            number.toString(),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            lineHeight = fontSize,
        )
    }
}
