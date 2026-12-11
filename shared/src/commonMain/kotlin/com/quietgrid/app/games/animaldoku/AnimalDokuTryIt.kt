package com.quietgrid.app.games.animaldoku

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
import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.animaldoku_tryit_step_region
import com.quietgrid.shared.resources.animaldoku_tryit_step_touch
import com.quietgrid.shared.resources.animaldoku_tryit_wrong
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource

private const val TRY_IT_RESET_MS = 1400L

data class AnimalDokuTryItStep(
    val cell: Pair<Int, Int>,
    val context: Set<Pair<Int, Int>>,
    val lineRes: StringResource,
)

private val TRY_IT_PUZZLE = AnimalDokuPuzzleEntry(
    id = "try-it",
    size = 4,
    difficulty = Difficulty.EASY.key,
    regions = listOf(
        listOf(0, 0, 1, 1),
        listOf(0, 0, 1, 1),
        listOf(2, 2, 3, 3),
        listOf(2, 2, 3, 3),
    ),
    solution = listOf(1, 3, 0, 2),
)

private val TRY_IT_GIVEN = setOf(0 to 1, 2 to 0)

val ANIMALDOKU_TRY_IT_STEPS: List<AnimalDokuTryItStep> = listOf(
    AnimalDokuTryItStep(
        cell = 1 to 3,
        context = setOf(1 to 0, 1 to 1, 1 to 2, 0 to 1, 2 to 0),
        lineRes = Res.string.animaldoku_tryit_step_touch,
    ),
    AnimalDokuTryItStep(
        cell = 3 to 2,
        context = setOf(2 to 2, 2 to 3, 3 to 3, 1 to 3),
        lineRes = Res.string.animaldoku_tryit_step_region,
    ),
)

fun animalDokuTryItStart(): AnimalDokuSession {
    val session = createAnimalDokuSession(TRY_IT_PUZZLE)
    return session.copy(
        cells = session.cells.mapIndexed { r, line ->
            line.mapIndexed { c, cell -> if (r to c in TRY_IT_GIVEN) AnimalDokuCellState.LOCKED_CORRECT else cell }
        },
    )
}

fun animalDokuTryItCurrentStep(session: AnimalDokuSession): AnimalDokuTryItStep? =
    if (session.status != AnimalDokuStatus.PLAYING) {
        null
    } else {
        ANIMALDOKU_TRY_IT_STEPS.firstOrNull { session.cells[it.cell.first][it.cell.second] != AnimalDokuCellState.LOCKED_CORRECT }
    }

val AnimalDokuTryIt = TryItExample(firstLineRes = ANIMALDOKU_TRY_IT_STEPS.first().lineRes) { state -> AnimalDokuTryItBoard(state) }

@Composable
private fun AnimalDokuTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(animalDokuTryItStart()) }
    val step = animalDokuTryItCurrentStep(session)

    LaunchedEffect(session.status) {
        if (session.status == AnimalDokuStatus.LOST) {
            delay(TRY_IT_RESET_MS)
            session = animalDokuTryItStart()
            state.lineRes = ANIMALDOKU_TRY_IT_STEPS.first().lineRes
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        AnimalDokuGrid(
            size = TRY_IT_PUZZLE.size,
            regions = TRY_IT_PUZZLE.regions,
            cells = session.cells,
            onCellTap = { row, col ->
                applyAnimalDokuTap(session, row, col)?.let {
                    haptics.tapFeedback()
                    session = it
                }
            },
            onCellDrag = { markAll, visited -> applyAnimalDokuDrag(session, markAll, visited)?.let { session = it } },
            onCellDoubleTap = { row, col ->
                val result = applyAnimalDokuOpen(session, row, col)
                if (result != null) session = result.session
                when {
                    result == null -> Unit
                    !result.wasCorrect -> {
                        haptics.incorrectFeedback()
                        state.lineRes = Res.string.animaldoku_tryit_wrong
                    }
                    result.session.status == AnimalDokuStatus.WON -> {
                        haptics.correctFeedback()
                        state.markSolved()
                    }
                    else -> {
                        haptics.correctFeedback()
                        animalDokuTryItCurrentStep(result.session)?.let { state.lineRes = it.lineRes }
                    }
                }
            },
            hintHighlight = step?.let { AnimalDokuHintHighlight(focusCells = setOf(it.cell), unitCells = it.context) },
        )
    }
}
