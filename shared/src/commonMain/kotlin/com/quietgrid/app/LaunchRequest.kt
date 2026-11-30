package com.quietgrid.app

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId

sealed interface LaunchRequest {
    data object DailyTab : LaunchRequest
    data object Resume : LaunchRequest
    data object OpenMixes : LaunchRequest
    data class StartMix(val mixId: String) : LaunchRequest
    data class StartGame(val gameId: GameId, val difficulty: Difficulty) : LaunchRequest
}
