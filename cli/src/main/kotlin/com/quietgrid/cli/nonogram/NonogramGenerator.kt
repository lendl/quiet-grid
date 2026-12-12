package com.quietgrid.cli.nonogram

import com.quietgrid.cli.GenerationState
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.nonogram.NONOGRAM_EXPERT_CONTRADICTION_STEPS
import com.quietgrid.engine.nonogram.NONOGRAM_HARD_MIN_FULL_LINE_STEPS
import com.quietgrid.engine.nonogram.NonogramDifficultyMetrics
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.NonogramTechnique
import com.quietgrid.engine.nonogram.analyzeNonogramDifficulty
import com.quietgrid.engine.nonogram.buildNonogramClues
import com.quietgrid.engine.nonogram.classifyNonogramDifficulty
import com.quietgrid.engine.nonogram.isDegenerateNonogramPuzzle
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

fun nonogramSizesForDifficulty(difficulty: Difficulty): List<Pair<Int, Int>> = when (difficulty) {
    Difficulty.EASY -> listOf(10 to 5)
    Difficulty.MEDIUM -> listOf(10 to 5, 10 to 10)
    Difficulty.HARD -> listOf(10 to 10, 15 to 15)
    Difficulty.EXPERT -> listOf(10 to 10, 15 to 15)
}

private const val CA_FILL_PROBABILITY = 0.45
private const val MIN_FILL_RATIO = 0.35
private const val MAX_FILL_RATIO = 0.75
private const val CLIMB_FLIPS = 300

private typealias Picture = List<List<Boolean>>

internal fun cellularAutomatonPicture(rows: Int, cols: Int, random: Random): Picture {
    val seed = Array(rows) { BooleanArray(cols) { random.nextDouble() < CA_FILL_PROBABILITY } }
    return List(rows) { r ->
        List(cols) { c ->
            var filled = 0
            var neighbours = 0
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr
                    val nc = c + dc
                    if (nr !in 0 until rows || nc !in 0 until cols) continue
                    neighbours += 1
                    if (seed[nr][nc]) filled += 1
                }
            }
            filled * 2 >= neighbours
        }
    }
}

internal fun hasEmptyLine(picture: Picture): Boolean =
    picture.any { row -> row.none { it } } || picture[0].indices.any { c -> picture.none { it[c] } }

private fun fillRatioOk(picture: Picture): Boolean {
    val ratio = picture.sumOf { row -> row.count { it } }.toDouble() / (picture.size * picture[0].size)
    return ratio in MIN_FILL_RATIO..MAX_FILL_RATIO
}

internal fun isUsablePicture(picture: Picture): Boolean = !hasEmptyLine(picture) && fillRatioOk(picture)

internal fun analyzePicture(picture: Picture): NonogramDifficultyMetrics? {
    val rowClues = picture.map(::buildNonogramClues)
    val colClues = picture[0].indices.map { c -> buildNonogramClues(picture.map { it[c] }) }
    return analyzeNonogramDifficulty(rowClues, colClues, picture)
}

private fun isWanted(picture: Picture, metrics: NonogramDifficultyMetrics, target: Difficulty): Boolean =
    classifyNonogramDifficulty(metrics) == target && !isDegenerateNonogramPuzzle(picture.size, picture[0].size, metrics)

private const val HARD_GOAL_SPREAD = 6

private fun climbGoal(target: Difficulty, random: Random): Int = when (target) {
    Difficulty.EASY, Difficulty.MEDIUM -> 0
    Difficulty.HARD -> random.nextInt(NONOGRAM_HARD_MIN_FULL_LINE_STEPS, NONOGRAM_HARD_MIN_FULL_LINE_STEPS + HARD_GOAL_SPREAD + 1)
    Difficulty.EXPERT -> random.nextInt(NONOGRAM_EXPERT_CONTRADICTION_STEPS.first, NONOGRAM_EXPERT_CONTRADICTION_STEPS.last + 1)
}

private fun climbScore(metrics: NonogramDifficultyMetrics, target: Difficulty): Int? {
    val hardest = metrics.hardestTechnique
    return when (target) {
        Difficulty.EASY -> 0
        Difficulty.MEDIUM -> if (hardest > NonogramTechnique.EDGE_PUSH) null else -(metrics.warmupRatio * 1000).toInt()
        Difficulty.HARD -> if (hardest > NonogramTechnique.FULL_LINE) null else metrics.stepsWith(NonogramTechnique.FULL_LINE)
        Difficulty.EXPERT -> metrics.stepsWith(NonogramTechnique.CONTRADICTION)
            .takeIf { it <= NONOGRAM_EXPERT_CONTRADICTION_STEPS.last }
    }
}

internal fun climbTowards(start: Picture, target: Difficulty, random: Random, flips: Int = CLIMB_FLIPS): Picture? {
    val goal = climbGoal(target, random)
    var current = start
    var currentMetrics = analyzePicture(current) ?: return null
    var currentScore = climbScore(currentMetrics, target) ?: return null
    repeat(flips) {
        if (isWanted(current, currentMetrics, target) && currentMetrics.hardestTechniqueSteps >= goal) return current
        val row = random.nextInt(current.size)
        val col = random.nextInt(current[0].size)
        val candidate = current.mapIndexed { r, line -> if (r == row) line.mapIndexed { c, v -> if (c == col) !v else v } else line }
        if (!isUsablePicture(candidate)) return@repeat
        val metrics = analyzePicture(candidate) ?: return@repeat
        val score = climbScore(metrics, target) ?: return@repeat
        if (score >= currentScore) {
            current = candidate
            currentMetrics = metrics
            currentScore = score
        }
    }
    return current.takeIf { isWanted(it, currentMetrics, target) }
}

private fun generateNonogramPicture(rows: Int, cols: Int, target: Difficulty, random: Random): Picture? {
    val start = cellularAutomatonPicture(rows, cols, random)
    if (!isUsablePicture(start)) return null
    return if (target == Difficulty.EASY) {
        start.takeIf { picture -> analyzePicture(picture)?.let { isWanted(picture, it, target) } == true }
    } else {
        climbTowards(start, target, random)
    }
}

private fun nonogramEntry(picture: Picture, difficulty: Difficulty, state: GenerationState): NonogramPuzzleEntry {
    val rows = picture.size
    val cols = picture[0].size
    return NonogramPuzzleEntry(
        id = state.nextPuzzleId("n${rows}x$cols"),
        difficulty = difficulty.key,
        rows = rows,
        cols = cols,
        solution = picture,
    )
}

fun generateRandomNonogramPuzzle(
    rows: Int,
    cols: Int,
    targetDifficulty: Difficulty,
    state: GenerationState,
    maxAttempts: Int = 1000,
    random: Random = Random.Default,
): NonogramPuzzleEntry? {
    repeat(maxAttempts) {
        val picture = generateNonogramPicture(rows, cols, targetDifficulty, random) ?: return@repeat
        return nonogramEntry(picture, targetDifficulty, state)
    }
    System.err.println("nonogram generation exhausted $maxAttempts attempts for ${rows}x$cols $targetDifficulty")
    return null
}

fun generateNonogramBatch(
    difficulty: Difficulty,
    count: Int,
    threads: Int,
    state: GenerationState,
    maxAttempts: Int = count * 2000,
    onAttempt: () -> Unit = {},
    onAccepted: (NonogramPuzzleEntry) -> Unit = {},
): List<NonogramPuzzleEntry> {
    val sizes = nonogramSizesForDifficulty(difficulty)
    val accepted = mutableListOf<NonogramPuzzleEntry>()
    val seen = HashSet<String>()
    val attempts = AtomicInteger()
    val pool = Executors.newFixedThreadPool(threads)
    val seeds = List(threads) { Random.Default.nextLong() }
    seeds.forEach { seed ->
        pool.submit {
            val random = Random(seed)
            while (synchronized(accepted) { accepted.size } < count && attempts.getAndIncrement() < maxAttempts) {
                onAttempt()
                val (rows, cols) = sizes.random(random)
                val picture = generateNonogramPicture(rows, cols, difficulty, random) ?: continue
                val key = picture.toString()
                synchronized(accepted) {
                    if (accepted.size < count && !state.hasTried(key) && seen.add(key)) {
                        state.recordTried(key, "valid")
                        val entry = nonogramEntry(picture, difficulty, state)
                        accepted += entry
                        onAccepted(entry)
                    }
                }
            }
        }
    }
    pool.shutdown()
    pool.awaitTermination(7, TimeUnit.DAYS)
    return accepted.toList()
}
