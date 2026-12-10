package com.quietgrid.app.games.game2048

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.components.EndlessResultCopy
import com.quietgrid.app.ui.components.EndlessResultScreen
import com.quietgrid.app.ui.components.EndlessResultStat
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.completion_best_tile
import com.quietgrid.shared.resources.completion_score
import com.quietgrid.shared.resources.game2048_endless_back
import com.quietgrid.shared.resources.game2048_endless_label
import com.quietgrid.shared.resources.game2048_endless_play_again
import com.quietgrid.shared.resources.game2048_endless_result_abandoned_body
import com.quietgrid.shared.resources.game2048_endless_result_abandoned_title
import com.quietgrid.shared.resources.game2048_endless_result_first_run_body
import com.quietgrid.shared.resources.game2048_endless_result_moves
import com.quietgrid.shared.resources.game2048_endless_result_new_best
import com.quietgrid.shared.resources.game2048_endless_result_new_best_body
import com.quietgrid.shared.resources.game2048_endless_result_no_moves_body
import com.quietgrid.shared.resources.game2048_endless_result_no_moves_title
import com.quietgrid.shared.resources.game2048_endless_result_over_best
import com.quietgrid.shared.resources.game2048_endless_result_short_of_best
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val MEDAL_TILE_VALUE = 2048
private val MEDAL_TILE_SIZE = 48.dp
private val MEDAL_TILE_SHAPE = RoundedCornerShape(8.dp)

private val GAME2048_ENDLESS_RESULT_COPY = EndlessResultCopy(
    label = Res.string.game2048_endless_label,
    scoreLabel = Res.string.completion_score,
    newBest = Res.string.game2048_endless_result_new_best,
    overBest = Res.string.game2048_endless_result_over_best,
    shortOfBest = Res.string.game2048_endless_result_short_of_best,
    playAgain = Res.string.game2048_endless_play_again,
    back = Res.string.game2048_endless_back,
)

fun game2048EndlessResultTitleRes(result: Game2048EndlessResult): StringResource =
    if (result.reason == GAME2048_ENDLESS_REASON_NO_MOVES) {
        Res.string.game2048_endless_result_no_moves_title
    } else {
        Res.string.game2048_endless_result_abandoned_title
    }

fun game2048EndlessResultBodyRes(result: Game2048EndlessResult): StringResource = when {
    result.isNewBest && result.previousBest > 0 -> Res.string.game2048_endless_result_new_best_body
    result.isNewBest -> Res.string.game2048_endless_result_first_run_body
    result.reason == GAME2048_ENDLESS_REASON_NO_MOVES -> Res.string.game2048_endless_result_no_moves_body
    else -> Res.string.game2048_endless_result_abandoned_body
}

@Composable
fun Game2048EndlessResultScreen(
    result: Game2048EndlessResult,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit,
    onTryAnotherGame: () -> Unit,
) {
    EndlessResultScreen(
        score = result.score,
        previousBest = result.previousBest,
        isNewBest = result.isNewBest,
        title = game2048EndlessResultTitleRes(result),
        body = game2048EndlessResultBodyRes(result),
        copy = GAME2048_ENDLESS_RESULT_COPY,
        stats = listOf(
            EndlessResultStat(stringResource(Res.string.completion_best_tile), result.bestTile.toString()),
            EndlessResultStat(stringResource(Res.string.game2048_endless_result_moves), result.moves.toString()),
        ),
        onPlayAgain = onPlayAgain,
        onBack = onBack,
        onTryAnotherGame = onTryAnotherGame,
        medal = { modifier -> MedalTile(modifier) },
    )
}

@Composable
private fun MedalTile(modifier: Modifier = Modifier) {
    val pencil = LocalIsPencilTheme.current
    Box(
        modifier
            .size(MEDAL_TILE_SIZE)
            .background(tileColor(MEDAL_TILE_VALUE, pencil), MEDAL_TILE_SHAPE),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            MEDAL_TILE_VALUE.toString(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = tileTextColor(MEDAL_TILE_VALUE, pencil),
        )
    }
}
