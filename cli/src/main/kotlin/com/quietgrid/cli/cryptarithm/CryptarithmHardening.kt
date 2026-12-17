package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_EXPERT_MAX_DEPTH
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_HARD_MAX_DEPTH
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_MIN_STEPS
import com.quietgrid.engine.cryptarithm.CryptarithmGrading
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import kotlin.random.Random

const val CRYPTARITHM_STALL_BUDGET = 40
private const val MOVE_TRIES = 20
private const val SEED_LINE_CHANCE = 0.5

private enum class ClimbMove { REPLACE, ADD, DROP, OPERATOR, NUMBER }

private val WORD_TOKEN = Regex("^(\\(*)([A-Z]+)(\\)*)$")

private fun compareScores(a: List<Int>, b: List<Int>): Int {
    for (i in a.indices) {
        val order = a[i].compareTo(b[i])
        if (order != 0) return order
    }
    return 0
}

private fun climbScore(grading: CryptarithmGrading, difficulty: Difficulty): List<Int> {
    val profile = grading.profile
    val expert = difficulty == Difficulty.EXPERT
    val tierOk = profile.tierRank <= difficulty.ordinal
    val trickFloor = if (expert) 2 else 0
    val trickCeiling = if (expert) Int.MAX_VALUE else 2
    val trickFit = when {
        profile.trickSteps < trickFloor -> profile.trickSteps - trickFloor
        profile.trickSteps > trickCeiling -> trickCeiling - profile.trickSteps
        else -> 0
    }
    val maxDepth = if (expert) CRYPTARITHM_EXPERT_MAX_DEPTH else CRYPTARITHM_HARD_MAX_DEPTH
    return listOf(
        if (grading.answers == 1) 1 else 0,
        if (grading.result.solved) 1 else 0,
        if (tierOk) 1 else 0,
        if (tierOk) profile.tierRank else -profile.tierRank,
        trickFit,
        if (expert) minOf(profile.chainedTricks, 1) else 0,
        if (profile.maxWhatIfDepth <= maxDepth) 1 else 0,
        minOf(profile.realSteps, CRYPTARITHM_MIN_STEPS.getValue(difficulty.key)),
    )
}

private fun reached(grading: CryptarithmGrading, difficulty: Difficulty): Boolean =
    grading.grade == difficulty.key && grading.shapeOk && grading.answers == 1

private fun newLine(builder: CryptarithmAnswerBuilder, difficulty: Difficulty, shape: CryptarithmTierShape, random: Random): String? {
    if (random.nextDouble() < SEED_LINE_CHANCE) {
        val seeds = cryptarithmSeedsFor(difficulty)
        return seedLine(seeds[random.nextInt(seeds.size)], builder, shape, random)
    }
    return fillerLine(builder, difficulty, shape, random, allowCarry = true)
}

private fun withResult(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, left: String, operands: List<String>): String? {
    val value = builder.valueOfText(left) ?: return null
    val result = builder.wordFor(value)?.takeIf { it.length <= shape.maxWordLength } ?: return null
    if (result in operands) return null
    return "$left = $result".takeIf { builder.isFair(it) }
}

private fun changeOperator(line: String, builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val tokens = line.substringBefore(" = ").split(" ").toMutableList()
    val operators = gridOperators(shape)
    val positions = tokens.indices.filter { tokens[it] in operators }
    if (positions.isEmpty()) return null
    val position = positions[random.nextInt(positions.size)]
    val choices = operators - tokens[position]
    tokens[position] = choices[random.nextInt(choices.size)]
    return withResult(builder, shape, tokens.joinToString(" "), tokens.mapNotNull { WORD_TOKEN.find(it)?.groupValues?.get(2) })
}

private fun changeNumber(line: String, builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val tokens = line.substringBefore(" = ").split(" ").toMutableList()
    val positions = tokens.indices.filter { WORD_TOKEN.matches(tokens[it]) }
    if (positions.isEmpty()) return null
    val position = positions[random.nextInt(positions.size)]
    val (_, open, word, close) = WORD_TOKEN.find(tokens[position])?.groupValues ?: return null
    val value = builder.randomNumber(word.length) ?: return null
    val replacement = builder.wordFor(value) ?: return null
    if (replacement == word) return null
    tokens[position] = "$open$replacement$close"
    return withResult(builder, shape, tokens.joinToString(" "), tokens.mapNotNull { WORD_TOKEN.find(it)?.groupValues?.get(2) })
}

private fun lineMove(
    lines: List<String>,
    builder: CryptarithmAnswerBuilder,
    difficulty: Difficulty,
    shape: CryptarithmTierShape,
    random: Random,
): List<String>? {
    val index = random.nextInt(lines.size)
    val next = lines.toMutableList()
    when (ClimbMove.entries[random.nextInt(ClimbMove.entries.size)]) {
        ClimbMove.REPLACE -> next[index] = newLine(builder, difficulty, shape, random) ?: return null
        ClimbMove.ADD -> {
            if (lines.size >= shape.lines.last) return null
            next.add(random.nextInt(lines.size + 1), newLine(builder, difficulty, shape, random) ?: return null)
        }
        ClimbMove.DROP -> {
            if (lines.size <= shape.lines.first) return null
            next.removeAt(index)
        }
        ClimbMove.OPERATOR -> next[index] = changeOperator(lines[index], builder, shape, random) ?: return null
        ClimbMove.NUMBER -> next[index] = changeNumber(lines[index], builder, shape, random) ?: return null
    }
    return next.takeIf { it.distinct().size == it.size }
}

private fun gridMove(grid: List<List<String>>, builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): List<List<String>>? {
    val parts = cryptarithmGridParts(grid)
    val n = parts.cells.size
    val operators = gridOperators(shape)
    fun otherOperator(current: String): String = (operators - current).let { it[random.nextInt(it.size)] }
    fun word(): String? = operandWord(builder, shape, random, gridCellLength(shape))
    val next = when (ClimbMove.entries[random.nextInt(ClimbMove.entries.size)]) {
        ClimbMove.REPLACE -> {
            val row = random.nextInt(n)
            val cells = parts.cells.toMutableList()
            cells[row] = List(n) { word() ?: return null }
            parts.copy(cells = cells)
        }
        ClimbMove.OPERATOR -> when (random.nextInt(3)) {
            0 -> {
                val row = random.nextInt(n)
                val col = random.nextInt(n - 1)
                parts.copy(across = parts.across.mapIndexed { r, ops -> if (r != row) ops else ops.mapIndexed { c, op -> if (c == col) otherOperator(op) else op } })
            }
            1 -> {
                val row = random.nextInt(n - 1)
                val col = random.nextInt(n)
                parts.copy(down = parts.down.mapIndexed { r, ops -> if (r != row) ops else ops.mapIndexed { c, op -> if (c == col) otherOperator(op) else op } })
            }
            else -> {
                val row = random.nextInt(n - 1)
                parts.copy(resultOps = parts.resultOps.mapIndexed { r, op -> if (r == row) otherOperator(op) else op })
            }
        }
        ClimbMove.ADD, ClimbMove.DROP, ClimbMove.NUMBER -> {
            val row = random.nextInt(n)
            val col = random.nextInt(n)
            val replacement = word() ?: return null
            parts.copy(cells = parts.cells.mapIndexed { r, cells -> if (r != row) cells else cells.mapIndexed { c, cell -> if (c == col) replacement else cell } })
        }
    }
    return assembleCryptarithmGrid(builder, shape, next)?.takeIf { it != grid }
}

private fun climbMove(draft: CryptarithmDraft, difficulty: Difficulty, letterCap: Int, random: Random): CryptarithmDraft? {
    val shape = cryptarithmTierShape(difficulty, draft.layout)
    val builder = CryptarithmAnswerBuilder(letterCap, random, draft.answer)
    val moved = builder.attempt(MOVE_TRIES) { trial ->
        if (draft.layout == CRYPTARITHM_LAYOUT_GRID) {
            gridMove(draft.grid, trial, shape, random)?.let { draft.copy(grid = it) }
        } else {
            lineMove(draft.lines, trial, difficulty, shape, random)?.let { draft.copy(lines = it) }
        }
    } ?: return null
    val used = moved.usedLetters
    if (used.size !in shape.letters) return null
    return moved.copy(answer = builder.answer.filterKeys { it in used })
}

internal fun climbCryptarithm(
    draft: CryptarithmDraft,
    difficulty: Difficulty,
    random: Random,
    stallBudget: Int,
): Pair<CryptarithmDraft?, CryptarithmGrading> {
    val letterCap = draft.answer.size
    var current = draft
    var grading = gradeCryptarithm(current.toEntry("climb", difficulty))
    var score = climbScore(grading, difficulty)
    var stalls = 0
    while (!reached(grading, difficulty)) {
        if (stalls >= stallBudget) return null to grading
        val candidate = climbMove(current, difficulty, letterCap, random)
        if (candidate == null) {
            stalls++
            continue
        }
        val candidateGrading = gradeCryptarithm(candidate.toEntry("climb", difficulty))
        val candidateScore = climbScore(candidateGrading, difficulty)
        val order = compareScores(candidateScore, score)
        if (order >= 0) {
            current = candidate
            grading = candidateGrading
            score = candidateScore
        }
        if (order > 0) stalls = 0 else stalls++
    }
    return current to grading
}

fun hardenCryptarithm(
    draft: CryptarithmDraft,
    difficulty: Difficulty,
    random: Random,
    stallBudget: Int = CRYPTARITHM_STALL_BUDGET,
): CryptarithmDraft? = climbCryptarithm(draft, difficulty, random, stallBudget).first

internal fun hardenCryptarithmAttempt(draft: CryptarithmDraft, difficulty: Difficulty, id: String, random: Random): CryptarithmAttempt {
    val (hardened, grading) = climbCryptarithm(draft, difficulty, random, CRYPTARITHM_STALL_BUDGET)
    return if (hardened == null) {
        CryptarithmAttempt.Rejected("stalled ${gradingReason(grading, difficulty)}")
    } else {
        finishCryptarithmAttempt(hardened, difficulty, id)
    }
}
