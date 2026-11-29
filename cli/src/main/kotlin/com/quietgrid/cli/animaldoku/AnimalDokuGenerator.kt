package com.quietgrid.cli.animaldoku

import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.animaldoku.AnimalDokuSolveResult
import com.quietgrid.engine.animaldoku.animalDokuRegionSizes
import com.quietgrid.engine.animaldoku.classifyAnimalDokuPuzzle
import com.quietgrid.engine.animaldoku.minAnimalDokuRegionSize
import com.quietgrid.engine.animaldoku.solveAnimalDoku
import com.quietgrid.engine.core.Difficulty
import kotlin.math.abs
import kotlin.random.Random

fun generateSolutionPermutation(size: Int, maxAttempts: Int = 500, random: Random = Random.Default): IntArray? {
    repeat(maxAttempts) {
        val perm = (0 until size).shuffled(random).toIntArray()
        var valid = true
        for (row in 0 until size - 1) {
            if (abs(perm[row] - perm[row + 1]) <= 1) {
                valid = false
                break
            }
        }
        if (valid) return perm
    }
    return null
}

private val ORTHOGONAL_DELTAS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

fun growRegions(
    size: Int,
    solution: IntArray,
    dominantRegion: Int? = null,
    dominantTurnsPerRound: Int = 1,
    random: Random = Random.Default,
): List<List<Int>>? {
    val regionOf = Array(size) { IntArray(size) { -1 } }
    val claimed = List(size) { mutableListOf<Pair<Int, Int>>() }
    for (row in 0 until size) {
        val col = solution[row]
        regionOf[row][col] = row
        claimed[row].add(row to col)
    }
    var unclaimed = size * size - size

    while (unclaimed > 0) {
        val order = (0 until size).shuffled(random)
        var progressed = false
        for (regionId in order) {
            val turns = if (regionId == dominantRegion) dominantTurnsPerRound else 1
            repeat(turns) {
                if (unclaimed == 0) return@repeat
                val candidates = mutableSetOf<Pair<Int, Int>>()
                for ((r, c) in claimed[regionId]) {
                    for ((dr, dc) in ORTHOGONAL_DELTAS) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until size && nc in 0 until size && regionOf[nr][nc] == -1) candidates.add(nr to nc)
                    }
                }
                if (candidates.isEmpty()) return@repeat
                val (cr, cc) = candidates.random(random)
                regionOf[cr][cc] = regionId
                claimed[regionId].add(cr to cc)
                unclaimed--
                progressed = true
            }
        }
        if (!progressed) return null
    }
    return regionOf.map { it.toList() }
}

data class AnimalDokuRepairedPuzzle(val regions: List<List<Int>>, val solveResult: AnimalDokuSolveResult)

fun repairRegionsTowardUniqueSolution(
    size: Int,
    solution: IntArray,
    initialRegions: List<List<Int>>,
    maxRepairAttempts: Int = 50,
    minRegionSize: Int = 1,
    random: Random = Random.Default,
): AnimalDokuRepairedPuzzle? {
    var regions = initialRegions
    var result = solveAnimalDoku(size, regions)
    repeat(maxRepairAttempts) {
        if (result.solved) return AnimalDokuRepairedPuzzle(regions, result)
        val mutated = mutateOneBoundaryCell(size, solution, regions, minRegionSize = minRegionSize, random = random) ?: return@repeat
        val mutatedResult = solveAnimalDoku(size, mutated)
        if (mutatedResult.solved || mutatedResult.remainingCandidates <= result.remainingCandidates) {
            regions = mutated
            result = mutatedResult
        }
    }
    return if (result.solved) AnimalDokuRepairedPuzzle(regions, result) else null
}

internal fun isConnectedWithoutCell(size: Int, regionOf: List<List<Int>>, region: Int, excluded: Pair<Int, Int>): Boolean {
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

internal const val MIN_DONOR_REGION_SIZE_TO_PREFER = 3

internal fun boundaryMutationCandidates(
    size: Int,
    solution: IntArray,
    regionOf: List<List<Int>>,
    minDonorRegionSizeToPrefer: Int = MIN_DONOR_REGION_SIZE_TO_PREFER,
    minRegionSize: Int = 1,
): List<Triple<Int, Int, Int>> {
    val regionSizes = IntArray(size)
    for (row in 0 until size) for (col in 0 until size) regionSizes[regionOf[row][col]]++

    val balancedCandidates = mutableListOf<Triple<Int, Int, Int>>()
    val allCandidates = mutableListOf<Triple<Int, Int, Int>>()
    for (row in 0 until size) {
        for (col in 0 until size) {
            if (col == solution[row]) continue
            val currentRegion = regionOf[row][col]
            if (regionSizes[currentRegion] <= minRegionSize) continue
            val neighborRegions = mutableListOf<Int>()
            for ((dr, dc) in ORTHOGONAL_DELTAS) {
                val nr = row + dr
                val nc = col + dc
                if (nr !in 0 until size || nc !in 0 until size) continue
                val neighborRegion = regionOf[nr][nc]
                if (neighborRegion != currentRegion) neighborRegions.add(neighborRegion)
            }
            if (neighborRegions.isEmpty()) continue
            if (!isConnectedWithoutCell(size, regionOf, currentRegion, row to col)) continue
            val donorIsBigEnough = regionSizes[currentRegion] >= minDonorRegionSizeToPrefer
            for (neighborRegion in neighborRegions) {
                val candidate = Triple(row, col, neighborRegion)
                allCandidates.add(candidate)
                if (donorIsBigEnough) balancedCandidates.add(candidate)
            }
        }
    }
    return balancedCandidates.ifEmpty { allCandidates }
}

internal fun mutateOneBoundaryCell(
    size: Int,
    solution: IntArray,
    regionOf: List<List<Int>>,
    minDonorRegionSizeToPrefer: Int = MIN_DONOR_REGION_SIZE_TO_PREFER,
    minRegionSize: Int = 1,
    random: Random = Random.Default,
): List<List<Int>>? {
    val pool = boundaryMutationCandidates(size, solution, regionOf, minDonorRegionSizeToPrefer, minRegionSize)
    if (pool.isEmpty()) return null
    val (row, col, newRegion) = pool.random(random)
    return regionOf.mapIndexed { r, line -> if (r != row) line else line.mapIndexed { c, v -> if (c != col) v else newRegion } }
}

internal fun donationCandidatesFrom(
    size: Int,
    solution: IntArray,
    regionOf: List<List<Int>>,
    donorRegion: Int,
): List<Triple<Int, Int, Int>> {
    val candidates = mutableListOf<Triple<Int, Int, Int>>()
    for (row in 0 until size) {
        for (col in 0 until size) {
            if (regionOf[row][col] != donorRegion) continue
            if (col == solution[row]) continue
            val neighborRegions = mutableListOf<Int>()
            for ((dr, dc) in ORTHOGONAL_DELTAS) {
                val nr = row + dr
                val nc = col + dc
                if (nr !in 0 until size || nc !in 0 until size) continue
                val neighborRegion = regionOf[nr][nc]
                if (neighborRegion != donorRegion) neighborRegions.add(neighborRegion)
            }
            if (neighborRegions.isEmpty()) continue
            if (!isConnectedWithoutCell(size, regionOf, donorRegion, row to col)) continue
            for (neighborRegion in neighborRegions) {
                candidates.add(Triple(row, col, neighborRegion))
            }
        }
    }
    return candidates
}

fun forceOneSingleCellRegion(
    size: Int,
    solution: IntArray,
    regions: List<List<Int>>,
    random: Random = Random.Default,
): List<List<Int>>? {
    val initialSizes = IntArray(size)
    for (row in 0 until size) for (col in 0 until size) initialSizes[regions[row][col]]++
    val targetRegion = (0 until size).minByOrNull { initialSizes[it] } ?: return null

    var current = regions
    var remaining = initialSizes[targetRegion]
    while (remaining > 1) {
        val candidates = donationCandidatesFrom(size, solution, current, targetRegion)
        if (candidates.isEmpty()) return null
        val (row, col, newRegion) = candidates.random(random)
        current = current.mapIndexed { r, line -> if (r != row) line else line.mapIndexed { c, v -> if (c != col) v else newRegion } }
        remaining--
    }
    return current
}

private const val REPAIR_ATTEMPTS_FOR_GENERATION = 400
private const val EXPERT_DOMINANT_TURNS_PER_ROUND = 4

internal fun defaultMaxAttemptsFor(targetDifficulty: Difficulty): Int = when (targetDifficulty) {
    Difficulty.HARD -> 50
    Difficulty.EXPERT -> 20
    else -> 300
}

fun generateAnimalDokuPuzzleForSolution(
    size: Int,
    solution: IntArray,
    targetDifficulty: Difficulty,
    idPrefix: String,
    maxRegionAttempts: Int = defaultMaxAttemptsFor(targetDifficulty),
    random: Random = Random.Default,
): AnimalDokuPuzzleEntry? {
    val minRegionSize = minAnimalDokuRegionSize(targetDifficulty)
    repeat(maxRegionAttempts) {
        val initialRegions = if (targetDifficulty == Difficulty.EXPERT) {
            growRegions(
                size,
                solution,
                dominantRegion = (0 until size).random(random),
                dominantTurnsPerRound = EXPERT_DOMINANT_TURNS_PER_ROUND,
                random = random,
            )
        } else {
            growRegions(size, solution, random = random)
        } ?: return@repeat
        if (animalDokuRegionSizes(size, initialRegions).min() < minRegionSize) return@repeat
        val repaired = repairRegionsTowardUniqueSolution(
            size,
            solution,
            initialRegions,
            REPAIR_ATTEMPTS_FOR_GENERATION,
            minRegionSize,
            random,
        ) ?: return@repeat

        var finalRegions = repaired.regions
        var finalSolveResult = repaired.solveResult

        if (targetDifficulty == Difficulty.HARD || targetDifficulty == Difficulty.EXPERT) {
            val hardened = hardenTowardDifficulty(size, solution, finalRegions, finalSolveResult, targetDifficulty, random = random)
            finalRegions = hardened.regions
            finalSolveResult = hardened.solveResult
        }

        if (targetDifficulty == Difficulty.EASY) {
            val shrunk = forceOneSingleCellRegion(size, solution, repaired.regions, random) ?: return@repeat
            val shrunkResult = solveAnimalDoku(size, shrunk)
            if (!shrunkResult.solved) return@repeat
            finalRegions = shrunk
            finalSolveResult = shrunkResult
        }

        val difficulty = classifyAnimalDokuPuzzle(size, finalRegions, finalSolveResult) ?: return@repeat
        if (difficulty != targetDifficulty) return@repeat
        return AnimalDokuPuzzleEntry(
            id = "$idPrefix-${solution.joinToString("")}-${finalRegions.joinToString("") { row -> row.joinToString("") }}",
            size = size,
            difficulty = targetDifficulty.key,
            regions = finalRegions,
            solution = solution.toList(),
        )
    }
    return null
}

fun generateAnimalDokuPuzzle(
    size: Int,
    targetDifficulty: Difficulty,
    idPrefix: String,
    maxAttempts: Int = defaultMaxAttemptsFor(targetDifficulty),
    random: Random = Random.Default,
): AnimalDokuPuzzleEntry? {
    repeat(maxAttempts) {
        val solution = generateSolutionPermutation(size, random = random) ?: return@repeat
        return generateAnimalDokuPuzzleForSolution(size, solution, targetDifficulty, idPrefix, maxRegionAttempts = maxAttempts, random = random)
            ?: return@repeat
    }
    return null
}
