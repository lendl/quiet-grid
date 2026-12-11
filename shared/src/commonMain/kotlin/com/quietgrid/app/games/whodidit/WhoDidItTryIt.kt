package com.quietgrid.app.games.whodidit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.whodidit.WHODIDIT_THEMES
import com.quietgrid.engine.whodidit.WhoDidItCategory
import com.quietgrid.engine.whodidit.WhoDidItClue
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.whodidit.WhoDidItRef
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.whodidit_tryit_step_circle
import com.quietgrid.shared.resources.whodidit_tryit_step_last
import com.quietgrid.shared.resources.whodidit_tryit_step_x
import org.jetbrains.compose.resources.rememberResourceEnvironment

data class WhoDidItTryItStep(val cell: Triple<Int, Int, Int>, val mark: WhoDidItCellMark)

val WHO_DID_IT_TRY_IT_PUZZLE = WhoDidItPuzzleEntry(
    id = "tryit",
    difficulty = Difficulty.EASY.key,
    theme = WHODIDIT_THEMES.first().id,
    case = 0,
    size = 2,
    categories = listOf(WhoDidItCategory.SUSPECT, WhoDidItCategory.PLACE),
    entries = listOf(listOf(0, 1), listOf(0, 1)),
    solution = listOf(listOf(0, 1), listOf(1, 0)),
    culprit = 0,
    clues = listOf(WhoDidItClue.NotSame(WhoDidItRef(0, 0), WhoDidItRef(1, 0))),
)

val WHO_DID_IT_TRY_IT_STEPS = listOf(
    WhoDidItTryItStep(Triple(0, 0, 0), WhoDidItCellMark.X),
    WhoDidItTryItStep(Triple(0, 0, 1), WhoDidItCellMark.O),
    WhoDidItTryItStep(Triple(0, 1, 0), WhoDidItCellMark.O),
)

private fun WhoDidItCellMark.satisfies(wanted: WhoDidItCellMark): Boolean =
    this == wanted || (wanted == WhoDidItCellMark.X && this == WhoDidItCellMark.AUTO_X)

fun whoDidItTryItCurrentStep(session: WhoDidItSession): WhoDidItTryItStep? {
    if (session.status == WhoDidItStatus.WON) return null
    return WHO_DID_IT_TRY_IT_STEPS.firstOrNull { step ->
        val (block, row, col) = step.cell
        !session.blocks[block][row][col].satisfies(step.mark)
    }
}

private fun whoDidItTryItLineRes(step: WhoDidItTryItStep) = when (WHO_DID_IT_TRY_IT_STEPS.indexOf(step)) {
    0 -> Res.string.whodidit_tryit_step_x
    1 -> Res.string.whodidit_tryit_step_circle
    else -> Res.string.whodidit_tryit_step_last
}

val WhoDidItTryIt = TryItExample(firstLineRes = Res.string.whodidit_tryit_step_x) { state -> WhoDidItTryItBoard(state) }

@Composable
private fun WhoDidItTryItBoard(state: TryItState) {
    val environment = rememberResourceEnvironment()
    val text = remember(environment) { WhoDidItText(environment, WHO_DID_IT_TRY_IT_PUZZLE) }
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(createWhoDidItSession(WHO_DID_IT_TRY_IT_PUZZLE)) }
    var wrongPick by remember { mutableStateOf<WhoDidItWrongPickEvent?>(null) }

    fun tap(block: Int, row: Int, col: Int) {
        val result = applyWhoDidItTap(session, block, row, col, checkPicks = true) ?: return
        if (result.wrongPick) {
            haptics.incorrectFeedback()
            wrongPick = WhoDidItWrongPickEvent((wrongPick?.id ?: 0) + 1, block, row, col)
            return
        }
        session = result.session
        val step = whoDidItTryItCurrentStep(result.session)
        if (step == null) {
            haptics.correctFeedback()
            state.markSolved()
            return
        }
        haptics.tapFeedback()
        state.lineRes = whoDidItTryItLineRes(step)
    }

    val step = whoDidItTryItCurrentStep(session)
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = text.clue(0),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        WhoDidItGrid(
            puzzle = WHO_DID_IT_TRY_IT_PUZZLE,
            blocks = session.blocks,
            text = text,
            hintCells = step?.let { mapOf(it.cell to it.mark) }.orEmpty(),
            wrongPickEvent = wrongPick,
            onCellTap = { block, row, col -> tap(block, row, col) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
