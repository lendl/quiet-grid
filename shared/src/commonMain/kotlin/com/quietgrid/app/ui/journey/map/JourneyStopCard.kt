package com.quietgrid.app.ui.journey.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.formatElapsed
import com.quietgrid.app.ui.journey.JourneyStopRow
import com.quietgrid.app.ui.journey.JourneyStopState
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.journey_goal_chip_clean
import com.quietgrid.shared.resources.journey_goal_chip_clear
import com.quietgrid.shared.resources.journey_play
import com.quietgrid.shared.resources.journey_replay
import com.quietgrid.shared.resources.journey_skip
import com.quietgrid.shared.resources.journey_star_earned
import com.quietgrid.shared.resources.journey_star_missed
import com.quietgrid.shared.resources.journey_stop
import com.quietgrid.shared.resources.journey_stop_best
import com.quietgrid.shared.resources.journey_stop_meta_arrows
import com.quietgrid.shared.resources.journey_stop_meta_grid
import com.quietgrid.shared.resources.journey_stop_meta_rect
import com.quietgrid.shared.resources.journey_stop_not_played
import com.quietgrid.shared.resources.journey_stop_skipped_now
import com.quietgrid.shared.resources.journey_stop_target
import com.quietgrid.shared.resources.play_info_separator
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun JourneyStopCard(
    row: JourneyStopRow,
    preview: JourneyBoardPreviewData?,
    onPlay: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val separator = " " + stringResource(Res.string.play_info_separator) + " "
    val meta = listOfNotNull(
        when (preview) {
            is JourneyBoardPreviewData.Arrows -> stringResource(Res.string.journey_stop_meta_arrows, preview.cols, preview.rows, preview.pieces.size)
            is JourneyBoardPreviewData.Regions -> stringResource(Res.string.journey_stop_meta_grid, preview.size)
            is JourneyBoardPreviewData.Digits -> stringResource(Res.string.journey_stop_meta_grid, preview.size)
            is JourneyBoardPreviewData.Cages -> stringResource(Res.string.journey_stop_meta_grid, preview.size)
            is JourneyBoardPreviewData.EmptyGrid -> stringResource(Res.string.journey_stop_meta_rect, preview.cols, preview.rows)
            is JourneyBoardPreviewData.Blocks -> stringResource(Res.string.journey_stop_meta_grid, preview.size)
            is JourneyBoardPreviewData.Wires -> stringResource(Res.string.journey_stop_meta_rect, preview.cols, preview.rows)
            is JourneyBoardPreviewData.Pairs -> stringResource(Res.string.journey_stop_meta_grid, preview.puzzle.size)
            is JourneyBoardPreviewData.Letters -> stringResource(Res.string.journey_stop_meta_rect, preview.cols, preview.rows)
            null -> null
        },
        stringResource(Res.string.journey_stop_target, formatElapsed(row.stop.targetSeconds)),
    ).joinToString(separator)
    val best = when {
        row.progress.cleared -> pluralStringResource(
            Res.plurals.journey_stop_best,
            row.progress.stars,
            formatElapsed(row.progress.bestSeconds ?: 0),
            row.progress.stars,
        )
        row.progress.skipped -> stringResource(Res.string.journey_stop_skipped_now)
        else -> stringResource(Res.string.journey_stop_not_played)
    }
    Column(modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface),
                contentAlignment = Alignment.Center,
            ) {
                if (preview != null) JourneyBoardPreview(preview, Modifier.size(72.dp))
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    stringResource(Res.string.journey_stop, row.number),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSurface,
                )
                Text(meta, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(best, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoalChip(stringResource(Res.string.journey_goal_chip_clear), row.progress.cleared, Modifier.weight(1f))
            GoalChip(stringResource(Res.string.journey_goal_chip_clean), row.progress.cleared && row.progress.clean, Modifier.weight(1f))
            GoalChip(formatElapsed(row.stop.targetSeconds), row.progress.cleared && row.progress.underTarget, Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val buttonModifier = Modifier
                .weight(1f)
                .height(52.dp)
            when (row.state) {
                JourneyStopState.DONE -> FilledTonalButton(onClick = onPlay, modifier = buttonModifier) {
                    Text(stringResource(Res.string.journey_replay))
                }
                else -> Button(onClick = onPlay, enabled = row.state != JourneyStopState.LATER, modifier = buttonModifier) {
                    Text(stringResource(Res.string.journey_play))
                }
            }
            if (row.state == JourneyStopState.CURRENT || row.state == JourneyStopState.OPEN) {
                TextButton(onClick = onSkip, modifier = Modifier.height(52.dp)) { Text(stringResource(Res.string.journey_skip)) }
            }
        }
    }
}

@Composable
private fun GoalChip(label: String, earned: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val starDescription = stringResource(if (earned) Res.string.journey_star_earned else Res.string.journey_star_missed)
    Column(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.Star,
            contentDescription = starDescription,
            tint = if (earned) colors.primary else colors.outlineVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurface, maxLines = 1)
    }
}
