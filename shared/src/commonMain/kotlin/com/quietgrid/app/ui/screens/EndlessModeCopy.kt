package com.quietgrid.app.ui.screens

import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameRegistry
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

fun endlessModeCopyFor(gameId: GameId): EndlessModeCopy? = GameRegistry.of(gameId).endlessCopy
