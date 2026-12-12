package com.quietgrid.app.games.minesweeper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.components.EndlessResultCopy
import com.quietgrid.app.ui.components.EndlessResultScreen
import com.quietgrid.app.ui.components.EndlessResultStat
import com.quietgrid.app.ui.minesweeper.drawMinesweeperMine
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.minesweeper_endless_back
import com.quietgrid.shared.resources.minesweeper_endless_label
import com.quietgrid.shared.resources.minesweeper_endless_play_again
import com.quietgrid.shared.resources.minesweeper_endless_result_ended_body
import com.quietgrid.shared.resources.minesweeper_endless_result_ended_title
import com.quietgrid.shared.resources.minesweeper_endless_result_first_run_body
import com.quietgrid.shared.resources.minesweeper_endless_result_new_best
import com.quietgrid.shared.resources.minesweeper_endless_result_new_best_body
import com.quietgrid.shared.resources.minesweeper_endless_result_out_of_hearts_body
import com.quietgrid.shared.resources.minesweeper_endless_result_out_of_hearts_title
import com.quietgrid.shared.resources.minesweeper_endless_result_over_best
import com.quietgrid.shared.resources.minesweeper_endless_result_ring
import com.quietgrid.shared.resources.minesweeper_endless_result_sections
import com.quietgrid.shared.resources.minesweeper_endless_result_short_of_best
import com.quietgrid.shared.resources.minesweeper_endless_result_time
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val MEDAL_GLYPH_SIZE = 52.dp

private val MINESWEEPER_ENDLESS_RESULT_COPY = EndlessResultCopy(
    label = Res.string.minesweeper_endless_label,
    scoreLabel = Res.string.minesweeper_endless_result_sections,
    newBest = Res.string.minesweeper_endless_result_new_best,
    overBest = Res.string.minesweeper_endless_result_over_best,
    shortOfBest = Res.string.minesweeper_endless_result_short_of_best,
    playAgain = Res.string.minesweeper_endless_play_again,
    back = Res.string.minesweeper_endless_back,
)

fun formatEndlessRunTime(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = seconds % 3600 / 60
    val secs = seconds % 60
    return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}" else "$minutes:${secs.toString().padStart(2, '0')}"
}

fun minesweeperEndlessResultTitleRes(result: MinesweeperEndlessResult): StringResource =
    if (result.reason == MINESWEEPER_ENDLESS_REASON_OUT_OF_HEARTS) {
        Res.string.minesweeper_endless_result_out_of_hearts_title
    } else {
        Res.string.minesweeper_endless_result_ended_title
    }

fun minesweeperEndlessResultBodyRes(result: MinesweeperEndlessResult): StringResource = when {
    result.isNewBest && result.previousBest > 0 -> Res.string.minesweeper_endless_result_new_best_body
    result.isNewBest -> Res.string.minesweeper_endless_result_first_run_body
    result.reason == MINESWEEPER_ENDLESS_REASON_OUT_OF_HEARTS -> Res.string.minesweeper_endless_result_out_of_hearts_body
    else -> Res.string.minesweeper_endless_result_ended_body
}

@Composable
fun MinesweeperEndlessResultScreen(
    result: MinesweeperEndlessResult,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit,
    onTryAnotherGame: () -> Unit,
) {
    EndlessResultScreen(
        score = result.score,
        previousBest = result.previousBest,
        isNewBest = result.isNewBest,
        title = minesweeperEndlessResultTitleRes(result),
        body = minesweeperEndlessResultBodyRes(result),
        copy = MINESWEEPER_ENDLESS_RESULT_COPY,
        stats = listOf(
            EndlessResultStat(stringResource(Res.string.minesweeper_endless_result_ring), result.ring.toString()),
            EndlessResultStat(stringResource(Res.string.minesweeper_endless_result_time), formatEndlessRunTime(result.elapsedSeconds)),
        ),
        onPlayAgain = onPlayAgain,
        onBack = onBack,
        onTryAnotherGame = onTryAnotherGame,
        medal = { modifier -> MineGlyph(modifier) },
    )
}

@Composable
private fun MineGlyph(modifier: Modifier = Modifier) {
    val mineBody = MaterialTheme.colorScheme.onSurface
    val mineFuse = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier.size(MEDAL_GLYPH_SIZE)) {
        drawMinesweeperMine(Offset.Zero, size, mineBody, mineFuse)
    }
}
