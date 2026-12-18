package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmGrading
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.CryptarithmTechnique
import com.quietgrid.engine.cryptarithm.cryptarithmAllowsFreeChoice
import com.quietgrid.engine.cryptarithm.cryptarithmDedupKey
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.solveCryptarithm
import com.quietgrid.engine.cryptarithm.toPuzzle
import kotlin.random.Random

private const val GIVEN_CHOICES = 40

data class CryptarithmTierUsage(
    val trickCounts: Map<CryptarithmTechnique, Int>,
    val letterCounts: Map<Int, Int>,
    val layouts: Map<String, Int>,
    val total: Int,
    val trickFree: Int = 0,
) {
    fun plus(entry: CryptarithmPuzzleEntry, grading: CryptarithmGrading): CryptarithmTierUsage = CryptarithmTierUsage(
        trickCounts = grading.profile.trickTypes.fold(trickCounts) { counts, type -> counts + (type to (counts[type] ?: 0) + 1) },
        letterCounts = entry.solution.size.let { letterCounts + (it to (letterCounts[it] ?: 0) + 1) },
        layouts = layouts + (entry.layout to (layouts[entry.layout] ?: 0) + 1),
        total = total + 1,
        trickFree = trickFree + if (grading.profile.trickTypes.isEmpty()) 1 else 0,
    )

    companion object {
        val EMPTY = CryptarithmTierUsage(emptyMap(), emptyMap(), emptyMap(), 0)
    }
}

const val CRYPTARITHM_VARIETY_MIN_TIER = 50
private const val TRICK_SHARE = 0.3
private const val TRICK_FREE_SHARE = 0.2

fun cryptarithmQuotaReason(
    difficulty: Difficulty,
    usage: CryptarithmTierUsage,
    trickTypes: Set<CryptarithmTechnique>,
): String? {
    val tierSize = maxOf(usage.total + 1, CRYPTARITHM_VARIETY_MIN_TIER)
    val trickCap = (tierSize * TRICK_SHARE).toInt()
    trickTypes.sortedBy { it.ordinal }.firstOrNull { (usage.trickCounts[it] ?: 0) + 1 > trickCap }?.let { return "quota $it" }
    val trickFreeCap = (tierSize * TRICK_FREE_SHARE).toInt()
    if (difficulty != Difficulty.EASY && trickTypes.isEmpty() && usage.trickFree + 1 > trickFreeCap) return "quota trick-free"
    return null
}

fun cryptarithmTierUsage(entries: List<CryptarithmPuzzleEntry>): CryptarithmTierUsage =
    entries.fold(CryptarithmTierUsage.EMPTY) { usage, entry -> usage.plus(entry, gradeCryptarithm(entry)) }

fun pickCryptarithmSeeds(difficulty: Difficulty, usage: CryptarithmTierUsage, random: Random): List<CryptarithmSeed> {
    val count = when (difficulty) {
        Difficulty.EASY -> 0
        Difficulty.MEDIUM -> if (random.nextDouble() < 0.85) 1 else 0
        Difficulty.HARD -> 1 + random.nextInt(2)
        Difficulty.EXPERT -> 2 + random.nextInt(2)
    }
    val available = cryptarithmSeedsFor(difficulty).shuffled(random).sortedBy { usage.trickCounts[it.technique] ?: 0 }
    val picked = available.take(count).toMutableList()
    if (difficulty == Difficulty.EXPERT && picked.none { it.tier == 3 }) {
        cryptarithmSeedsFor(difficulty).filter { it.tier == 3 }.minByOrNull { usage.trickCounts[it.technique] ?: 0 }?.let { picked[0] = it }
    }
    return picked
}

fun cryptarithmLetterTarget(difficulty: Difficulty, layout: String, usage: CryptarithmTierUsage, random: Random): Int {
    val range = cryptarithmTierShape(difficulty, layout).letters
    val fewest = range.minOf { usage.letterCounts[it] ?: 0 }
    val candidates = range.filter { (usage.letterCounts[it] ?: 0) == fewest }
    return candidates[random.nextInt(candidates.size)]
}

sealed interface CryptarithmAttempt {
    data class Accepted(val entry: CryptarithmPuzzleEntry, val key: String, val grading: CryptarithmGrading) : CryptarithmAttempt

    data class Rejected(val reason: String) : CryptarithmAttempt
}

private fun lettersOf(draft: CryptarithmDraft): List<Char> = draft.answer.keys.sorted()

internal fun <T> cryptarithmCombinations(items: List<T>, size: Int): List<List<T>> = when {
    size == 0 -> listOf(emptyList())
    items.size < size -> emptyList()
    else -> cryptarithmCombinations(items.drop(1), size - 1).map { listOf(items[0]) + it } + cryptarithmCombinations(items.drop(1), size)
}

internal fun gradingReason(grading: CryptarithmGrading, target: Difficulty): String = when {
    !grading.result.freeChoiceHolds -> "free choice"
    !grading.result.solved -> "unsolved"
    grading.grade == null -> "not unique"
    grading.grade != target.key -> "wrong tier ${grading.grade}"
    else -> "shape"
}

private fun acceptable(grading: CryptarithmGrading, target: Difficulty): Boolean =
    grading.grade == target.key && grading.shapeOk && (cryptarithmAllowsFreeChoice(target.key) || grading.answers == 1)

fun chooseCryptarithmGivens(draft: CryptarithmDraft, difficulty: Difficulty, random: Random): CryptarithmDraft? =
    chooseGivens(draft, difficulty, random).first

private fun chooseGivens(draft: CryptarithmDraft, difficulty: Difficulty, random: Random): Pair<CryptarithmDraft?, String> {
    val shape = cryptarithmTierShape(difficulty, draft.layout)
    var reason = "no givens"
    val choices = cryptarithmCombinations(lettersOf(draft), shape.givens).shuffled(random).take(GIVEN_CHOICES)
    for (letters in choices) {
        val candidate = draft.copy(givens = letters.associateWith { draft.answer.getValue(it) })
        val entry = candidate.toEntry("probe", difficulty)
        val quick = solveCryptarithm(entry.toPuzzle(), maxTier = difficulty.ordinal, allowFreeChoice = true)
        if (!quick.solved) {
            reason = if (!quick.freeChoiceHolds) "free choice" else "too hard"
            continue
        }
        val grading = gradeCryptarithm(entry)
        if (acceptable(grading, difficulty)) return candidate to ""
        reason = gradingReason(grading, difficulty)
    }
    return null to reason
}

fun finishCryptarithmAttempt(draft: CryptarithmDraft, difficulty: Difficulty, id: String): CryptarithmAttempt {
    val entry = draft.toEntry(id, difficulty)
    if (cryptarithmShapeProblems(entry).isNotEmpty()) return CryptarithmAttempt.Rejected("bad shape")
    val grading = gradeCryptarithm(entry)
    if (!acceptable(grading, difficulty)) return CryptarithmAttempt.Rejected(gradingReason(grading, difficulty))
    val flagged = entry.copy(manyAnswers = grading.answers > 1)
    return CryptarithmAttempt.Accepted(flagged, cryptarithmDedupKey(flagged), grading)
}

fun attemptCryptarithm(
    difficulty: Difficulty,
    layout: String,
    usage: CryptarithmTierUsage,
    id: String,
    random: Random,
): CryptarithmAttempt {
    val effectiveLayout = if (difficulty == Difficulty.EASY) CRYPTARITHM_LAYOUT_LINES else layout
    val seeds = if (effectiveLayout == CRYPTARITHM_LAYOUT_GRID) emptyList() else pickCryptarithmSeeds(difficulty, usage, random)
    val letterTarget = cryptarithmLetterTarget(difficulty, effectiveLayout, usage, random)
    val draft = buildCryptarithmDraft(difficulty, effectiveLayout, seeds, letterTarget, random)
        ?: return CryptarithmAttempt.Rejected("no draft")
    return when (difficulty) {
        Difficulty.EASY, Difficulty.MEDIUM -> {
            val (withGivens, reason) = chooseGivens(draft, difficulty, random)
            if (withGivens == null) CryptarithmAttempt.Rejected(reason) else finishCryptarithmAttempt(withGivens, difficulty, id)
        }
        Difficulty.HARD, Difficulty.EXPERT -> hardenCryptarithmAttempt(draft, difficulty, id, random)
    }
}
