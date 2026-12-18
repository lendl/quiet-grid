package com.quietgrid.cli.starbattle

import com.quietgrid.engine.starbattle.StarBattleSolveResult
import com.quietgrid.engine.starbattle.solveStarBattle
import kotlin.random.Random

private val ORTHOGONAL_DELTAS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

private fun seedStarBattleRegions(
    size: Int,
    solution: List<List<Int>>,
    random: Random,
): Pair<Array<IntArray>, List<MutableList<Pair<Int, Int>>>>? {
    val regionOf = Array(size) { IntArray(size) { -1 } }
    val claimed = List(size) { mutableListOf<Pair<Int, Int>>() }
    val groups = groupStarsIntoRegions(size, solution, random) ?: return null
    val stars = solution.flatMapIndexed { row, cols -> cols.map { row to it } }.toHashSet()
    groups.forEachIndexed { regionId, group ->
        val first = group.first()
        regionOf[first.first][first.second] = regionId
        claimed[regionId].add(first)
        for (target in group.drop(1)) {
            val path = shortestFreePath(size, regionOf, stars, claimed[regionId], target, regionId) ?: return null
            for (cell in path) {
                regionOf[cell.first][cell.second] = regionId
                claimed[regionId].add(cell)
            }
        }
    }
    return regionOf to claimed
}

internal const val REGION_SEEDING_ATTEMPTS = 50

fun growStarBattleRegions(size: Int, solution: List<List<Int>>, random: Random = Random.Default): List<List<Int>>? {
    val seeded = (1..REGION_SEEDING_ATTEMPTS).firstNotNullOfOrNull { seedStarBattleRegions(size, solution, random) } ?: return null
    val regionOf = seeded.first
    val claimed = seeded.second
    var unclaimed = size * size - claimed.sumOf { it.size }

    while (unclaimed > 0) {
        val order = (0 until size).shuffled(random)
        var progressed = false
        for (regionId in order) {
            if (unclaimed == 0) break
            val candidates = mutableSetOf<Pair<Int, Int>>()
            for ((r, c) in claimed[regionId]) {
                for ((dr, dc) in ORTHOGONAL_DELTAS) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until size && nc in 0 until size && regionOf[nr][nc] == -1) candidates.add(nr to nc)
                }
            }
            if (candidates.isEmpty()) continue
            val (cr, cc) = candidates.random(random)
            regionOf[cr][cc] = regionId
            claimed[regionId].add(cr to cc)
            unclaimed--
            progressed = true
        }
        if (!progressed) return null
    }
    return regionOf.map { it.toList() }
}

internal const val SAME_ROW_GROUP_PENALTY = 4

internal fun groupStarsIntoRegions(size: Int, solution: List<List<Int>>, random: Random): List<List<Pair<Int, Int>>>? {
    val k = solution.first().size
    val open = solution.flatMapIndexed { row, cols -> cols.map { row to it } }.shuffled(random).toMutableList()
    val groups = mutableListOf<List<Pair<Int, Int>>>()
    while (open.isNotEmpty()) {
        val group = mutableListOf(open.removeAt(0))
        while (group.size < k) {
            fun cost(star: Pair<Int, Int>): Int {
                val distance = group.minOf { kotlin.math.abs(it.first - star.first) + kotlin.math.abs(it.second - star.second) }
                val sameRow = group.all { it.first == star.first } || group.all { it.second == star.second }
                return distance + if (sameRow) SAME_ROW_GROUP_PENALTY else 0
            }
            val best = open.minOfOrNull(::cost) ?: return null
            val pick = open.filter { cost(it) <= best + 1 }.random(random)
            open.remove(pick)
            group.add(pick)
        }
        groups.add(group)
    }
    return if (groups.size == size) groups else null
}

private fun shortestFreePath(
    size: Int,
    regionOf: Array<IntArray>,
    stars: Set<Pair<Int, Int>>,
    from: List<Pair<Int, Int>>,
    target: Pair<Int, Int>,
    regionId: Int,
): List<Pair<Int, Int>>? {
    val previous = HashMap<Pair<Int, Int>, Pair<Int, Int>?>()
    val queue = ArrayDeque<Pair<Int, Int>>()
    from.forEach { previous[it] = null; queue.add(it) }
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        if (current == target) {
            return generateSequence(current) { previous[it] }.filter { regionOf[it.first][it.second] != regionId }.toList()
        }
        for ((dr, dc) in ORTHOGONAL_DELTAS) {
            val next = (current.first + dr) to (current.second + dc)
            if (next.first !in 0 until size || next.second !in 0 until size || next in previous) continue
            val owner = regionOf[next.first][next.second]
            val free = next == target || (owner == -1 && next !in stars) || owner == regionId
            if (!free) continue
            previous[next] = current
            queue.add(next)
        }
    }
    return null
}

data class StarBattleRepairedPuzzle(val regions: List<List<Int>>, val solveResult: StarBattleSolveResult)

fun repairStarBattleRegionsTowardUniqueSolution(
    size: Int,
    k: Int,
    solution: List<List<Int>>,
    initialRegions: List<List<Int>>,
    maxRepairAttempts: Int = 50,
    random: Random = Random.Default,
): StarBattleRepairedPuzzle? {
    var regions = initialRegions
    var result = solveStarBattle(size, k, regions)
    repeat(maxRepairAttempts) {
        if (result.solved) return StarBattleRepairedPuzzle(regions, result)
        val mutated = mutateOneStarBattleBoundaryCell(size, solution, regions, random = random) ?: return@repeat
        val mutatedResult = solveStarBattle(size, k, mutated)
        if (mutatedResult.solved || mutatedResult.remainingCandidates <= result.remainingCandidates) {
            regions = mutated
            result = mutatedResult
        }
    }
    return if (result.solved) StarBattleRepairedPuzzle(regions, result) else null
}

internal fun isConnectedWithoutStarBattleCell(size: Int, regionOf: List<List<Int>>, region: Int, excluded: Pair<Int, Int>): Boolean {
    val cells = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until size) for (c in 0 until size) {
        if (regionOf[r][c] == region && (r to c) != excluded) cells.add(r to c)
    }
    if (cells.isEmpty()) return false
    val cellSet = cells.toHashSet()
    val visited = hashSetOf(cells.first())
    val queue = ArrayDeque(listOf(cells.first()))
    while (queue.isNotEmpty()) {
        val (row, col) = queue.removeFirst()
        for ((dr, dc) in ORTHOGONAL_DELTAS) {
            val neighbor = (row + dr) to (col + dc)
            if (neighbor in cellSet && neighbor !in visited) {
                visited.add(neighbor)
                queue.add(neighbor)
            }
        }
    }
    return visited.size == cells.size
}

internal const val MIN_DONOR_REGION_SIZE_TO_PREFER_SB = 3

internal fun mutateOneStarBattleBoundaryCell(
    size: Int,
    solution: List<List<Int>>,
    regionOf: List<List<Int>>,
    minDonorRegionSizeToPrefer: Int = MIN_DONOR_REGION_SIZE_TO_PREFER_SB,
    random: Random = Random.Default,
): List<List<Int>>? {
    val regionSizes = IntArray(size)
    for (row in 0 until size) for (col in 0 until size) regionSizes[regionOf[row][col]]++

    val balancedCandidates = mutableListOf<Triple<Int, Int, Int>>()
    val allCandidates = mutableListOf<Triple<Int, Int, Int>>()
    for (row in 0 until size) {
        for (col in 0 until size) {
            if (col in solution[row]) continue
            val currentRegion = regionOf[row][col]
            val neighborRegions = mutableListOf<Int>()
            for ((dr, dc) in ORTHOGONAL_DELTAS) {
                val nr = row + dr
                val nc = col + dc
                if (nr !in 0 until size || nc !in 0 until size) continue
                val neighborRegion = regionOf[nr][nc]
                if (neighborRegion != currentRegion) neighborRegions.add(neighborRegion)
            }
            if (neighborRegions.isEmpty()) continue
            if (!isConnectedWithoutStarBattleCell(size, regionOf, currentRegion, row to col)) continue
            val donorIsBigEnough = regionSizes[currentRegion] >= minDonorRegionSizeToPrefer
            for (neighborRegion in neighborRegions) {
                val candidate = Triple(row, col, neighborRegion)
                allCandidates.add(candidate)
                if (donorIsBigEnough) balancedCandidates.add(candidate)
            }
        }
    }
    val pool = balancedCandidates.ifEmpty { allCandidates }
    if (pool.isEmpty()) return null
    val (row, col, newRegion) = pool.random(random)
    return regionOf.mapIndexed { r, line -> if (r != row) line else line.mapIndexed { c, v -> if (c != col) v else newRegion } }
}
