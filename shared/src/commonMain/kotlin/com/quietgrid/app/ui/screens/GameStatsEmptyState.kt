package com.quietgrid.app.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.ui.components.EmptyPageExampleCard
import com.quietgrid.app.ui.components.EmptyPageLayout
import com.quietgrid.app.ui.components.StatGroup
import com.quietgrid.app.ui.components.StatItem
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.stat_desc_all_difficulties
import com.quietgrid.shared.resources.stat_desc_played
import com.quietgrid.shared.resources.stat_desc_wins_in_row
import com.quietgrid.shared.resources.stats_empty_body
import com.quietgrid.shared.resources.stats_empty_example_label
import com.quietgrid.shared.resources.stats_empty_example_name
import com.quietgrid.shared.resources.stats_empty_play
import com.quietgrid.shared.resources.stats_empty_title
import com.quietgrid.shared.resources.stats_solved
import com.quietgrid.shared.resources.stats_streak
import com.quietgrid.shared.resources.stats_win_rate
import org.jetbrains.compose.resources.stringResource

private const val EXAMPLE_SOLVED = 12
private const val EXAMPLE_PLAYED = 14
private const val EXAMPLE_STREAK = 4
private const val EXAMPLE_WIN_RATE = 86

@Composable
fun GameStatsEmptyState(gameId: GameId, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    EmptyPageLayout(
        title = stringResource(Res.string.stats_empty_title),
        body = stringResource(Res.string.stats_empty_body, stringResource(GameCatalog.get(gameId).titleRes)),
        actionLabel = stringResource(Res.string.stats_empty_play),
        actionIcon = Icons.Outlined.PlayArrow,
        onAction = onPlay,
        modifier = modifier.padding(horizontal = 8.dp),
    ) {
        EmptyPageExampleCard(
            name = stringResource(Res.string.stats_empty_example_name),
            label = stringResource(Res.string.stats_empty_example_label),
        ) {
            StatGroup(
                listOf(
                    StatItem(
                        stringResource(Res.string.stats_solved),
                        EXAMPLE_SOLVED.toString(),
                        stringResource(Res.string.stat_desc_played, EXAMPLE_PLAYED),
                    ),
                    StatItem(stringResource(Res.string.stats_streak), EXAMPLE_STREAK.toString(), stringResource(Res.string.stat_desc_wins_in_row)),
                    StatItem(stringResource(Res.string.stats_win_rate), "$EXAMPLE_WIN_RATE%", stringResource(Res.string.stat_desc_all_difficulties)),
                ),
            )
        }
    }
}
