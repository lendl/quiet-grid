package com.quietgrid.app.games.links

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
import com.quietgrid.engine.links.LinksPuzzleEntry
import com.quietgrid.engine.links.LinksStroke
import com.quietgrid.engine.links.extendLinksStroke
import com.quietgrid.engine.links.isLinksPairConnected
import com.quietgrid.engine.links.linksConnectedCount
import com.quietgrid.engine.links.linksStrokePaths
import com.quietgrid.engine.links.startLinksStroke
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.links_tryit_step_connect
import com.quietgrid.shared.resources.links_tryit_step_fill

enum class LinksTryItStep { CONNECT, FILL }

val LINKS_TRY_IT_PUZZLE = LinksPuzzleEntry(
    id = "tryit",
    size = 3,
    difficulty = Difficulty.EASY.key,
    endpoints = listOf(listOf(0, 2), listOf(3, 6)),
    solution = listOf(listOf(0, 1, 2), listOf(3, 4, 5, 8, 7, 6)),
)

fun linksTryItCurrentStep(session: LinksSession): LinksTryItStep? = when {
    session.status == LinksStatus.WON -> null
    !isLinksPairConnected(session.puzzle, session.paths, 0) -> LinksTryItStep.CONNECT
    else -> LinksTryItStep.FILL
}

private fun LinksTryItStep.lineRes() = when (this) {
    LinksTryItStep.CONNECT -> Res.string.links_tryit_step_connect
    LinksTryItStep.FILL -> Res.string.links_tryit_step_fill
}

val LinksTryIt = TryItExample(firstLineRes = Res.string.links_tryit_step_connect) { state -> LinksTryItBoard(state) }

@Composable
private fun LinksTryItBoard(state: TryItState) {
    val haptics = rememberHapticController()
    var session by remember { mutableStateOf(createLinksSession(LINKS_TRY_IT_PUZZLE)) }
    var stroke by remember { mutableStateOf<LinksStroke?>(null) }

    fun finishStroke() {
        val current = stroke ?: return
        stroke = null
        val before = linksConnectedCount(session.puzzle, session.paths)
        val next = commitLinksStroke(session, current)
        if (next == session) return
        session = next
        val step = linksTryItCurrentStep(next)
        if (step == null) {
            haptics.correctFeedback()
            state.markSolved()
            return
        }
        if (linksConnectedCount(next.puzzle, next.paths) > before) haptics.tapFeedback()
        state.lineRes = step.lineRes()
    }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        LinksGrid(
            puzzle = session.puzzle,
            paths = stroke?.let { linksStrokePaths(it) } ?: session.paths,
            activeColor = stroke?.color,
            onDragStart = { cell ->
                if (session.status == LinksStatus.PLAYING) {
                    stroke = startLinksStroke(session.puzzle, session.paths, cell)
                }
            },
            onDragMove = { cell ->
                stroke = stroke?.let { extendLinksStroke(session.puzzle, it, cell) }
            },
            onDragEnd = { finishStroke() },
            onDragCancel = { stroke = null },
        )
    }
}
