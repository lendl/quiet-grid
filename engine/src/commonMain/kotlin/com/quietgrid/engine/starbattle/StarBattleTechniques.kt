package com.quietgrid.engine.starbattle

enum class StarBattleTechnique {
    FORCED_PLACEMENT, STRUCTURAL_CONFINEMENT, CONFINEMENT, COVER, TOUCH, PAIRING, TRIPLE_PAIRING, BLOCKS, CHAIN, LARGE_PAIRING, MIXED_COUNTING,
}

sealed class StarBattleStep {
    abstract val technique: StarBattleTechnique

    data class Placement(val cells: List<Pair<Int, Int>>, override val technique: StarBattleTechnique) : StarBattleStep()

    data class Elimination(
        val cells: List<Pair<Int, Int>>,
        override val technique: StarBattleTechnique,
        val chainDepth: Int = 0,
    ) : StarBattleStep()
}

fun findForcedPlacement(state: StarBattleSolverState): StarBattleStep.Placement? {
    for (region in 0 until state.size) {
        val remaining = state.regionRemaining(region)
        if (remaining <= 0) continue
        val cells = state.candidatesInRegion(region)
        if (cells.size == remaining) return StarBattleStep.Placement(cells, StarBattleTechnique.FORCED_PLACEMENT)
    }
    for (row in 0 until state.size) {
        val remaining = state.rowRemaining(row)
        if (remaining <= 0) continue
        val cells = state.candidatesInRow(row)
        if (cells.size == remaining) return StarBattleStep.Placement(cells, StarBattleTechnique.FORCED_PLACEMENT)
    }
    for (col in 0 until state.size) {
        val remaining = state.colRemaining(col)
        if (remaining <= 0) continue
        val cells = state.candidatesInCol(col)
        if (cells.size == remaining) return StarBattleStep.Placement(cells, StarBattleTechnique.FORCED_PLACEMENT)
    }
    return null
}

private fun regionCellsRaw(regionOf: List<List<Int>>, size: Int, region: Int): List<Pair<Int, Int>> =
    (0 until size).flatMap { r -> (0 until size).mapNotNull { c -> if (regionOf[r][c] == region) r to c else null } }

private fun rowIsMonochrome(regionOf: List<List<Int>>, size: Int, row: Int): Boolean =
    (1 until size).all { c -> regionOf[row][c] == regionOf[row][0] }

private fun colIsMonochrome(regionOf: List<List<Int>>, size: Int, col: Int): Boolean =
    (1 until size).all { r -> regionOf[r][col] == regionOf[0][col] }

fun findConfinement(state: StarBattleSolverState): StarBattleStep.Elimination? {
    val size = state.size

    for (region in 0 until size) {
        val remaining = state.regionRemaining(region)
        if (remaining <= 0) continue
        val cells = state.candidatesInRegion(region)
        if (cells.isEmpty()) continue

        val rows = cells.map { it.first }.toSet()
        if (rows.size == 1 && state.rowRemaining(rows.first()) == remaining) {
            val toEliminate = state.candidatesInRow(rows.first()).filter { state.regionOf[it.first][it.second] != region }
            if (toEliminate.isNotEmpty()) {
                val structural = regionCellsRaw(state.regionOf, size, region).all { it.first == rows.first() }
                val technique = if (structural) StarBattleTechnique.STRUCTURAL_CONFINEMENT else StarBattleTechnique.CONFINEMENT
                return StarBattleStep.Elimination(toEliminate, technique)
            }
        }

        val cols = cells.map { it.second }.toSet()
        if (cols.size == 1 && state.colRemaining(cols.first()) == remaining) {
            val toEliminate = state.candidatesInCol(cols.first()).filter { state.regionOf[it.first][it.second] != region }
            if (toEliminate.isNotEmpty()) {
                val structural = regionCellsRaw(state.regionOf, size, region).all { it.second == cols.first() }
                val technique = if (structural) StarBattleTechnique.STRUCTURAL_CONFINEMENT else StarBattleTechnique.CONFINEMENT
                return StarBattleStep.Elimination(toEliminate, technique)
            }
        }
    }

    for (row in 0 until size) {
        val remaining = state.rowRemaining(row)
        if (remaining <= 0) continue
        val cells = state.candidatesInRow(row)
        if (cells.isEmpty()) continue
        val regions = cells.map { state.regionOf[it.first][it.second] }.toSet()
        if (regions.size == 1 && state.regionRemaining(regions.first()) == remaining) {
            val toEliminate = state.candidatesInRegion(regions.first()).filter { it.first != row }
            if (toEliminate.isNotEmpty()) {
                val structural = rowIsMonochrome(state.regionOf, size, row)
                val technique = if (structural) StarBattleTechnique.STRUCTURAL_CONFINEMENT else StarBattleTechnique.CONFINEMENT
                return StarBattleStep.Elimination(toEliminate, technique)
            }
        }
    }

    for (col in 0 until size) {
        val remaining = state.colRemaining(col)
        if (remaining <= 0) continue
        val cells = state.candidatesInCol(col)
        if (cells.isEmpty()) continue
        val regions = cells.map { state.regionOf[it.first][it.second] }.toSet()
        if (regions.size == 1 && state.regionRemaining(regions.first()) == remaining) {
            val toEliminate = state.candidatesInRegion(regions.first()).filter { it.second != col }
            if (toEliminate.isNotEmpty()) {
                val structural = colIsMonochrome(state.regionOf, size, col)
                val technique = if (structural) StarBattleTechnique.STRUCTURAL_CONFINEMENT else StarBattleTechnique.CONFINEMENT
                return StarBattleStep.Elimination(toEliminate, technique)
            }
        }
    }

    return null
}

private fun List<Int>.combinationsOfSize(k: Int): List<List<Int>> {
    if (k > size) return emptyList()
    val result = mutableListOf<List<Int>>()
    fun recurse(start: Int, current: MutableList<Int>) {
        if (current.size == k) {
            result.add(current.toList())
            return
        }
        for (i in start until size) {
            current.add(this[i])
            recurse(i + 1, current)
            current.removeAt(current.size - 1)
        }
    }
    recurse(0, mutableListOf())
    return result
}

fun findPairing(
    state: StarBattleSolverState,
    groupSize: Int,
    technique: StarBattleTechnique = StarBattleTechnique.PAIRING,
): StarBattleStep.Elimination? {
    val size = state.size
    val regionRows = IntArray(size)
    val regionCols = IntArray(size)
    val rowRegions = IntArray(size)
    val colRegions = IntArray(size)
    for (row in 0 until size) for (col in 0 until size) {
        if (!state.isCandidate(row, col)) continue
        val region = state.regionOf[row][col]
        regionRows[region] = regionRows[region] or (1 shl row)
        regionCols[region] = regionCols[region] or (1 shl col)
        rowRegions[row] = rowRegions[row] or (1 shl region)
        colRegions[col] = colRegions[col] or (1 shl region)
    }

    fun remainingIn(mask: Int, remaining: (Int) -> Int): Int {
        var total = 0
        for (i in 0 until size) if (mask and (1 shl i) != 0) total += remaining(i)
        return total
    }

    fun candidatesWhere(predicate: (Int, Int) -> Boolean): List<Pair<Int, Int>> {
        val cells = mutableListOf<Pair<Int, Int>>()
        for (row in 0 until size) for (col in 0 until size) {
            if (state.isCandidate(row, col) && predicate(row, col)) cells.add(row to col)
        }
        return cells
    }

    val openRegions = (0 until size).filter { regionRows[it] != 0 && state.regionRemaining(it) > 0 }
    val regionCombos = openRegions.combinationsOfSize(groupSize)
    for (combo in regionCombos) {
        val regionMask = combo.fold(0) { mask, region -> mask or (1 shl region) }
        val need = combo.sumOf { state.regionRemaining(it) }
        val rows = combo.fold(0) { mask, region -> mask or regionRows[region] }
        if (rows.countOneBits() <= groupSize && remainingIn(rows, state::rowRemaining) == need) {
            val toEliminate = candidatesWhere { row, col -> rows and (1 shl row) != 0 && regionMask and (1 shl state.regionOf[row][col]) == 0 }
            if (toEliminate.isNotEmpty()) return StarBattleStep.Elimination(toEliminate, technique)
        }
        val cols = combo.fold(0) { mask, region -> mask or regionCols[region] }
        if (cols.countOneBits() <= groupSize && remainingIn(cols, state::colRemaining) == need) {
            val toEliminate = candidatesWhere { row, col -> cols and (1 shl col) != 0 && regionMask and (1 shl state.regionOf[row][col]) == 0 }
            if (toEliminate.isNotEmpty()) return StarBattleStep.Elimination(toEliminate, technique)
        }
    }

    for (combo in (0 until size).filter { rowRegions[it] != 0 && state.rowRemaining(it) > 0 }.combinationsOfSize(groupSize)) {
        val rowMask = combo.fold(0) { mask, row -> mask or (1 shl row) }
        val regions = combo.fold(0) { mask, row -> mask or rowRegions[row] }
        if (regions.countOneBits() <= groupSize && remainingIn(regions, state::regionRemaining) == combo.sumOf { state.rowRemaining(it) }) {
            val toEliminate = candidatesWhere { row, col -> rowMask and (1 shl row) == 0 && regions and (1 shl state.regionOf[row][col]) != 0 }
            if (toEliminate.isNotEmpty()) return StarBattleStep.Elimination(toEliminate, technique)
        }
    }
    for (combo in (0 until size).filter { colRegions[it] != 0 && state.colRemaining(it) > 0 }.combinationsOfSize(groupSize)) {
        val colMask = combo.fold(0) { mask, col -> mask or (1 shl col) }
        val regions = combo.fold(0) { mask, col -> mask or colRegions[col] }
        if (regions.countOneBits() <= groupSize && remainingIn(regions, state::regionRemaining) == combo.sumOf { state.colRemaining(it) }) {
            val toEliminate = candidatesWhere { row, col -> colMask and (1 shl col) == 0 && regions and (1 shl state.regionOf[row][col]) != 0 }
            if (toEliminate.isNotEmpty()) return StarBattleStep.Elimination(toEliminate, technique)
        }
    }

    return null
}

internal fun canHoldStars(cells: List<Pair<Int, Int>>, stars: Int): Boolean {
    if (stars <= 0) return true
    if (cells.size < stars) return false
    for (i in cells.indices) {
        val (row, col) = cells[i]
        val rest = cells.subList(i + 1, cells.size).filter { (r, c) -> kotlin.math.abs(r - row) > 1 || kotlin.math.abs(c - col) > 1 }
        if (canHoldStars(rest, stars - 1)) return true
    }
    return false
}

private fun maskCanHoldStars(mask: Int, stars: Int): Boolean {
    if (stars <= 0) return true
    var placed = 0
    var remaining = mask
    while (remaining != 0) {
        val position = remaining.countTrailingZeroBits()
        placed++
        if (placed >= stars) return true
        remaining = remaining and ((1 shl (position + 2)) - 1).inv()
    }
    return false
}

private fun hasContradiction(state: StarBattleSolverState): Boolean {
    val size = state.size
    val rowMasks = IntArray(size)
    val colMasks = IntArray(size)
    val regionCells = Array(size) { mutableListOf<Pair<Int, Int>>() }
    for (row in 0 until size) for (col in 0 until size) {
        if (!state.isCandidate(row, col)) continue
        rowMasks[row] = rowMasks[row] or (1 shl col)
        colMasks[col] = colMasks[col] or (1 shl row)
        regionCells[state.regionOf[row][col]].add(row to col)
    }
    for (region in 0 until size) {
        val remaining = state.regionRemaining(region)
        if (remaining > 0 && !canHoldStars(regionCells[region], remaining)) return true
    }
    for (line in 0 until size) {
        if (!maskCanHoldStars(rowMasks[line], state.rowRemaining(line))) return true
        if (!maskCanHoldStars(colMasks[line], state.colRemaining(line))) return true
    }
    if (state.k >= 2) {
        for (line in 0 until size - 1) {
            val rowsNeed = state.rowRemaining(line) + state.rowRemaining(line + 1)
            if (!maskCanHoldStars(rowMasks[line] or rowMasks[line + 1], rowsNeed)) return true
            val colsNeed = state.colRemaining(line) + state.colRemaining(line + 1)
            if (!maskCanHoldStars(colMasks[line] or colMasks[line + 1], colsNeed)) return true
        }
    }
    return false
}

private fun leavesUnitShortOfCells(state: StarBattleSolverState): Boolean {
    for (unit in 0 until state.size) {
        if (state.candidatesInRegion(unit).size < state.regionRemaining(unit)) return true
        if (state.candidatesInRow(unit).size < state.rowRemaining(unit)) return true
        if (state.candidatesInCol(unit).size < state.colRemaining(unit)) return true
    }
    return false
}

fun findCoverElimination(state: StarBattleSolverState): StarBattleStep.Elimination? {
    for (region in 0 until state.size) {
        if (state.regionRemaining(region) <= 0) continue
        for ((row, col) in state.candidatesInRegion(region)) {
            val hypothesis = state.copy()
            hypothesis.place(row, col)
            if (leavesUnitShortOfCells(hypothesis)) return StarBattleStep.Elimination(listOf(row to col), StarBattleTechnique.COVER)
        }
    }
    return null
}

fun findTouchElimination(state: StarBattleSolverState): StarBattleStep.Elimination? {
    for (region in 0 until state.size) {
        if (state.regionRemaining(region) <= 0) continue
        for ((row, col) in state.candidatesInRegion(region)) {
            val hypothesis = state.copy()
            hypothesis.place(row, col)
            if (hasContradiction(hypothesis)) return StarBattleStep.Elimination(listOf(row to col), StarBattleTechnique.TOUCH)
        }
    }
    return null
}

fun findChainContradiction(state: StarBattleSolverState, maxDepth: Int): StarBattleStep.Elimination? {
    var best: StarBattleStep.Elimination? = null
    for (region in 0 until state.size) {
        if (state.regionRemaining(region) <= 0) continue
        for ((row, col) in state.candidatesInRegion(region)) {
            val limit = best?.let { it.chainDepth - 1 } ?: maxDepth
            val depth = whatIfBreakDepth(state, row, col, limit) ?: continue
            best = StarBattleStep.Elimination(listOf(row to col), StarBattleTechnique.CHAIN, chainDepth = depth)
            if (depth <= 1) return best
        }
    }
    return best
}

private fun whatIfBreakDepth(state: StarBattleSolverState, row: Int, col: Int, maxDepth: Int): Int? {
    val hypothesis = state.copy()
    hypothesis.place(row, col)
    if (hasContradiction(hypothesis)) return 0
    var forced = 0
    while (forced < maxDepth) {
        val move = findForcedPlacement(hypothesis) ?: return null
        for ((r, c) in move.cells) {
            if (!hypothesis.isCandidate(r, c)) return forced
            hypothesis.place(r, c)
            forced++
            if (hasContradiction(hypothesis)) return forced
            if (forced >= maxDepth) return null
        }
    }
    return null
}

fun starBattleSearchWidth(state: StarBattleSolverState): Int {
    var width = Int.MAX_VALUE
    for (unit in 0 until state.size) {
        if (state.regionRemaining(unit) > 0) width = minOf(width, state.candidatesInRegion(unit).size)
        if (state.rowRemaining(unit) > 0) width = minOf(width, state.candidatesInRow(unit).size)
        if (state.colRemaining(unit) > 0) width = minOf(width, state.candidatesInCol(unit).size)
    }
    return if (width == Int.MAX_VALUE) 0 else width
}

private data class BlockWindow(val top: Int, val left: Int) {
    fun contains(cell: Pair<Int, Int>): Boolean = cell.first - top in 0..1 && cell.second - left in 0..1
    fun cells(): List<Pair<Int, Int>> = listOf(top to left, top to left + 1, top + 1 to left, top + 1 to left + 1)
}

private fun touchesAll(cell: Pair<Int, Int>, targets: List<Pair<Int, Int>>): Boolean =
    targets.all { (r, c) -> kotlin.math.abs(r - cell.first) <= 1 && kotlin.math.abs(c - cell.second) <= 1 }

private fun blockCoverDeduction(
    state: StarBattleSolverState,
    unitCells: List<Pair<Int, Int>>,
    windows: List<BlockWindow>,
): StarBattleStep? {
    val unitSet = unitCells.toHashSet()
    val exclusive = windows.map { window ->
        unitCells.filter { cell -> window.contains(cell) && windows.count { it.contains(cell) } == 1 }
    }
    exclusive.firstOrNull { it.size == 1 }?.let { return StarBattleStep.Placement(it, StarBattleTechnique.BLOCKS) }
    val out = LinkedHashSet<Pair<Int, Int>>()
    unitCells.filter { cell -> windows.count { it.contains(cell) } > 1 }.forEach { out.add(it) }
    windows.forEachIndexed { index, window ->
        window.cells().filter { (r, c) -> r < state.size && c < state.size && state.isCandidate(r, c) && (r to c) !in unitSet }
            .forEach { out.add(it) }
        val stars = exclusive[index]
        if (stars.isEmpty()) return@forEachIndexed
        for (r in (stars.minOf { it.first } - 1)..(stars.maxOf { it.first } + 1)) {
            for (c in (stars.minOf { it.second } - 1)..(stars.maxOf { it.second } + 1)) {
                if (r !in 0 until state.size || c !in 0 until state.size) continue
                val cell = r to c
                if (cell in stars || !state.isCandidate(r, c)) continue
                if (touchesAll(cell, stars)) out.add(cell)
            }
        }
    }
    return if (out.isEmpty()) null else StarBattleStep.Elimination(out.toList(), StarBattleTechnique.BLOCKS)
}

private fun findBlockCover(state: StarBattleSolverState, unitCells: List<Pair<Int, Int>>, need: Int): StarBattleStep? {
    if (need <= 0 || unitCells.isEmpty() || unitCells.size > 4 * need) return null
    val chosen = mutableListOf<BlockWindow>()
    fun search(): StarBattleStep? {
        val uncovered = unitCells.firstOrNull { cell -> chosen.none { it.contains(cell) } }
            ?: return if (chosen.size == need) blockCoverDeduction(state, unitCells, chosen) else null
        if (chosen.size == need) return null
        for (top in uncovered.first - 1..uncovered.first) {
            for (left in uncovered.second - 1..uncovered.second) {
                if (top !in 0..state.size - 2 || left !in 0..state.size - 2) continue
                chosen.add(BlockWindow(top, left))
                val found = search()
                chosen.removeAt(chosen.size - 1)
                if (found != null) return found
            }
        }
        return null
    }
    return search()
}

fun findBlocks(state: StarBattleSolverState): StarBattleStep? {
    val size = state.size
    for (region in 0 until size) {
        findBlockCover(state, state.candidatesInRegion(region), state.regionRemaining(region))?.let { return it }
    }
    for (line in 0 until size) {
        findBlockCover(state, state.candidatesInRow(line), state.rowRemaining(line))?.let { return it }
        findBlockCover(state, state.candidatesInCol(line), state.colRemaining(line))?.let { return it }
    }
    for (line in 0 until size - 1) {
        val rows = state.candidatesInRow(line) + state.candidatesInRow(line + 1)
        findBlockCover(state, rows, state.rowRemaining(line) + state.rowRemaining(line + 1))?.let { return it }
        val cols = state.candidatesInCol(line) + state.candidatesInCol(line + 1)
        findBlockCover(state, cols, state.colRemaining(line) + state.colRemaining(line + 1))?.let { return it }
    }
    return null
}

private fun starCapacity(cells: List<Pair<Int, Int>>, cap: Int): Int {
    var stars = minOf(cap, cells.size)
    while (stars > 0 && !canHoldStars(cells, stars)) stars--
    return stars
}

private fun findMixedCountInBand(state: StarBattleSolverState, first: Int, last: Int, byRow: Boolean): StarBattleStep.Elimination? {
    val size = state.size
    fun lineOf(cell: Pair<Int, Int>) = if (byRow) cell.first else cell.second
    val need = (first..last).sumOf { if (byRow) state.rowRemaining(it) else state.colRemaining(it) }
    var inside = 0
    val partial = mutableListOf<Int>()
    val regionCells = (0 until size).map { state.candidatesInRegion(it) }
    for (region in 0 until size) {
        val cells = regionCells[region]
        if (state.regionRemaining(region) <= 0 || cells.isEmpty()) continue
        val inBand = cells.count { lineOf(it) in first..last }
        when (inBand) {
            0 -> Unit
            cells.size -> inside += state.regionRemaining(region)
            else -> partial += region
        }
    }
    val leftover = need - inside
    if (partial.isEmpty() || leftover < 0) return null
    val maxIn = partial.associateWith { region ->
        starCapacity(regionCells[region].filter { lineOf(it) in first..last }, state.regionRemaining(region))
    }
    val out = mutableListOf<Pair<Int, Int>>()
    if (leftover == 0) {
        partial.forEach { region -> out += regionCells[region].filter { lineOf(it) in first..last } }
    } else if (maxIn.values.sum() == leftover) {
        partial.filter { maxIn.getValue(it) == state.regionRemaining(it) }
            .forEach { region -> out += regionCells[region].filter { lineOf(it) !in first..last } }
    }
    return if (out.isEmpty()) null else StarBattleStep.Elimination(out, StarBattleTechnique.MIXED_COUNTING)
}

fun findMixedCounting(state: StarBattleSolverState): StarBattleStep.Elimination? {
    for (length in 1 until state.size) {
        for (first in 0..state.size - length) {
            val last = first + length - 1
            findMixedCountInBand(state, first, last, byRow = true)?.let { return it }
            findMixedCountInBand(state, first, last, byRow = false)?.let { return it }
        }
    }
    return null
}
