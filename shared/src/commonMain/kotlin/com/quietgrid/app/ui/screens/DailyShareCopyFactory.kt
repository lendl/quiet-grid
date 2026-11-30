package com.quietgrid.app.ui.screens

import com.quietgrid.app.core.daily.DailyShareCopy
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.daily_share_header
import com.quietgrid.shared.resources.daily_share_lost
import com.quietgrid.shared.resources.daily_share_solved
import com.quietgrid.shared.resources.daily_share_streak
import org.jetbrains.compose.resources.getString

suspend fun dailyShareCopy(gameId: GameId, difficulty: Difficulty): DailyShareCopy = DailyShareCopy(
    header = getString(
        Res.string.daily_share_header,
        getString(GameCatalog.get(gameId).titleRes),
        getString(gameDifficultyLabelRes(gameId, difficulty)),
    ),
    solved = { date, elapsed -> getString(Res.string.daily_share_solved, date, elapsed) },
    lost = { date -> getString(Res.string.daily_share_lost, date) },
    streak = { count -> getString(Res.string.daily_share_streak, count) },
)
