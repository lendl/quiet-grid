package com.quietgrid.app.games.chimptest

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
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.chimp_tryit_step_first
import com.quietgrid.shared.resources.chimp_tryit_step_rest
import com.quietgrid.shared.resources.chimp_tryit_wrong
import kotlinx.coroutines.delay

private const val TRY_IT_GRID = 3
private const val TRY_IT_COUNT = 3
private const val TRY_IT_RESET_MS = 1600L

fun chimpTestTryItStart(): ChimpTestSession = ChimpTestSession(
    puzzle = ChimpTestPuzzle(
        id = "try-it",
        difficulty = Difficulty.EASY.key,
        gridSize = TRY_IT_GRID,
        startCount = TRY_IT_COUNT,
        maxCount = TRY_IT_COUNT,
    ),
    currentCount = TRY_IT_COUNT,
    cells = listOf(
        ChimpTestCell(number = 1, row = 0, col = 2, hidden = false),
        ChimpTestCell(number = 2, row = 2, col = 0, hidden = false),
        ChimpTestCell(number = 3, row = 1, col = 1, hidden = false),
    ),
    nextExpected = 1,
    revealAll = false,
    wrongTapCell = null,
    roundTimes = emptyList(),
    roundStartElapsed = 0.0,
    status = ChimpTestStatus.PLAYING,
)

val ChimpTestTryIt = TryItExample(firstLineRes = Res.string.chimp_tryit_step_first) { state -> ChimpTestTryItBoard(state) }

@Composable
private fun ChimpTestTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(chimpTestTryItStart()) }

    LaunchedEffect(session.revealAll) {
        if (session.revealAll) {
            delay(TRY_IT_RESET_MS)
            session = chimpTestTryItStart()
            state.lineRes = Res.string.chimp_tryit_step_first
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        ChimpTestGrid(
            cells = session.cells,
            revealAll = session.revealAll,
            wrongTapCell = session.wrongTapCell,
            gridSize = TRY_IT_GRID,
            nextExpected = session.nextExpected,
            onCellTap = { row, col ->
                val result = runChimpTestAction(session, row, col, elapsedSeconds = 0.0)
                if (result.changed) {
                    session = result.session
                    when {
                        ChimpTestEffect.WrongTap in result.effects -> {
                            haptics.incorrectFeedback()
                            state.lineRes = Res.string.chimp_tryit_wrong
                        }
                        result.session.status == ChimpTestStatus.WON -> {
                            haptics.correctFeedback()
                            state.markSolved()
                        }
                        else -> {
                            haptics.tapFeedback()
                            state.lineRes = Res.string.chimp_tryit_step_rest
                        }
                    }
                }
            },
        )
    }
}
