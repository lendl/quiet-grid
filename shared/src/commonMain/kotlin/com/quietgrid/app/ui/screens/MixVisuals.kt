package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.mix.MixEntry
import com.quietgrid.app.core.mix.groupEntriesByKnownGame
import com.quietgrid.app.ui.components.CORNER_FRACTION
import com.quietgrid.app.ui.components.GameIcon
import com.quietgrid.app.ui.components.gameIconTile
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.mix_more_games
import org.jetbrains.compose.resources.stringResource

private const val STACK_OVERLAP_FRACTION = 0.3f
private const val PENCIL_ALTERNATE_ALPHA = 0.45f

@Composable
fun MixGameIconStack(
    gameIds: List<GameId>,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    maxIcons: Int = 4,
    ringColor: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
    val shown = gameIds.take(maxIcons)
    val hidden = gameIds.size - shown.size
    val ring = 2.dp
    val tileSize = iconSize + ring * 2
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(-tileSize * STACK_OVERLAP_FRACTION)) {
            shown.forEach { gameId ->
                GameIcon(
                    gameId = gameId,
                    size = iconSize,
                    modifier = Modifier
                        .background(ringColor, RoundedCornerShape(tileSize * CORNER_FRACTION))
                        .padding(ring),
                )
            }
        }
        if (hidden > 0) {
            Text(
                stringResource(Res.string.mix_more_games, hidden),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

@Composable
fun MixShareBar(entries: List<MixEntry>, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val isPencilTheme = LocalIsPencilTheme.current
    val groups = groupEntriesByKnownGame(entries)
        .map { (gameId, groupEntries) -> gameId to groupEntries.sumOf { it.weight } }
        .filter { it.second > 0 }
    if (groups.isEmpty()) return
    val fallback = MaterialTheme.colorScheme.primary
    val pencilInk = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(height / 2)),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        groups.forEachIndexed { index, (gameId, weight) ->
            val color = if (isPencilTheme) {
                pencilInk.copy(alpha = if (index % 2 == 0) 1f else PENCIL_ALTERNATE_ALPHA)
            } else {
                gameIconTile(gameId, isPencilTheme = false) ?: fallback
            }
            Box(
                Modifier
                    .weight(weight.toFloat())
                    .fillMaxHeight()
                    .background(color),
            )
        }
    }
}
