package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.countCryptarithmSolutions
import com.quietgrid.engine.cryptarithm.cryptarithmDedupKey
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.findCryptarithmSolution
import com.quietgrid.engine.cryptarithm.toPuzzle
import com.quietgrid.engine.cryptarithm.toStringDigits
import kotlin.random.Random

private const val ONE_LETTER_WORDS = "A I"

data class CryptarithmWordSumShape(val letters: IntRange, val resultLength: IntRange, val maxGivens: Int)

fun cryptarithmWordSumShape(difficulty: Difficulty): CryptarithmWordSumShape = when (difficulty) {
    Difficulty.EASY -> CryptarithmWordSumShape(3..5, 3..3, maxGivens = 1)
    Difficulty.MEDIUM -> CryptarithmWordSumShape(5..7, 3..4, maxGivens = 1)
    Difficulty.HARD -> CryptarithmWordSumShape(6..8, 4..5, maxGivens = 1)
    Difficulty.EXPERT -> CryptarithmWordSumShape(8..10, 5..6, maxGivens = 2)
}

class CryptarithmWordList(words: List<String>) {
    val all: List<String> = (words + ONE_LETTER_WORDS.split(' ')).map { it.trim().uppercase() }.filter { it.isNotEmpty() }.distinct()
    val set: Set<String> = all.toSet()
    private val byLength: Map<Int, List<String>> = all.groupBy { it.length }

    fun ofLength(length: Int): List<String> = byLength[length].orEmpty()

    companion object {
        fun load(): CryptarithmWordList {
            val stream = requireNotNull(CryptarithmWordList::class.java.getResourceAsStream("/cryptarithm_words_en.txt"))
            return CryptarithmWordList(stream.bufferedReader().readLines())
        }
    }
}

fun cryptarithmWordSumLine(addends: List<String>, result: String): String = addends.joinToString(" + ") + " = " + result

fun cryptarithmWordSumWords(entry: CryptarithmPuzzleEntry): List<String> =
    entry.lines.singleOrNull()?.split(' ')?.filter { token -> token.isNotEmpty() && token.all { it in 'A'..'Z' } }.orEmpty()

private const val MAX_BASE_ANSWERS = 40
private const val GIVEN_TRIES = 24

private fun <T> pick(items: List<T>, random: Random): T? = if (items.isEmpty()) null else items[random.nextInt(items.size)]

fun drawCryptarithmWordSumLine(difficulty: Difficulty, words: CryptarithmWordList, random: Random): String? {
    val shape = cryptarithmWordSumShape(difficulty)
    val resultLength = shape.resultLength.first + random.nextInt(shape.resultLength.last - shape.resultLength.first + 1)
    val result = pick(words.ofLength(resultLength), random) ?: return null
    val firstLength = if (random.nextBoolean()) resultLength - 1 else resultLength
    val first = pick(words.ofLength(firstLength), random) ?: return null
    val second = pick(words.ofLength(1 + random.nextInt(firstLength)), random) ?: return null
    if (first == second || result == first || result == second) return null
    if ((first + second + result).toSet().size !in shape.letters) return null
    return cryptarithmWordSumLine(listOf(first, second), result)
}

private fun wordSumEntry(line: String, difficulty: Difficulty, givens: Map<Char, Int>, answer: Map<Char, Int>) = CryptarithmPuzzleEntry(
    id = "pending",
    difficulty = difficulty.key,
    layout = CRYPTARITHM_LAYOUT_LINES,
    lines = listOf(line),
    givens = givens.toStringDigits(),
    solution = answer.toStringDigits(),
)

fun attemptCryptarithmWordSum(difficulty: Difficulty, words: CryptarithmWordList, random: Random): CryptarithmAttempt {
    val line = drawCryptarithmWordSumLine(difficulty, words, random) ?: return CryptarithmAttempt.Rejected("no words")
    val bare = wordSumEntry(line, difficulty, emptyMap(), emptyMap()).toPuzzle()
    val answers = countCryptarithmSolutions(bare, cap = MAX_BASE_ANSWERS)
    if (answers == 0) return CryptarithmAttempt.Rejected("no answer")
    if (answers >= MAX_BASE_ANSWERS) return CryptarithmAttempt.Rejected("too many answers")
    val answer = findCryptarithmSolution(bare, emptyMap(), null) ?: return CryptarithmAttempt.Rejected("no answer")
    val letters = answer.keys.sorted()
    var reason = "no givens"
    for (count in 0..cryptarithmWordSumShape(difficulty).maxGivens) {
        val choices = cryptarithmCombinations(letters, count).shuffled(random).take(GIVEN_TRIES)
        var tooEasy = 0
        for (choice in choices) {
            val entry = wordSumEntry(line, difficulty, choice.associateWith { answer.getValue(it) }, answer)
            if (countCryptarithmSolutions(entry.toPuzzle(), cap = 2) != 1) {
                reason = "not unique"
                continue
            }
            when (val attempt = finishCryptarithmWordSum(entry, difficulty, words)) {
                is CryptarithmAttempt.Accepted -> return attempt
                is CryptarithmAttempt.Rejected -> {
                    reason = attempt.reason
                    if (attempt.reason.startsWith("wrong tier") && cryptarithmTierIndex(attempt.reason.removePrefix("wrong tier ")) < difficulty.ordinal) tooEasy++
                }
            }
        }
        if (choices.isNotEmpty() && tooEasy == choices.size) break
    }
    return CryptarithmAttempt.Rejected(reason)
}

private fun cryptarithmTierIndex(key: String): Int = Difficulty.entries.indexOfFirst { it.key == key }.let { if (it < 0) Int.MAX_VALUE else it }

fun finishCryptarithmWordSum(entry: CryptarithmPuzzleEntry, difficulty: Difficulty, words: CryptarithmWordList): CryptarithmAttempt {
    if (cryptarithmShapeProblems(entry) { words }.isNotEmpty()) return CryptarithmAttempt.Rejected("bad shape")
    val grading = gradeCryptarithm(entry)
    if (grading.grade != difficulty.key || !grading.shapeOk || grading.answers != 1) {
        return CryptarithmAttempt.Rejected(gradingReason(grading, difficulty))
    }
    return CryptarithmAttempt.Accepted(entry, cryptarithmDedupKey(entry), grading)
}
