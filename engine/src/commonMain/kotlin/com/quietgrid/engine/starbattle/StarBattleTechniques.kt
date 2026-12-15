package com.quietgrid.engine.starbattle

enum class StarBattleTechnique {
    FORCED_PLACEMENT, STRUCTURAL_CONFINEMENT, CONFINEMENT, COVER, TOUCH, PAIRING, TRIPLE_PAIRING, BLOCKS, CHAIN, LARGE_PAIRING, MIXED_COUNTING,
}

sealed class StarBattleStep {
    abstract val technique: StarBattleTechnique
    abstract val cells: List<Pair<Int, Int>>

    data class Placement(
        override val cells: List<Pair<Int, Int>>,
        override val technique: StarBattleTechnique,
        val units: List<StarBattleUnit>,
        val blocks: StarBattleBlocks? = null,
    ) : StarBattleStep()

    data class Elimination(
        override val cells: List<Pair<Int, Int>>,
        override val technique: StarBattleTechnique,
        val chainDepth: Int = 0,
        val sources: List<StarBattleUnit> = emptyList(),
        val targets: List<StarBattleUnit> = emptyList(),
        val contradiction: StarBattleContradiction? = null,
        val forced: List<StarBattleChainLink> = emptyList(),
        val blocks: StarBattleBlocks? = null,
        val band: StarBattleBand? = null,
    ) : StarBattleStep()
}

fun StarBattleSolverState.apply(step: StarBattleStep) {
    when (step) {
        is StarBattleStep.Placement -> step.cells.forEach { (r, c) -> place(r, c) }
        is StarBattleStep.Elimination -> step.cells.forEach { (r, c) -> eliminated[r][c] = true }
    }
}

fun findForcedPlacement(state: StarBattleSolverState): StarBattleStep.Placement? {
    for (region in 0 until state.size) {
        val remaining = state.regionRemaining(region)
        if (remaining <= 0) continue
        val cells = state.candidatesInRegion(region)
        if (cells.size == remaining) return StarBattleStep.Placement(cells, StarBattleTechnique.FORCED_PLACEMENT, listOf(regionUnit(region)))
    }
    for (row in 0 until state.size) {
        val remaining = state.rowRemaining(row)
        if (remaining <= 0) continue
        val cells = state.candidatesInRow(row)
        if (cells.size == remaining) return StarBattleStep.Placement(cells, StarBattleTechnique.FORCED_PLACEMENT, listOf(rowUnit(row)))
    }
    for (col in 0 until state.size) {
        val remaining = state.colRemaining(col)
        if (remaining <= 0) continue
        val cells = state.candidatesInCol(col)
        if (cells.size == remaining) return StarBattleStep.Placement(cells, StarBattleTechnique.FORCED_PLACEMENT, listOf(columnUnit(col)))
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
                return StarBattleStep.Elimination(toEliminate, technique, sources = listOf(regionUnit(region)), targets = listOf(rowUnit(rows.first())))
            }
        }

        val cols = cells.map { it.second }.toSet()
        if (cols.size == 1 && state.colRemaining(cols.first()) == remaining) {
            val toEliminate = state.candidatesInCol(cols.first()).filter { state.regionOf[it.first][it.second] != region }
            if (toEliminate.isNotEmpty()) {
                val structural = regionCellsRaw(state.regionOf, size, region).all { it.second == cols.first() }
                val technique = if (structural) StarBattleTechnique.STRUCTURAL_CONFINEMENT else StarBattleTechnique.CONFINEMENT
                return StarBattleStep.Elimination(toEliminate, technique, sources = listOf(regionUnit(region)), targets = listOf(columnUnit(cols.first())))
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
                return StarBattleStep.Elimination(toEliminate, technique, sources = listOf(rowUnit(row)), targets = listOf(regionUnit(regions.first())))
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
                return StarBattleStep.Elimination(toEliminate, technique, sources = listOf(columnUnit(col)), targets = listOf(regionUnit(regions.first())))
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
            if (toEliminate.isNotEmpty()) {
                return StarBattleStep.Elimination(toEliminate, technique, sources = combo.map(::regionUnit), targets = rows.maskIndices(size).map(::rowUnit))
            }
        }
        val cols = combo.fold(0) { mask, region -> mask or regionCols[region] }
        if (cols.countOneBits() <= groupSize && remainingIn(cols, state::colRemaining) == need) {
            val toEliminate = candidatesWhere { row, col -> cols and (1 shl col) != 0 && regionMask and (1 shl state.regionOf[row][col]) == 0 }
            if (toEliminate.isNotEmpty()) {
                return StarBattleStep.Elimination(toEliminate, technique, sources = combo.map(::regionUnit), targets = cols.maskIndices(size).map(::columnUnit))
            }
        }
    }

    for (combo in (0 until size).filter { rowRegions[it] != 0 && state.rowRemaining(it) > 0 }.combinationsOfSize(groupSize)) {
        val rowMask = combo.fold(0) { mask, row -> mask or (1 shl row) }
        val regions = combo.fold(0) { mask, row -> mask or rowRegions[row] }
        if (regions.countOneBits() <= groupSize && remainingIn(regions, state::regionRemaining) == combo.sumOf { state.rowRemaining(it) }) {
            val toEliminate = candidatesWhere { row, col -> rowMask and (1 shl row) == 0 && regions and (1 shl state.regionOf[row][col]) != 0 }
            if (toEliminate.isNotEmpty()) {
                return StarBattleStep.Elimination(toEliminate, technique, sources = combo.map(::rowUnit), targets = regions.maskIndices(size).map(::regionUnit))
            }
        }
    }
    for (combo in (0 until size).filter { colRegions[it] != 0 && state.colRemaining(it) > 0 }.combinationsOfSize(groupSize)) {
        val colMask = combo.fold(0) { mask, col -> mask or (1 shl col) }
        val regions = combo.fold(0) { mask, col -> mask or colRegions[col] }
        if (regions.countOneBits() <= groupSize && remainingIn(regions, state::regionRemaining) == combo.sumOf { state.colRemaining(it) }) {
            val toEliminate = candidatesWhere { row, col -> colMask and (1 shl col) == 0 && regions and (1 shl state.regionOf[row][col]) != 0 }
            if (toEliminate.isNotEmpty()) {
                return StarBattleStep.Elimination(toEliminate, technique, sources = combo.map(::columnUnit), targets = regions.maskIndices(size).map(::regionUnit))
            }
        }
    }

    return null
}

private fun Int.maskIndices(size: Int): List<Int> = (0 until size).filter { this and (1 shl it) != 0 }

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

private fun rowCellsOf(row: Int, mask: Int, size: Int): List<Pair<Int, Int>> = mask.maskIndices(size).map { col -> row to col }

private fun colCellsOf(col: Int, mask: Int, size: Int): List<Pair<Int, Int>> = mask.maskIndices(size).map { row -> row to col }

private fun contradictionOf(units: List<StarBattleUnit>, openCells: List<Pair<Int, Int>>, need: Int): StarBattleContradiction {
    val kind = if (openCells.size < need) StarBattleContradictionKind.TOO_FEW_CELLS else StarBattleContradictionKind.NO_ROOM
    return StarBattleContradiction(units, kind, openCells)
}

internal fun findContradiction(state: StarBattleSolverState): StarBattleContradiction? {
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
        if (remaining > 0 && !canHoldStars(regionCells[region], remaining)) {
            return contradictionOf(listOf(regionUnit(region)), regionCells[region], remaining)
        }
    }
    for (line in 0 until size) {
        if (!maskCanHoldStars(rowMasks[line], state.rowRemaining(line))) {
            return contradictionOf(listOf(rowUnit(line)), rowCellsOf(line, rowMasks[line], size), state.rowRemaining(line))
        }
        if (!maskCanHoldStars(colMasks[line], state.colRemaining(line))) {
            return contradictionOf(listOf(columnUnit(line)), colCellsOf(line, colMasks[line], size), state.colRemaining(line))
        }
    }
    if (state.k >= 2) {
        for (line in 0 until size - 1) {
            val rowsNeed = state.rowRemaining(line) + state.rowRemaining(line + 1)
            if (!maskCanHoldStars(rowMasks[line] or rowMasks[line + 1], rowsNeed)) {
                val open = rowCellsOf(line, rowMasks[line], size) + rowCellsOf(line + 1, rowMasks[line + 1], size)
                return contradictionOf(listOf(rowUnit(line), rowUnit(line + 1)), open, rowsNeed)
            }
            val colsNeed = state.colRemaining(line) + state.colRemaining(line + 1)
            if (!maskCanHoldStars(colMasks[line] or colMasks[line + 1], colsNeed)) {
                val open = colCellsOf(line, colMasks[line], size) + colCellsOf(line + 1, colMasks[line + 1], size)
                return contradictionOf(listOf(columnUnit(line), columnUnit(line + 1)), open, colsNeed)
            }
        }
    }
    return null
}

private fun shortOfCells(state: StarBattleSolverState, unit: StarBattleUnit): StarBattleContradiction? {
    val open = state.candidatesIn(unit)
    return if (open.size < state.remainingIn(unit)) StarBattleContradiction(listOf(unit), StarBattleContradictionKind.TOO_FEW_CELLS, open) else null
}

private fun findUnitShortOfCells(state: StarBattleSolverState): StarBattleContradiction? {
    for (unit in 0 until state.size) {
        shortOfCells(state, regionUnit(unit))?.let { return it }
        shortOfCells(state, rowUnit(unit))?.let { return it }
        shortOfCells(state, columnUnit(unit))?.let { return it }
    }
    return null
}

fun findCoverElimination(state: StarBattleSolverState): StarBattleStep.Elimination? {
    for (region in 0 until state.size) {
        if (state.regionRemaining(region) <= 0) continue
        for ((row, col) in state.candidatesInRegion(region)) {
            val hypothesis = state.copy()
            hypothesis.place(row, col)
            findUnitShortOfCells(hypothesis)?.let {
                return StarBattleStep.Elimination(listOf(row to col), StarBattleTechnique.COVER, contradiction = it)
            }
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
            findContradiction(hypothesis)?.let {
                return StarBattleStep.Elimination(listOf(row to col), StarBattleTechnique.TOUCH, contradiction = it)
            }
        }
    }
    return null
}

fun findChainContradiction(state: StarBattleSolverState, maxDepth: Int): StarBattleStep.Elimination? {
    var bestCell: Pair<Int, Int>? = null
    var bestDepth = maxDepth
    for (region in 0 until state.size) {
        if (state.regionRemaining(region) <= 0) continue
        for ((row, col) in state.candidatesInRegion(region)) {
            val limit = if (bestCell == null) maxDepth else bestDepth - 1
            val depth = whatIfBreakDepth(state, row, col, limit) ?: continue
            bestCell = row to col
            bestDepth = depth
            if (depth <= 1) return traceChain(state, row to col, depth)
        }
    }
    return bestCell?.let { traceChain(state, it, bestDepth) }
}

internal fun chainElimination(
    tried: Pair<Int, Int>,
    links: List<StarBattleChainLink>,
    contradiction: StarBattleContradiction,
): StarBattleStep.Elimination = StarBattleStep.Elimination(
    listOf(tried),
    StarBattleTechnique.CHAIN,
    chainDepth = links.size,
    contradiction = contradiction,
    forced = links,
)

private fun traceChain(state: StarBattleSolverState, tried: Pair<Int, Int>, depth: Int): StarBattleStep.Elimination {
    val links = mutableListOf<StarBattleChainLink>()
    val broken = checkNotNull(followWhatIf(state, tried.first, tried.second, depth, links))
    val contradiction = findContradiction(broken)
        ?: links.last().let { StarBattleContradiction(listOf(it.unit), StarBattleContradictionKind.TOO_FEW_CELLS, broken.candidatesIn(it.unit)) }
    return chainElimination(tried, links, contradiction)
}

private fun StarBattleSolverState.starsPlaced(): Int = rowCount.sum()

private fun whatIfBreakDepth(state: StarBattleSolverState, row: Int, col: Int, maxDepth: Int): Int? =
    followWhatIf(state, row, col, maxDepth, links = null)?.let { it.starsPlaced() - state.starsPlaced() - 1 }

private fun followWhatIf(
    state: StarBattleSolverState,
    row: Int,
    col: Int,
    maxDepth: Int,
    links: MutableList<StarBattleChainLink>?,
): StarBattleSolverState? {
    val hypothesis = state.copy()
    hypothesis.place(row, col)
    if (findContradiction(hypothesis) != null) return hypothesis
    var forced = 0
    while (forced < maxDepth) {
        val move = findForcedPlacement(hypothesis) ?: return null
        val unit = move.units.single()
        for ((r, c) in move.cells) {
            if (!hypothesis.isCandidate(r, c)) return hypothesis
            links?.add(StarBattleChainLink(r to c, unit, hypothesis.candidatesIn(unit)))
            hypothesis.place(r, c)
            forced++
            if (findContradiction(hypothesis) != null) return hypothesis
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

private fun squareRuledOut(
    state: StarBattleSolverState,
    window: BlockWindow,
    unitSet: Set<Pair<Int, Int>>,
    stars: List<Pair<Int, Int>>,
): List<Pair<Int, Int>> {
    val out = LinkedHashSet<Pair<Int, Int>>()
    window.cells().filter { (r, c) -> r < state.size && c < state.size && state.isCandidate(r, c) && (r to c) !in unitSet }
        .forEach { out.add(it) }
    if (stars.isEmpty()) return out.toList()
    for (r in (stars.minOf { it.first } - 1)..(stars.maxOf { it.first } + 1)) {
        for (c in (stars.minOf { it.second } - 1)..(stars.maxOf { it.second } + 1)) {
            if (r !in 0 until state.size || c !in 0 until state.size) continue
            val cell = r to c
            if (cell in stars || !state.isCandidate(r, c)) continue
            if (touchesAll(cell, stars)) out.add(cell)
        }
    }
    return out.toList()
}

private fun blockCoverDeduction(
    state: StarBattleSolverState,
    units: List<StarBattleUnit>,
    unitCells: List<Pair<Int, Int>>,
    windows: List<BlockWindow>,
): StarBattleStep? {
    val unitSet = unitCells.toHashSet()
    val exclusive = windows.map { window ->
        unitCells.filter { cell -> window.contains(cell) && windows.count { it.contains(cell) } == 1 }
    }
    val shared = unitCells.filter { cell -> windows.count { it.contains(cell) } > 1 }
    fun square(index: Int, star: Pair<Int, Int>?, ruledOut: List<Pair<Int, Int>>): StarBattleSquare {
        val window = windows[index]
        return StarBattleSquare(window.top, window.left, unitCells.filter { window.contains(it) }, star, ruledOut)
    }
    val forcedIndex = exclusive.indexOfFirst { it.size == 1 }
    if (forcedIndex >= 0) {
        val star = exclusive[forcedIndex].single()
        val squares = windows.indices.map { square(it, if (it == forcedIndex) star else null, emptyList()) }
        return StarBattleStep.Placement(listOf(star), StarBattleTechnique.BLOCKS, units, StarBattleBlocks(units, squares, shared))
    }
    val ruledOut = windows.mapIndexed { index, window -> squareRuledOut(state, window, unitSet, exclusive[index]) }
    val out = LinkedHashSet<Pair<Int, Int>>()
    shared.forEach { out.add(it) }
    ruledOut.forEach { out.addAll(it) }
    if (out.isEmpty()) return null
    val blocks = StarBattleBlocks(units, windows.indices.map { square(it, null, ruledOut[it]) }, shared)
    return StarBattleStep.Elimination(out.toList(), StarBattleTechnique.BLOCKS, blocks = blocks)
}

private fun findBlockCover(
    state: StarBattleSolverState,
    units: List<StarBattleUnit>,
    unitCells: List<Pair<Int, Int>>,
    need: Int,
): StarBattleStep? {
    if (need <= 0 || unitCells.isEmpty() || unitCells.size > 4 * need) return null
    val chosen = mutableListOf<BlockWindow>()
    fun search(): StarBattleStep? {
        val uncovered = unitCells.firstOrNull { cell -> chosen.none { it.contains(cell) } }
            ?: return if (chosen.size == need) blockCoverDeduction(state, units, unitCells, chosen) else null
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
        findBlockCover(state, listOf(regionUnit(region)), state.candidatesInRegion(region), state.regionRemaining(region))?.let { return it }
    }
    for (line in 0 until size) {
        findBlockCover(state, listOf(rowUnit(line)), state.candidatesInRow(line), state.rowRemaining(line))?.let { return it }
        findBlockCover(state, listOf(columnUnit(line)), state.candidatesInCol(line), state.colRemaining(line))?.let { return it }
    }
    for (line in 0 until size - 1) {
        val rows = state.candidatesInRow(line) + state.candidatesInRow(line + 1)
        val rowUnits = listOf(rowUnit(line), rowUnit(line + 1))
        findBlockCover(state, rowUnits, rows, state.rowRemaining(line) + state.rowRemaining(line + 1))?.let { return it }
        val cols = state.candidatesInCol(line) + state.candidatesInCol(line + 1)
        val colUnits = listOf(columnUnit(line), columnUnit(line + 1))
        findBlockCover(state, colUnits, cols, state.colRemaining(line) + state.colRemaining(line + 1))?.let { return it }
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
    val whole = mutableListOf<Int>()
    val partial = mutableListOf<Int>()
    val regionCells = (0 until size).map { state.candidatesInRegion(it) }
    for (region in 0 until size) {
        val cells = regionCells[region]
        if (state.regionRemaining(region) <= 0 || cells.isEmpty()) continue
        val inBand = cells.count { lineOf(it) in first..last }
        when (inBand) {
            0 -> Unit
            cells.size -> {
                inside += state.regionRemaining(region)
                whole += region
            }
            else -> partial += region
        }
    }
    val leftover = need - inside
    if (partial.isEmpty() || leftover < 0) return null
    val maxIn = partial.associateWith { region ->
        starCapacity(regionCells[region].filter { lineOf(it) in first..last }, state.regionRemaining(region))
    }
    val out = mutableListOf<Pair<Int, Int>>()
    val losing = mutableListOf<Int>()
    if (leftover == 0) {
        partial.forEach { region ->
            out += regionCells[region].filter { lineOf(it) in first..last }
            losing += region
        }
    } else if (maxIn.values.sum() == leftover) {
        partial.filter { maxIn.getValue(it) == state.regionRemaining(it) }.forEach { region ->
            out += regionCells[region].filter { lineOf(it) !in first..last }
            losing += region
        }
    }
    if (out.isEmpty()) return null
    val lines = (first..last).map { if (byRow) rowUnit(it) else columnUnit(it) }
    val band = StarBattleBand(lines, whole.map(::regionUnit), partial.map(::regionUnit), crossingFull = leftover != 0)
    return StarBattleStep.Elimination(out, StarBattleTechnique.MIXED_COUNTING, sources = lines, targets = losing.map(::regionUnit), band = band)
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
