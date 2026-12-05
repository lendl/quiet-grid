package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random

private const val HARD_FAMILY_SIZE = 2
private const val HARD_MIN_MARKS = 2
private const val HARD_MAX_MARKS = 4
private const val PATTERN_MAX_MARKS = 5
private const val EXPERT_MARKS = 4
private const val EXPERT_COLOR = 4
private const val MAX_MUTATION_TRIES = 200

fun generateMatchingPairsPuzzle(difficulty: Difficulty, pairs: Int, random: Random): MatchingPairsPuzzleEntry {
    val shape = matchingPairsBoardShape(pairs)
    val faces = when (difficulty) {
        Difficulty.EASY -> mixedIconFaces(pairs, random)
        Difficulty.MEDIUM -> singleCategoryIconFaces(pairs, random)
        Difficulty.HARD -> familyPatternFaces(pairs, random)
        Difficulty.EXPERT -> dotGridFaces(pairs, random)
    }
    val layout = faces.indices.flatMap { listOf(it, it) }.shuffled(random)
    return MatchingPairsPuzzleEntry(
        id = "",
        difficulty = difficulty.key,
        rows = shape.rows,
        cols = shape.cols,
        faces = faces,
        layout = layout,
    )
}

fun matchingPairsPuzzleKey(entry: MatchingPairsPuzzleEntry): String =
    "${entry.difficulty}:${entry.rows}x${entry.cols}:" +
        entry.faces.joinToString(";") { face -> face.icon ?: face.pattern?.let(::patternKey).orEmpty() } +
        ":" + entry.layout.joinToString(",")

private fun patternKey(pattern: MatchingPairsPattern): String =
    "${pattern.color}/" + pattern.shapeKey().joinToString(".") { "${it.cell}${it.shape.name.first()}" }

private fun mixedIconFaces(pairs: Int, random: Random): List<MatchingPairsFace> {
    val pools = MATCHINGPAIRS_ICON_CATEGORIES.shuffled(random).map { it.icons.shuffled(random).toMutableList() }
    val icons = mutableListOf<String>()
    var index = 0
    while (icons.size < pairs) {
        val pool = pools[index % pools.size]
        if (pool.isNotEmpty()) icons += pool.removeAt(0)
        index++
    }
    return icons.shuffled(random).map { MatchingPairsFace(icon = it) }
}

private fun singleCategoryIconFaces(pairs: Int, random: Random): List<MatchingPairsFace> {
    val category = MATCHINGPAIRS_ICON_CATEGORIES.filter { it.icons.size >= pairs }.random(random)
    return category.icons.shuffled(random).take(pairs).map { MatchingPairsFace(icon = it) }
}

private fun familyPatternFaces(pairs: Int, random: Random): List<MatchingPairsFace> {
    val familyCount = pairs / HARD_FAMILY_SIZE
    val shapes = MatchingPairsShape.entries.shuffled(random)
    val colors = (0 until MATCHINGPAIRS_PATTERN_COLORS).shuffled(random)
    val used = mutableSetOf<List<MatchingPairsMark>>()
    val faces = mutableListOf<MatchingPairsPattern>()
    repeat(familyCount) { family ->
        val size = if (family == familyCount - 1) pairs - HARD_FAMILY_SIZE * (familyCount - 1) else HARD_FAMILY_SIZE
        val color = colors[family % colors.size]
        val shape = shapes[family % shapes.size]
        val members = buildFamily(color, shape, size, used, random)
        members.forEach { used += it.shapeKey() }
        faces += members
    }
    return faces.shuffled(random).map { MatchingPairsFace(pattern = it) }
}

private fun buildFamily(
    color: Int,
    shape: MatchingPairsShape,
    size: Int,
    used: Set<List<MatchingPairsMark>>,
    random: Random,
): List<MatchingPairsPattern> {
    repeat(MAX_MUTATION_TRIES) {
        val markCount = random.nextInt(HARD_MIN_MARKS, HARD_MAX_MARKS + 1)
        val cells = (0 until MATCHINGPAIRS_PATTERN_CELLS).shuffled(random).take(markCount)
        val base = MatchingPairsPattern(color, cells.map { MatchingPairsMark(it, shape) })
        if (base.shapeKey() in used) return@repeat
        val members = mutableListOf(base)
        var tries = 0
        while (members.size < size && tries < MAX_MUTATION_TRIES) {
            tries++
            val candidate = mutatePattern(members.random(random), random) ?: continue
            val key = candidate.shapeKey()
            if (key in used || members.any { it.shapeKey() == key }) continue
            members += candidate
        }
        if (members.size == size) return members
    }
    throw IllegalStateException("No pattern family of $size found")
}

private fun mutatePattern(pattern: MatchingPairsPattern, random: Random): MatchingPairsPattern? {
    val occupied = pattern.marks.map { it.cell }.toSet()
    val empty = (0 until MATCHINGPAIRS_PATTERN_CELLS).filter { it !in occupied }
    val marks = pattern.marks
    val next = when (random.nextInt(4)) {
        0 -> {
            if (empty.isEmpty()) return null
            val moved = marks.indices.random(random)
            marks.mapIndexed { index, mark -> if (index == moved) mark.copy(cell = empty.random(random)) else mark }
        }
        1 -> {
            if (empty.isEmpty() || marks.size >= PATTERN_MAX_MARKS) return null
            marks + MatchingPairsMark(empty.random(random), marks.first().shape)
        }
        2 -> {
            if (marks.size <= HARD_MIN_MARKS) return null
            val removed = marks.indices.random(random)
            marks.filterIndexed { index, _ -> index != removed }
        }
        else -> {
            val swapped = marks.indices.random(random)
            val shape = MatchingPairsShape.entries.filter { it != marks[swapped].shape }.random(random)
            marks.mapIndexed { index, mark -> if (index == swapped) mark.copy(shape = shape) else mark }
        }
    }
    return pattern.copy(marks = next)
}

private fun dotGridFaces(pairs: Int, random: Random): List<MatchingPairsFace> {
    val seed = (0 until MATCHINGPAIRS_PATTERN_CELLS).shuffled(random).take(EXPERT_MARKS).sorted()
    val faces = mutableListOf(seed)
    while (faces.size < pairs) {
        val from = faces.random(random)
        val empty = (0 until MATCHINGPAIRS_PATTERN_CELLS).filter { it !in from }
        val moved = (from - from.random(random) + empty.random(random)).sorted()
        if (moved !in faces) faces += moved
    }
    return faces.shuffled(random).map { cells ->
        MatchingPairsFace(pattern = MatchingPairsPattern(EXPERT_COLOR, cells.map { MatchingPairsMark(it, MatchingPairsShape.DOT) }))
    }
}
