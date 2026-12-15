package com.quietgrid.engine.starbattle

enum class StarBattleUnitKind { ROW, COLUMN, REGION }

data class StarBattleUnit(val kind: StarBattleUnitKind, val index: Int)

internal fun rowUnit(index: Int) = StarBattleUnit(StarBattleUnitKind.ROW, index)

internal fun columnUnit(index: Int) = StarBattleUnit(StarBattleUnitKind.COLUMN, index)

internal fun regionUnit(index: Int) = StarBattleUnit(StarBattleUnitKind.REGION, index)

fun StarBattleUnit.cells(regionOf: List<List<Int>>): List<Pair<Int, Int>> {
    val size = regionOf.size
    return when (kind) {
        StarBattleUnitKind.ROW -> (0 until size).map { col -> index to col }
        StarBattleUnitKind.COLUMN -> (0 until size).map { row -> row to index }
        StarBattleUnitKind.REGION -> (0 until size).flatMap { row -> (0 until size).mapNotNull { col -> if (regionOf[row][col] == index) row to col else null } }
    }
}

fun StarBattleSolverState.candidatesIn(unit: StarBattleUnit): List<Pair<Int, Int>> = when (unit.kind) {
    StarBattleUnitKind.ROW -> candidatesInRow(unit.index)
    StarBattleUnitKind.COLUMN -> candidatesInCol(unit.index)
    StarBattleUnitKind.REGION -> candidatesInRegion(unit.index)
}

fun StarBattleSolverState.remainingIn(unit: StarBattleUnit): Int = when (unit.kind) {
    StarBattleUnitKind.ROW -> rowRemaining(unit.index)
    StarBattleUnitKind.COLUMN -> colRemaining(unit.index)
    StarBattleUnitKind.REGION -> regionRemaining(unit.index)
}

enum class StarBattleContradictionKind { TOO_FEW_CELLS, NO_ROOM }

data class StarBattleContradiction(
    val units: List<StarBattleUnit>,
    val kind: StarBattleContradictionKind,
    val openCells: List<Pair<Int, Int>>,
)

data class StarBattleChainLink(
    val cell: Pair<Int, Int>,
    val unit: StarBattleUnit,
    val unitOpenCells: List<Pair<Int, Int>>,
)

data class StarBattleSquare(
    val top: Int,
    val left: Int,
    val unitCells: List<Pair<Int, Int>>,
    val star: Pair<Int, Int>?,
    val ruledOut: List<Pair<Int, Int>>,
) {
    fun cells(size: Int): List<Pair<Int, Int>> =
        listOf(top to left, top to left + 1, top + 1 to left, top + 1 to left + 1).filter { (r, c) -> r in 0 until size && c in 0 until size }
}

data class StarBattleBlocks(
    val units: List<StarBattleUnit>,
    val squares: List<StarBattleSquare>,
    val shared: List<Pair<Int, Int>>,
)

data class StarBattleBand(
    val lines: List<StarBattleUnit>,
    val wholeRegions: List<StarBattleUnit>,
    val crossingRegions: List<StarBattleUnit>,
    val crossingFull: Boolean,
)
