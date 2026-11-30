package com.quietgrid.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.GameStats
import com.quietgrid.app.ui.components.AccountIconButton
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_all
import com.quietgrid.shared.resources.stats_privacy_text
import com.quietgrid.shared.resources.stats_view_overview
import com.quietgrid.shared.resources.tab_logs
import org.jetbrains.compose.resources.stringResource

private enum class StatsView { OVERVIEW, LOGS }

@Composable
fun StatsScreen(onOpenAccount: () -> Unit, onOpenMilestones: () -> Unit = {}) {
    val graph = LocalAppGraph.current
    val gameIds = remember { GameCatalog.games.map { it.id } }
    val statsByGame by remember(graph) { graph.statsRepository.statsForGames(gameIds) }
        .collectAsStateWithLifecycle(initialValue = emptyMap())
    val records by remember(graph) { graph.playHistoryRepository.allRecords() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var view by rememberSaveable { mutableStateOf(StatsView.OVERVIEW) }
    var selectedGame by remember { mutableStateOf<GameId?>(null) }
    val filterGames = remember(statsByGame, records, view) {
        when (view) {
            StatsView.OVERVIEW -> statsFilterGames(statsByGame, records)
            StatsView.LOGS -> logsFilterGames(records)
        }
    }
    if (selectedGame != null && selectedGame !in filterGames) selectedGame = null

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AccountIconButton(onOpenAccount)

            SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
                StatsView.entries.forEachIndexed { index, entry ->
                    SegmentedButton(
                        selected = view == entry,
                        onClick = { view = entry },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = StatsView.entries.size),
                        icon = {},
                    ) {
                        Text(
                            stringResource(
                                when (entry) {
                                    StatsView.OVERVIEW -> Res.string.stats_view_overview
                                    StatsView.LOGS -> Res.string.tab_logs
                                },
                            ),
                        )
                    }
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedGame == null,
                onClick = { selectedGame = null },
                label = { Text(stringResource(Res.string.common_all)) },
            )
            filterGames.forEach { gameId ->
                FilterChip(
                    selected = selectedGame == gameId,
                    onClick = { selectedGame = gameId },
                    label = { Text(stringResource(GameCatalog.get(gameId).titleRes)) },
                )
            }
        }

        when (view) {
            StatsView.OVERVIEW -> OverviewContent(statsByGame, selectedGame, onOpenMilestones)
            StatsView.LOGS -> LogsContent(records, selectedGame)
        }
    }
}

@Composable
private fun OverviewContent(
    statsByGame: Map<GameId, GameStats>,
    selectedGame: GameId?,
    onOpenMilestones: () -> Unit,
) {
    val overview = remember(statsByGame, selectedGame) { buildStatsOverview(selectedGame, statsByGame) }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        StatsOverviewContent(
            overview,
            modifier = Modifier.padding(top = 16.dp),
            belowSummary = { MilestonesStatsRow(onOpen = onOpenMilestones) },
        )

        Text(
            stringResource(Res.string.stats_privacy_text),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        )
    }
}
