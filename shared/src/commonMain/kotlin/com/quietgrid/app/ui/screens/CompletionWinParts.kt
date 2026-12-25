package com.quietgrid.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.formatElapsed
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.ui.theme.LocalIsDarkTheme
import com.quietgrid.app.ui.seasonal.HalloweenCharacter
import com.quietgrid.app.ui.seasonal.HalloweenFigure
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.completion_accuracy
import com.quietgrid.shared.resources.completion_best_tile
import com.quietgrid.shared.resources.completion_elapsed_time
import com.quietgrid.shared.resources.nback_completion_avg_reaction_time
import com.quietgrid.shared.resources.nback_completion_false_positives
import com.quietgrid.shared.resources.nback_completion_hits
import com.quietgrid.shared.resources.nback_completion_misses
import com.quietgrid.shared.resources.whodidit_completion_case_label
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private const val CHECK_SIZE_FRACTION = 0.46f

internal class WinHeroSize(val pictureSize: Dp, val medallionSize: Dp, val symbolSize: TextUnit)

@Composable
internal fun WinHero(
    glowSize: Dp,
    glowColor: Color?,
    entrance: ResultEntrance,
    modifier: Modifier = Modifier,
    figure: @Composable () -> Unit,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        if (glowColor != null && LocalIsDarkTheme.current) {
            Box(
                Modifier
                    .size(glowSize)
                    .graphicsLayer { alpha = entrance.glowAlpha() }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.35f), Color.Transparent),
                        ),
                        CircleShape,
                    ),
            )
        }
        Box(Modifier.heroSlot(entrance)) { figure() }
    }
}

@Composable
internal fun WinHeroFigure(
    picture: List<List<Boolean>>?,
    halloween: HalloweenCharacter?,
    themeIcon: String?,
    gameId: GameId,
    size: WinHeroSize,
    entrance: ResultEntrance,
    shared: Boolean,
) {
    val tint = MaterialTheme.colorScheme.primary
    if (picture != null) {
        NonogramMiniPicture(solution = picture, fillColor = tint, modifier = Modifier.size(size.pictureSize))
    } else if (halloween != null) {
        HalloweenFigure(halloween, size.pictureSize, clockMs = { entrance.elapsedMs() })
    } else {
        ResultMedallion(gameId = gameId, tint = tint, size = size.medallionSize, shared = shared) {
            if (themeIcon != null) {
                MedallionSymbol(themeIcon, size.symbolSize)
            } else {
                DrawnCheck(
                    progress = { entrance.checkProgress() },
                    tint = tint,
                    modifier = Modifier.size(size.medallionSize * CHECK_SIZE_FRACTION),
                )
            }
        }
    }
}

@Composable
internal fun WinMetaItems(gameId: GameId, elapsedSeconds: Int, accuracyPct: Int, bestTile: Int?) {
    MetaItem(stringResource(Res.string.completion_elapsed_time), formatElapsed(elapsedSeconds))
    if (GameRegistry.of(gameId).capabilities.accuracyTracked) {
        ResultMetaDivider()
        MetaItem(stringResource(Res.string.completion_accuracy), "$accuracyPct%")
    }
    if (bestTile != null) {
        ResultMetaDivider()
        MetaItem(stringResource(Res.string.completion_best_tile), bestTile.toString())
    }
}

@Composable
internal fun WinHighlights(caseSolvedText: String?, nbackBreakdown: CompletionHighlight.NBackBreakdown?) {
    if (caseSolvedText != null) {
        Column(Modifier.padding(top = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(Res.string.whodidit_completion_case_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                caseSolvedText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
    if (nbackBreakdown != null) {
        Row(
            Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetaItem(stringResource(Res.string.nback_completion_hits), nbackBreakdown.hits.toString())
            MetaItem(stringResource(Res.string.nback_completion_misses), nbackBreakdown.misses.toString())
            MetaItem(stringResource(Res.string.nback_completion_false_positives), nbackBreakdown.falsePositives.toString())
            MetaItem(stringResource(Res.string.nback_completion_avg_reaction_time), "${nbackBreakdown.avgReactionTimeMs}ms")
        }
    }
}


@Composable
private fun NonogramMiniPicture(solution: List<List<Boolean>>, fillColor: Color, modifier: Modifier = Modifier) {
    val rows = solution.size
    val cols = solution.firstOrNull()?.size ?: 0
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier) {
        if (rows == 0 || cols == 0) return@Canvas
        val cellSize = minOf(size.width / cols, size.height / rows)
        val gridWidth = cellSize * cols
        val gridHeight = cellSize * rows
        val offsetX = (size.width - gridWidth) / 2f
        val offsetY = (size.height - gridHeight) / 2f
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val topLeft = Offset(offsetX + col * cellSize, offsetY + row * cellSize)
                val cellSizePx = Size(cellSize, cellSize)
                drawRect(
                    color = if (solution[row][col]) fillColor else outlineColor.copy(alpha = 0.25f),
                    topLeft = topLeft,
                    size = cellSizePx,
                )
            }
        }
    }
}

@Composable
internal fun CountUpScore(score: Int, progress: () -> Float, modifier: Modifier = Modifier) {
    Text(
        (score * progress()).roundToInt().toString(),
        style = MaterialTheme.typography.displayMedium,
        fontWeight = FontWeight.Black,
        modifier = modifier.padding(top = 2.dp),
    )
}

@Composable
private fun MetaItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
    }
}
