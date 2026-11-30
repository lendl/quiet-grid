package com.quietgrid.app.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.quietgrid.app.ui.components.OutlinedGlowButton
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.daily_back_to_daily
import com.quietgrid.shared.resources.daily_back_to_games
import com.quietgrid.shared.resources.daily_play_next
import com.quietgrid.shared.resources.daily_share
import org.jetbrains.compose.resources.stringResource

@Composable
fun DailyResultPrimaryButton(
    hasNextDaily: Boolean,
    onPlayNextDaily: () -> Unit,
    onShareDaily: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedGlowButton(
        onClick = if (hasNextDaily) onPlayNextDaily else onShareDaily,
        modifier = modifier,
    ) {
        Text(
            stringResource(if (hasNextDaily) Res.string.daily_play_next else Res.string.daily_share),
            fontWeight = FontWeight.Bold,
        )
    }
}

fun dailyResultLinks(
    hasNextDaily: Boolean,
    onShareDaily: () -> Unit,
    onBackToDaily: () -> Unit,
    onBackToGames: () -> Unit,
): List<ResultLink> = buildList {
    if (hasNextDaily) add(ResultLink(Res.string.daily_share, onShareDaily))
    add(ResultLink(Res.string.daily_back_to_daily, onBackToDaily))
    add(ResultLink(Res.string.daily_back_to_games, onBackToGames))
}
