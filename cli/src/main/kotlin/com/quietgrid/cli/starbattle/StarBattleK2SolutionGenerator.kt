package com.quietgrid.cli.starbattle

import kotlin.random.Random

fun generateStarBattleSolution(size: Int, k: Int, maxAttempts: Int = 2000, random: Random = Random.Default): List<List<Int>>? {
    repeat(maxAttempts) {
        val result = tryBuildStarBattleSolution(size, k, random)
        if (result != null) return result
    }
    return searchStarBattleSolution(size, k, random)
}

private const val MAX_SOLUTION_SEARCH_NODES = 200_000

private fun searchStarBattleSolution(size: Int, k: Int, random: Random): List<List<Int>>? {
    val rowChoices = mutableListOf<List<Int>>()
    fun collect(start: Int, current: List<Int>) {
        if (current.size == k) {
            rowChoices.add(current)
            return
        }
        for (col in start until size) if (current.isEmpty() || col - current.last() > 1) collect(col + 1, current + col)
    }
    collect(0, emptyList())
    val colCount = IntArray(size)
    val rows = mutableListOf<List<Int>>()
    var nodes = 0
    fun search(row: Int, previous: List<Int>): Boolean {
        if (++nodes > MAX_SOLUTION_SEARCH_NODES) return false
        if (row == size) return true
        val rowsLeft = size - row
        if (colCount.any { k - it > (rowsLeft + 1) / 2 }) return false
        val options = rowChoices.filter { choice ->
            choice.all { colCount[it] < k } && choice.none { col -> previous.any { kotlin.math.abs(col - it) <= 1 } }
        }.shuffled(random)
        for (choice in options) {
            choice.forEach { colCount[it]++ }
            rows.add(choice)
            if (search(row + 1, choice)) return true
            rows.removeAt(rows.size - 1)
            choice.forEach { colCount[it]-- }
        }
        return false
    }
    return if (search(0, emptyList())) rows.toList() else null
}

private fun tryBuildStarBattleSolution(size: Int, k: Int, random: Random): List<List<Int>>? {
    val colCount = IntArray(size)
    val rows = mutableListOf<List<Int>>()
    for (row in 0 until size) {
        val prevRowCols = rows.lastOrNull() ?: emptyList()
        val available = (0 until size).filter { col -> colCount[col] < k }
        val chosen = chooseNonTouchingColumns(available, prevRowCols, k, random) ?: return null
        chosen.forEach { colCount[it]++ }
        rows.add(chosen.sorted())
    }
    return if (colCount.all { it == k }) rows else null
}

private fun chooseNonTouchingColumns(available: List<Int>, prevRowCols: List<Int>, k: Int, random: Random): List<Int>? {
    val usable = available.filter { col -> prevRowCols.none { prev -> kotlin.math.abs(col - prev) <= 1 } }
    if (usable.size < k) return null
    val shuffled = usable.shuffled(random)
    val chosen = mutableListOf<Int>()
    for (col in shuffled) {
        if (chosen.size == k) break
        if (chosen.none { kotlin.math.abs(it - col) <= 1 }) chosen.add(col)
    }
    return if (chosen.size == k) chosen else null
}
