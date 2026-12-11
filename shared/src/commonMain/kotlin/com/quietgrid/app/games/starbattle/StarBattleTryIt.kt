package com.quietgrid.app.games.starbattle

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.starbattle_tryit_step_column
import com.quietgrid.shared.resources.starbattle_tryit_step_touch
import com.quietgrid.shared.resources.starbattle_tryit_wrong
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

private const val TRY_IT_RESET_MS = 1400L

data class StarBattleTryItStep(val cell: Pair<Int, Int>, val lineRes: StringResource)

private val TRY_IT_PUZZLE = StarBattlePuzzleEntry(
    id = "try-it",
    size = 5,
    difficulty = Difficulty.EASY.key,
    k = 1,
    regions = listOf(
        listOf(0, 0, 1, 1, 2),
        listOf(0, 0, 1, 1, 2),
        listOf(3, 3, 1, 2, 2),
        listOf(3, 3, 4, 4, 2),
        listOf(3, 4, 4, 4, 4),
    ),
    solution = listOf(listOf(0), listOf(2), listOf(4), listOf(1), listOf(3)),
)

private val TRY_IT_GIVEN = setOf(0 to 0, 2 to 4, 4 to 3)

val STARBATTLE_TRY_IT_STEPS: List<StarBattleTryItStep> = listOf(
    StarBattleTryItStep(cell = 1 to 2, lineRes = Res.string.starbattle_tryit_step_touch),
    StarBattleTryItStep(cell = 3 to 1, lineRes = Res.string.starbattle_tryit_step_column),
)

fun starBattleTryItStart(): StarBattleSession {
    val session = createStarBattleSession(TRY_IT_PUZZLE)
    return session.copy(
        cells = session.cells.mapIndexed { r, line ->
            line.mapIndexed { c, cell -> if (r to c in TRY_IT_GIVEN) StarBattleCellState.LOCKED_CORRECT else cell }
        },
    )
}

fun starBattleTryItCurrentStep(session: StarBattleSession): StarBattleTryItStep? =
    if (session.status != StarBattleStatus.PLAYING) {
        null
    } else {
        STARBATTLE_TRY_IT_STEPS.firstOrNull { session.cells[it.cell.first][it.cell.second] != StarBattleCellState.LOCKED_CORRECT }
    }

val StarBattleTryIt = TryItExample(firstLineRes = STARBATTLE_TRY_IT_STEPS.first().lineRes) { state -> StarBattleTryItBoard(state) }

@Composable
private fun StarBattleTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(starBattleTryItStart()) }

    LaunchedEffect(session.status) {
        if (session.status == StarBattleStatus.LOST) {
            delay(TRY_IT_RESET_MS)
            session = starBattleTryItStart()
            state.lineRes = STARBATTLE_TRY_IT_STEPS.first().lineRes
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        StarBattleGrid(
            size = TRY_IT_PUZZLE.size,
            regions = TRY_IT_PUZZLE.regions,
            cells = session.cells,
            onCellTap = { row, col ->
                applyStarBattleTap(session, row, col)?.let {
                    haptics.tapFeedback()
                    session = it
                }
            },
            onCellDrag = { markAll, visited -> applyStarBattleDrag(session, markAll, visited)?.let { session = it } },
            onCellDoubleTap = { row, col ->
                val result = applyStarBattleOpen(session, row, col)
                if (result != null) session = result.session
                when {
                    result == null -> Unit
                    !result.wasCorrect -> {
                        haptics.incorrectFeedback()
                        state.lineRes = Res.string.starbattle_tryit_wrong
                    }
                    result.session.status == StarBattleStatus.WON -> {
                        haptics.correctFeedback()
                        state.markSolved()
                    }
                    else -> {
                        haptics.correctFeedback()
                        starBattleTryItCurrentStep(result.session)?.let { state.lineRes = it.lineRes }
                    }
                }
            },
            targetCell = starBattleTryItCurrentStep(session)?.cell,
        )
    }
}
