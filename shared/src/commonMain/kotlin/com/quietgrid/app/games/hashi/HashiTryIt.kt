package com.quietgrid.app.games.hashi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.ui.components.TryItExample
import com.quietgrid.app.ui.components.TryItState
import com.quietgrid.app.ui.components.rememberHapticController
import com.quietgrid.engine.hashi.HashiBridge
import com.quietgrid.engine.hashi.HashiIsland
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.hashi_tryit_step_double
import com.quietgrid.shared.resources.hashi_tryit_step_single
import org.jetbrains.compose.resources.StringResource

data class HashiTryItStep(val bridge: HashiBridge, val lineRes: StringResource)

private val TRY_IT_PUZZLE = HashiPuzzleEntry(
    id = "try-it",
    rows = 3,
    cols = 3,
    difficulty = Difficulty.EASY.key,
    islands = listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 3), HashiIsland(2, 2, 2)),
    solution = listOf(HashiBridge(0, 1, 1), HashiBridge(1, 2, 2)),
)

val HASHI_TRY_IT_STEPS: List<HashiTryItStep> = listOf(
    HashiTryItStep(HashiBridge(0, 1, 1), Res.string.hashi_tryit_step_single),
    HashiTryItStep(HashiBridge(1, 2, 2), Res.string.hashi_tryit_step_double),
)

fun hashiTryItStart(): HashiSession = createHashiSession(TRY_IT_PUZZLE)

fun hashiTryItCurrentStep(session: HashiSession): HashiTryItStep? =
    if (session.status != HashiStatus.PLAYING) {
        null
    } else {
        HASHI_TRY_IT_STEPS.firstOrNull { step ->
            session.bridges[session.board.edgeIndex(step.bridge.from, step.bridge.to)] != step.bridge.count
        }
    }

val HashiTryIt = TryItExample(firstLineRes = HASHI_TRY_IT_STEPS.first().lineRes) { state -> HashiTryItBoard(state) }

@Composable
private fun HashiTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(hashiTryItStart()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var lastTap by remember { mutableStateOf<HashiTapEvent?>(null) }
    var tapSeq by remember { mutableIntStateOf(0) }
    val step = hashiTryItCurrentStep(session)

    fun build(edge: Int) {
        selected = null
        when (val outcome = applyHashiTap(session, edge)) {
            null -> Unit
            HashiTapOutcome.Blocked -> {
                haptics.incorrectFeedback()
                lastTap = HashiTapEvent(++tapSeq, edge, blocked = true)
            }
            is HashiTapOutcome.Changed -> {
                lastTap = HashiTapEvent(++tapSeq, edge, blocked = false)
                session = outcome.session
                if (outcome.session.status == HashiStatus.WON) {
                    haptics.correctFeedback()
                    state.markSolved()
                } else {
                    haptics.tapFeedback()
                    hashiTryItCurrentStep(outcome.session)?.let { state.lineRes = it.lineRes }
                }
            }
        }
    }

    fun perform(action: HashiTapAction) {
        when (action) {
            HashiTapAction.Clear -> selected = null
            is HashiTapAction.Select -> selected = action.island
            is HashiTapAction.Bridge -> build(action.edge)
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        HashiGrid(
            board = session.board,
            bridges = session.bridges,
            islandStates = hashiIslandStates(session),
            highlight = step?.let { HashiHighlight(session.board.edgeIndex(it.bridge.from, it.bridge.to), it.bridge.count, isMistake = false) },
            lastTap = lastTap,
            selectedIsland = selected,
            onIslandTap = { island -> perform(hashiIslandTapAction(session.board, selected, island)) },
            onGapTap = { edge -> perform(hashiGapTapAction(selected, edge)) },
            onSwipe = { edge -> build(edge) },
            onEmptyTap = { selected = null },
        )
    }
}
