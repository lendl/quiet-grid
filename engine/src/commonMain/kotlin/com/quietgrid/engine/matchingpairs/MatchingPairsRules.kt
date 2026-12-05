package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import kotlinx.serialization.Serializable

const val MATCHINGPAIRS_BASE_SCORE = 10_000
const val MATCHINGPAIRS_MISTAKE_PENALTY = 250

private val POINTS_PER_SECOND = mapOf(
    Difficulty.EASY to 10,
    Difficulty.MEDIUM to 8,
    Difficulty.HARD to 6,
    Difficulty.EXPERT to 5,
)

@Serializable
data class MatchingPairsPlay(
    val layout: List<Int>,
    val matched: List<Boolean>,
    val seen: List<Boolean>,
    val open: List<Int>,
    val turns: Int,
    val mistakes: Int,
) {
    val solved: Boolean get() = matched.all { it }
    val pairsFound: Int get() = matched.count { it } / 2
}

enum class MatchingPairsFlipOutcome { IGNORED, FIRST, MATCH, MISMATCH, MISTAKE, SOLVED }

data class MatchingPairsFlip(val play: MatchingPairsPlay, val outcome: MatchingPairsFlipOutcome)

fun newMatchingPairsPlay(layout: List<Int>): MatchingPairsPlay = MatchingPairsPlay(
    layout = layout,
    matched = List(layout.size) { false },
    seen = List(layout.size) { false },
    open = emptyList(),
    turns = 0,
    mistakes = 0,
)

fun closeMatchingPairsCards(play: MatchingPairsPlay): MatchingPairsPlay =
    if (play.open.size == 2) play.copy(open = emptyList()) else play

fun flipMatchingPairsCard(play: MatchingPairsPlay, position: Int): MatchingPairsFlip {
    if (position !in play.layout.indices || play.matched[position] || play.solved) {
        return MatchingPairsFlip(play, MatchingPairsFlipOutcome.IGNORED)
    }
    val current = closeMatchingPairsCards(play)
    if (position in current.open) return MatchingPairsFlip(current, MatchingPairsFlipOutcome.IGNORED)
    val seen = current.seen.toMutableList().also { it[position] = true }
    val first = current.open.firstOrNull()
        ?: return MatchingPairsFlip(current.copy(seen = seen, open = listOf(position)), MatchingPairsFlipOutcome.FIRST)
    val face = current.layout[first]
    if (current.layout[position] == face) {
        val matched = current.matched.toMutableList().also {
            it[first] = true
            it[position] = true
        }
        val next = current.copy(matched = matched, seen = seen, open = emptyList(), turns = current.turns + 1)
        return MatchingPairsFlip(next, if (next.solved) MatchingPairsFlipOutcome.SOLVED else MatchingPairsFlipOutcome.MATCH)
    }
    val partner = current.layout.indices.first { it != first && current.layout[it] == face }
    val mistake = current.seen[partner]
    val next = current.copy(
        seen = seen,
        open = listOf(first, position),
        turns = current.turns + 1,
        mistakes = current.mistakes + if (mistake) 1 else 0,
    )
    return MatchingPairsFlip(next, if (mistake) MatchingPairsFlipOutcome.MISTAKE else MatchingPairsFlipOutcome.MISMATCH)
}

fun matchingPairsScore(puzzle: MatchingPairsPuzzleEntry, elapsedSeconds: Int, mistakes: Int): Int {
    val difficulty = Difficulty.entries.first { it.key == puzzle.difficulty }
    return maxOf(
        0,
        MATCHINGPAIRS_BASE_SCORE -
            elapsedSeconds * POINTS_PER_SECOND.getValue(difficulty) -
            mistakes * MATCHINGPAIRS_MISTAKE_PENALTY,
    )
}

fun matchingPairsAccuracy(turns: Int, mistakes: Int): Int =
    if (turns <= 0) 100 else (turns - mistakes).coerceAtLeast(0) * 100 / turns

fun classifyMatchingPairsDifficulty(entry: MatchingPairsPuzzleEntry): Difficulty? {
    val icons = entry.faces.mapNotNull { it.icon }
    val patterns = entry.faces.mapNotNull { it.pattern }
    return when {
        icons.size == entry.faces.size -> {
            val categories = icons.map { matchingPairsIconCategory(it) }
            when {
                null in categories -> null
                categories.toSet().size == 1 -> Difficulty.MEDIUM
                else -> Difficulty.EASY
            }
        }
        patterns.size == entry.faces.size -> if (patterns.map { it.color }.toSet().size == 1) Difficulty.EXPERT else Difficulty.HARD
        else -> null
    }
}

fun matchingPairsProblems(entry: MatchingPairsPuzzleEntry): List<String> {
    val problems = mutableListOf<String>()
    val pairs = entry.faces.size
    if (entry.layout.size != entry.rows * entry.cols) problems += "layout size ${entry.layout.size} is not ${entry.rows}x${entry.cols}"
    if (entry.layout.size != pairs * 2) problems += "layout size ${entry.layout.size} is not twice $pairs faces"
    val counts = entry.layout.groupingBy { it }.eachCount()
    if (entry.faces.indices.any { counts[it] != 2 } || counts.keys.any { it !in entry.faces.indices }) {
        problems += "every face must appear exactly twice"
    }
    val difficulty = Difficulty.entries.firstOrNull { it.key == entry.difficulty }
    if (difficulty == null) {
        problems += "unknown difficulty ${entry.difficulty}"
    } else {
        if (pairs !in MATCHINGPAIRS_PAIR_COUNTS.getValue(difficulty)) problems += "$pairs pairs is not a ${entry.difficulty} size"
        if (classifyMatchingPairsDifficulty(entry) != difficulty) problems += "faces do not grade as ${entry.difficulty}"
    }
    if (matchingPairsBoardShapeOrNull(pairs) != MatchingPairsBoardShape(entry.rows, entry.cols)) {
        problems += "board ${entry.rows}x${entry.cols} does not fit $pairs pairs"
    }
    entry.faces.forEachIndexed { index, face ->
        val pattern = face.pattern
        when {
            (face.icon == null) == (pattern == null) -> problems += "face $index needs exactly one of icon or pattern"
            pattern != null -> {
                val cells = pattern.marks.map { it.cell }
                if (pattern.marks.isEmpty() || cells.toSet().size != cells.size || cells.any { it !in 0 until MATCHINGPAIRS_PATTERN_CELLS }) {
                    problems += "face $index has bad marks"
                }
                if (pattern.color !in 0 until MATCHINGPAIRS_PATTERN_COLORS) problems += "face $index has bad colour"
            }
        }
    }
    val faceKeys = entry.faces.map { face -> face.icon ?: face.pattern?.shapeKey() }
    if (faceKeys.toSet().size != faceKeys.size) problems += "two faces look the same without colour"
    return problems
}
