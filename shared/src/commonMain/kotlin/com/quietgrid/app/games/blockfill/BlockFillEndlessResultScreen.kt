package com.quietgrid.app.games.blockfill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.EndlessResultCopy
import com.quietgrid.app.ui.components.EndlessResultScreen
import com.quietgrid.app.ui.components.EndlessResultStat
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockfill_endless_back
import com.quietgrid.shared.resources.blockfill_endless_label
import com.quietgrid.shared.resources.blockfill_endless_play_again
import com.quietgrid.shared.resources.blockfill_endless_result_abandoned_body
import com.quietgrid.shared.resources.blockfill_endless_result_abandoned_title
import com.quietgrid.shared.resources.blockfill_endless_result_first_run_body
import com.quietgrid.shared.resources.blockfill_endless_result_level
import com.quietgrid.shared.resources.blockfill_endless_result_lines
import com.quietgrid.shared.resources.blockfill_endless_result_moves
import com.quietgrid.shared.resources.blockfill_endless_result_new_best
import com.quietgrid.shared.resources.blockfill_endless_result_new_best_body
import com.quietgrid.shared.resources.blockfill_endless_result_over_best
import com.quietgrid.shared.resources.blockfill_endless_result_short_of_best
import com.quietgrid.shared.resources.blockfill_endless_result_stuck_body
import com.quietgrid.shared.resources.blockfill_endless_result_stuck_title
import com.quietgrid.shared.resources.blockfill_multiplier_value
import com.quietgrid.shared.resources.completion_score
import org.jetbrains.compose.resources.stringResource

private val MEDAL_TILE_SIZE = 18.dp
private val MEDAL_TILE_GAP = 3.dp

private val MEDAL_TILE_FAMILIES = listOf(
    BlockFillShapeFamily.PLUS,
    BlockFillShapeFamily.CORNER_TROMINO,
    BlockFillShapeFamily.SQUARE2X2,
    BlockFillShapeFamily.STRAIGHT3,
)

private val BLOCKFILL_ENDLESS_RESULT_COPY = EndlessResultCopy(
    label = Res.string.blockfill_endless_label,
    scoreLabel = Res.string.completion_score,
    newBest = Res.string.blockfill_endless_result_new_best,
    overBest = Res.string.blockfill_endless_result_over_best,
    shortOfBest = Res.string.blockfill_endless_result_short_of_best,
    playAgain = Res.string.blockfill_endless_play_again,
    back = Res.string.blockfill_endless_back,
)

@Composable
fun BlockFillEndlessResultScreen(
    result: BlockFillEndlessResult,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit,
    onTryAnotherGame: () -> Unit,
) {
    val title = if (result.reason == BLOCKFILL_ENDLESS_REASON_STUCK) {
        Res.string.blockfill_endless_result_stuck_title
    } else {
        Res.string.blockfill_endless_result_abandoned_title
    }
    val body = when {
        result.isNewBest && result.previousBest > 0 -> Res.string.blockfill_endless_result_new_best_body
        result.isNewBest -> Res.string.blockfill_endless_result_first_run_body
        result.reason == BLOCKFILL_ENDLESS_REASON_STUCK -> Res.string.blockfill_endless_result_stuck_body
        else -> Res.string.blockfill_endless_result_abandoned_body
    }
    EndlessResultScreen(
        score = result.score,
        previousBest = result.previousBest,
        isNewBest = result.isNewBest,
        title = title,
        body = body,
        copy = BLOCKFILL_ENDLESS_RESULT_COPY,
        stats = listOf(
            EndlessResultStat(
                stringResource(Res.string.blockfill_endless_result_level),
                stringResource(Res.string.blockfill_multiplier_value, result.levelReached),
            ),
            EndlessResultStat(stringResource(Res.string.blockfill_endless_result_lines), result.linesCleared.toString()),
            EndlessResultStat(stringResource(Res.string.blockfill_endless_result_moves), result.moves.toString()),
        ),
        onPlayAgain = onPlayAgain,
        onBack = onBack,
        onTryAnotherGame = onTryAnotherGame,
        showModeLine = true,
        confettiOnNewBest = true,
        medal = { modifier -> MedalTiles(modifier) },
    )
}

@Composable
private fun MedalTiles(modifier: Modifier = Modifier) {
    val colors = MEDAL_TILE_FAMILIES.map { blockFillFamilyColor(it) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MEDAL_TILE_GAP)) {
        colors.chunked(2).forEach { rowColors ->
            Row(horizontalArrangement = Arrangement.spacedBy(MEDAL_TILE_GAP)) {
                rowColors.forEach { BlockFillTile(it, MEDAL_TILE_SIZE) }
            }
        }
    }
}
