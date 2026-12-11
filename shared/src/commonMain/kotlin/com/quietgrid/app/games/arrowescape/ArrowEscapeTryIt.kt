package com.quietgrid.app.games.arrowescape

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
import com.quietgrid.engine.arrowescape.ArrowDirection
import com.quietgrid.engine.arrowescape.ArrowEscapePieceData
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import com.quietgrid.engine.arrowescape.key
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.arrowescape_tryit_blocked
import com.quietgrid.shared.resources.arrowescape_tryit_step_free
import com.quietgrid.shared.resources.arrowescape_tryit_step_next

val ARROW_ESCAPE_TRY_IT_PUZZLE = ArrowEscapePuzzleEntry(
    id = "tryit",
    difficulty = Difficulty.EASY.key,
    rows = 3,
    cols = 3,
    pieces = listOf(
        ArrowEscapePieceData(listOf(listOf(1, 0), listOf(1, 1)), ArrowDirection.RIGHT.key),
        ArrowEscapePieceData(listOf(listOf(2, 2), listOf(1, 2), listOf(0, 2)), ArrowDirection.UP.key),
    ),
)

val ARROW_ESCAPE_TRY_IT_STEP_PIECES = listOf(1, 0)

fun arrowEscapeTryItCurrentStep(session: ArrowEscapeSession): Int? {
    if (session.status != ArrowEscapeStatus.PLAYING) return null
    return ARROW_ESCAPE_TRY_IT_STEP_PIECES.firstOrNull { it !in session.removedIndices && it !in session.wrongIndices }
}

val ArrowEscapeTryIt = TryItExample(firstLineRes = Res.string.arrowescape_tryit_step_free) { state -> ArrowEscapeTryItBoard(state) }

@Composable
private fun ArrowEscapeTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(createArrowEscapeSession(ARROW_ESCAPE_TRY_IT_PUZZLE)) }
    var lastTap by remember { mutableStateOf<ArrowEscapeTapEvent?>(null) }

    fun tap(pieceIndex: Int) {
        val result = applyArrowEscapeAttempt(session, pieceIndex) ?: return
        session = result.session
        lastTap = ArrowEscapeTapEvent((lastTap?.id ?: 0) + 1, pieceIndex, result.removed)
        when {
            result.session.status == ArrowEscapeStatus.WON -> {
                haptics.correctFeedback()
                state.markSolved()
            }
            !result.removed -> {
                haptics.incorrectFeedback()
                state.lineRes = Res.string.arrowescape_tryit_blocked
            }
            else -> {
                haptics.tapFeedback()
                state.lineRes = Res.string.arrowescape_tryit_step_next
            }
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        ArrowEscapeGrid(
            puzzle = session.puzzle,
            removedIndices = session.removedIndices,
            wrongIndices = session.wrongIndices,
            selectedIndex = arrowEscapeTryItCurrentStep(session),
            lastTap = lastTap,
            visibleBounds = null,
            onRequestPan = {},
            onPieceTap = { tap(it) },
        )
    }
}
