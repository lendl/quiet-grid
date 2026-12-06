package com.quietgrid.app.games.hashi

import com.quietgrid.engine.hashi.HASHI_MAX_BRIDGES_PER_EDGE
import com.quietgrid.engine.hashi.HashiBoard
import com.quietgrid.engine.hashi.findHashiHint
import com.quietgrid.engine.hashi.hashiBridgesCross
import com.quietgrid.engine.hashi.hashiIslandTotals
import com.quietgrid.engine.hashi.isHashiSolved
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sign

enum class HashiIslandState { OPEN, COMPLETE, OVERFULL }

sealed interface HashiTapOutcome {
    data class Changed(val session: HashiSession) : HashiTapOutcome
    data object Blocked : HashiTapOutcome
}

fun applyHashiTap(session: HashiSession, edge: Int): HashiTapOutcome? {
    if (session.status != HashiStatus.PLAYING) return null
    val counts = session.bridges.toIntArray()
    val next = (counts[edge] + 1) % (HASHI_MAX_BRIDGES_PER_EDGE + 1)
    if (counts[edge] == 0 && hashiBridgesCross(session.board, counts, edge)) return HashiTapOutcome.Blocked
    counts[edge] = next
    val solved = isHashiSolved(session.board, counts)
    return HashiTapOutcome.Changed(
        session.copy(
            bridges = counts.toList(),
            highlight = null,
            status = if (solved) HashiStatus.WON else HashiStatus.PLAYING,
        ),
    )
}

fun applyHashiHint(session: HashiSession): HashiSession? {
    if (session.status != HashiStatus.PLAYING) return null
    val hint = findHashiHint(session.puzzle, session.bridges.toIntArray()) ?: return null
    return session.copy(
        hintsUsed = session.hintsUsed + 1,
        highlight = HashiHighlight(hint.edge, hint.count, hint.isMistake),
    )
}

fun hashiIslandStates(session: HashiSession): List<HashiIslandState> {
    val totals = hashiIslandTotals(session.board, session.bridges.toIntArray())
    return session.board.islands.mapIndexed { index, island ->
        when {
            totals[index] > island.count -> HashiIslandState.OVERFULL
            totals[index] == island.count -> HashiIslandState.COMPLETE
            else -> HashiIslandState.OPEN
        }
    }
}

data class HashiPress(val island: Int, val moved: Boolean, val edge: Int?)

data class HashiFocus(val active: Int?, val target: Int?)

sealed interface HashiIslandTapAction {
    data class Select(val island: Int) : HashiIslandTapAction
    data object Clear : HashiIslandTapAction
    data class Bridge(val edge: Int) : HashiIslandTapAction
}

fun hashiIslandTapAction(board: HashiBoard, selected: Int?, tapped: Int): HashiIslandTapAction {
    if (selected == tapped) return HashiIslandTapAction.Clear
    val edge = selected?.let { board.edgeIndex(it, tapped) } ?: -1
    return if (edge >= 0) HashiIslandTapAction.Bridge(edge) else HashiIslandTapAction.Select(tapped)
}

fun hashiDragEdge(board: HashiBoard, from: Int, dx: Float, dy: Float): Int? {
    val horizontal = abs(dx) >= abs(dy)
    val step = (if (horizontal) dx else dy).sign.toInt()
    if (step == 0) return null
    val origin = board.islands[from]
    return board.edgesOfIsland[from].firstOrNull { edge ->
        val other = board.islands[board.otherEnd(edge, from)]
        val delta = if (horizontal) other.col - origin.col else other.row - origin.row
        board.edges[edge].horizontal == horizontal && delta.sign == step
    }
}

fun hashiFocus(board: HashiBoard, selected: Int?, press: HashiPress?): HashiFocus = when {
    press == null -> HashiFocus(active = selected, target = null)
    !press.moved && selected != null && selected != press.island && board.edgeIndex(selected, press.island) >= 0 ->
        HashiFocus(active = selected, target = press.island)
    else -> HashiFocus(
        active = press.island,
        target = press.edge?.takeIf { press.moved }?.let { board.otherEnd(it, press.island) },
    )
}

fun resolveHashiIsland(board: HashiBoard, tapRow: Float, tapCol: Float, radiusCells: Float): Int? {
    var best: Int? = null
    var bestDistance = Float.MAX_VALUE
    board.islands.forEachIndexed { index, island ->
        val distance = hypot(tapRow - (island.row + 0.5f), tapCol - (island.col + 0.5f))
        if (distance <= radiusCells && distance < bestDistance) {
            best = index
            bestDistance = distance
        }
    }
    return best
}

fun resolveHashiTap(board: HashiBoard, tapRow: Float, tapCol: Float, toleranceCells: Float): Int? {
    var best: Int? = null
    var bestDistance = Float.MAX_VALUE
    board.edges.forEachIndexed { index, edge ->
        val a = board.islands[edge.a]
        val b = board.islands[edge.b]
        val distance = if (edge.horizontal) {
            val start = minOf(a.col, b.col) + 0.5f
            val end = maxOf(a.col, b.col) + 0.5f
            if (tapCol <= start + 0.35f || tapCol >= end - 0.35f) return@forEachIndexed
            abs(tapRow - (a.row + 0.5f))
        } else {
            val start = minOf(a.row, b.row) + 0.5f
            val end = maxOf(a.row, b.row) + 0.5f
            if (tapRow <= start + 0.35f || tapRow >= end - 0.35f) return@forEachIndexed
            abs(tapCol - (a.col + 0.5f))
        }
        if (distance <= toleranceCells && distance < bestDistance) {
            best = index
            bestDistance = distance
        }
    }
    return best
}
