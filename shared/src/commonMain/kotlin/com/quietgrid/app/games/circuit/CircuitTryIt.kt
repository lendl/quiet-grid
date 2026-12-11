package com.quietgrid.app.games.circuit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.circuit.CIRCUIT_DOWN
import com.quietgrid.engine.circuit.CIRCUIT_LEFT
import com.quietgrid.engine.circuit.CIRCUIT_RIGHT
import com.quietgrid.engine.circuit.CIRCUIT_UP
import com.quietgrid.engine.circuit.CircuitPuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.circuit_tryit_step_join
import com.quietgrid.shared.resources.circuit_tryit_step_last

val CIRCUIT_TRY_IT_PUZZLE = CircuitPuzzleEntry(
    id = "tryit",
    rows = 2,
    cols = 2,
    difficulty = Difficulty.EASY.key,
    source = 0,
    solution = listOf(CIRCUIT_RIGHT or CIRCUIT_DOWN, CIRCUIT_LEFT, CIRCUIT_UP or CIRCUIT_RIGHT, CIRCUIT_LEFT),
    start = listOf(CIRCUIT_RIGHT or CIRCUIT_DOWN, CIRCUIT_LEFT, CIRCUIT_LEFT or CIRCUIT_UP, CIRCUIT_DOWN),
)

val CIRCUIT_TRY_IT_STEP_CELLS = listOf(2, 3)

fun circuitTryItCurrentStep(session: CircuitSession): Int? {
    if (session.status == CircuitStatus.WON) return null
    val masks = session.masks
    return CIRCUIT_TRY_IT_STEP_CELLS.firstOrNull { masks[it] != session.puzzle.solution[it] }
}

private fun circuitTryItLineRes(cell: Int?) =
    if (cell == CIRCUIT_TRY_IT_STEP_CELLS.first()) Res.string.circuit_tryit_step_join else Res.string.circuit_tryit_step_last

val CircuitTryIt = TryItExample(firstLineRes = Res.string.circuit_tryit_step_join) { state -> CircuitTryItBoard(state) }

@Composable
private fun CircuitTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(createCircuitSession(CIRCUIT_TRY_IT_PUZZLE)) }
    var lastTap by remember { mutableStateOf<CircuitTapEvent?>(null) }

    fun tap(cell: Int) {
        val outcome = applyCircuitRotate(session, cell) as? CircuitTapOutcome.Changed ?: return
        val next = outcome.session
        session = next
        lastTap = CircuitTapEvent((lastTap?.id ?: 0) + 1, cell, blocked = false)
        val step = circuitTryItCurrentStep(next)
        if (step == null) {
            haptics.correctFeedback()
            state.markSolved()
            return
        }
        haptics.tapFeedback()
        state.lineRes = circuitTryItLineRes(step)
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        CircuitGrid(
            board = session.board,
            startMasks = session.puzzle.start,
            turns = session.turns,
            locked = session.locked,
            lit = circuitLit(session),
            hintCell = circuitTryItCurrentStep(session),
            lastTap = lastTap,
            onTileTap = { tap(it) },
            onTileLongPress = {},
        )
    }
}
