package com.quietgrid.app.games.blockescape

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
import com.quietgrid.engine.blockescape.BLOCKESCAPE_EXIT_ROW
import com.quietgrid.engine.blockescape.BLOCKESCAPE_KEY_BLOCK
import com.quietgrid.engine.blockescape.BLOCKESCAPE_SIZE
import com.quietgrid.engine.blockescape.BlockEscapeBlock
import com.quietgrid.engine.blockescape.BlockEscapeMove
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry
import com.quietgrid.engine.blockescape.blockEscapeSlideRange
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.blockescape_tryit_step_clear
import com.quietgrid.shared.resources.blockescape_tryit_step_exit

private const val TRY_IT_KEY_LENGTH = 2
private const val TRY_IT_BLOCKER = 1
private const val TRY_IT_EXIT_COL = BLOCKESCAPE_SIZE - TRY_IT_KEY_LENGTH

val BLOCK_ESCAPE_TRY_IT_PUZZLE = BlockEscapePuzzleEntry(
    id = "tryit",
    difficulty = Difficulty.EASY.key,
    blocks = listOf(
        BlockEscapeBlock(row = BLOCKESCAPE_EXIT_ROW, col = 0, length = TRY_IT_KEY_LENGTH, horizontal = true),
        BlockEscapeBlock(row = 1, col = 3, length = 2, horizontal = false),
    ),
    minMoves = 2,
)

fun blockEscapeTryItCurrentStep(session: BlockEscapeSession): BlockEscapeMove? = when {
    session.status == BlockEscapeStatus.WON -> null
    blockEscapeSlideRange(session.blocks, BLOCKESCAPE_KEY_BLOCK).last >= TRY_IT_EXIT_COL ->
        BlockEscapeMove(BLOCKESCAPE_KEY_BLOCK, TRY_IT_EXIT_COL)
    else -> BlockEscapeMove(TRY_IT_BLOCKER, 0)
}

val BlockEscapeTryIt = TryItExample(firstLineRes = Res.string.blockescape_tryit_step_clear) { state -> BlockEscapeTryItBoard(state) }

@Composable
private fun BlockEscapeTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(createBlockEscapeSession(BLOCK_ESCAPE_TRY_IT_PUZZLE)) }

    fun move(move: BlockEscapeMove) {
        val next = applyBlockEscapeSlide(session, move) ?: return
        session = next
        val step = blockEscapeTryItCurrentStep(next)
        if (step == null) {
            haptics.correctFeedback()
            state.markSolved()
            return
        }
        haptics.tapFeedback()
        state.lineRes = if (step.block == BLOCKESCAPE_KEY_BLOCK) {
            Res.string.blockescape_tryit_step_exit
        } else {
            Res.string.blockescape_tryit_step_clear
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        BlockEscapeGrid(
            blocks = session.blocks,
            hint = blockEscapeTryItCurrentStep(session),
            onMove = { move(it) },
        )
    }
}
