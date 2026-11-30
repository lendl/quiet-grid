package com.quietgrid.app.ui.screens

import com.quietgrid.app.core.GameId
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_endless_best_value
import com.quietgrid.shared.resources.blockfill_endless_description
import com.quietgrid.shared.resources.blockfill_endless_label
import com.quietgrid.shared.resources.blockfill_endless_stats_best_level
import com.quietgrid.shared.resources.blockfill_endless_stats_best_score
import com.quietgrid.shared.resources.blockfill_endless_stats_title
import com.quietgrid.shared.resources.blockfill_multiplier_value
import com.quietgrid.shared.resources.minesweeper_endless_best_value
import com.quietgrid.shared.resources.minesweeper_endless_description
import com.quietgrid.shared.resources.minesweeper_endless_label
import com.quietgrid.shared.resources.minesweeper_endless_stats_best_ring
import com.quietgrid.shared.resources.minesweeper_endless_stats_best_score
import com.quietgrid.shared.resources.minesweeper_endless_stats_title
import org.jetbrains.compose.resources.StringResource

data class EndlessModeCopy(
    val label: StringResource,
    val description: StringResource,
    val bestValue: StringResource,
    val statsTitle: StringResource,
    val statsBestScore: StringResource,
    val statsBestLevel: StringResource,
    val bestLevelFormat: StringResource?,
)

fun endlessModeCopyFor(gameId: GameId): EndlessModeCopy? = when (gameId) {
    GameId.BLOCKFILL -> EndlessModeCopy(
        label = Res.string.blockfill_endless_label,
        description = Res.string.blockfill_endless_description,
        bestValue = Res.string.blockfill_endless_best_value,
        statsTitle = Res.string.blockfill_endless_stats_title,
        statsBestScore = Res.string.blockfill_endless_stats_best_score,
        statsBestLevel = Res.string.blockfill_endless_stats_best_level,
        bestLevelFormat = Res.string.blockfill_multiplier_value,
    )
    GameId.MINESWEEPER -> EndlessModeCopy(
        label = Res.string.minesweeper_endless_label,
        description = Res.string.minesweeper_endless_description,
        bestValue = Res.string.minesweeper_endless_best_value,
        statsTitle = Res.string.minesweeper_endless_stats_title,
        statsBestScore = Res.string.minesweeper_endless_stats_best_score,
        statsBestLevel = Res.string.minesweeper_endless_stats_best_ring,
        bestLevelFormat = null,
    )
    else -> null
}
