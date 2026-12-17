package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmTechnique
import kotlin.random.Random

private const val SEED_TRIES = 60

enum class CryptarithmSeed(val technique: CryptarithmTechnique, val tier: Int) {
    REVERSAL(CryptarithmTechnique.REVERSAL, 1),
    ZERO_AND_ONE(CryptarithmTechnique.ZERO_AND_ONE, 1),
    SQUARE(CryptarithmTechnique.SQUARES, 1),
    UNITS(CryptarithmTechnique.UNITS_DIGIT, 1),
    ODD_EVEN(CryptarithmTechnique.ODD_AND_EVEN, 1),
    SAME_DIGIT(CryptarithmTechnique.SAME_DIGIT_NUMBERS, 2),
    DIVISIBILITY(CryptarithmTechnique.DIVISIBILITY, 2),
    NINES(CryptarithmTechnique.CASTING_OUT_NINES, 2),
    CARRY_CHAIN(CryptarithmTechnique.CARRY_CHAIN, 3),
    POWER(CryptarithmTechnique.POWER_DIGITS, 3),
}

fun cryptarithmSeedsFor(difficulty: Difficulty): List<CryptarithmSeed> =
    CryptarithmSeed.entries.filter { it.tier <= difficulty.ordinal }

private fun fits(word: String?, shape: CryptarithmTierShape): String? = word?.takeIf { it.length <= shape.maxWordLength }

private fun reversalLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val x = b.randomDigit(allowZero = false) ?: return null
    val y = b.randomDigit(allowZero = false) ?: return null
    if (x == y) return null
    val word = "${b.letterFor(x) ?: return null}${b.letterFor(y) ?: return null}"
    val reversed = word.reversed()
    return if (random.nextBoolean()) {
        val result = fits(b.wordFor(11L * (x + y)), shape) ?: return null
        "$word + $reversed = $result"
    } else {
        val (high, low) = if (x > y) word to reversed else reversed to word
        val result = fits(b.wordFor(9L * kotlin.math.abs(x - y)), shape) ?: return null
        "$high - $low = $result"
    }
}

private fun zeroOneLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val length = 1 + random.nextInt(shape.maxWordLength)
    val value = b.randomNumber(length) ?: return null
    val word = b.wordFor(value) ?: return null
    return when (random.nextInt(3)) {
        0 -> b.letterFor(1)?.takeIf { it !in word }?.let { "$word * $it = $word" }
        1 -> b.letterFor(0)?.takeIf { it !in word }?.let { "$word + $it = $word" }
        else -> b.letterFor(0)?.takeIf { it !in word }?.let { "$word - $it = $word" }
    }
}

private fun squareLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val x = b.randomDigit(range = 2..9) ?: return null
    val letter = b.letterFor(x) ?: return null
    val result = fits(b.wordFor(x.toLong() * x), shape) ?: return null
    return if (shape.roots && random.nextBoolean()) "sqrt($result) = $letter" else "$letter * $letter = $result"
}

private fun unitsLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val first = b.randomNumber(2) ?: return null
    val word = b.wordFor(first) ?: return null
    val factor = if (random.nextBoolean()) (first % 10).toInt() else (b.randomDigit(range = 2..9) ?: return null)
    val factorLetter = b.letterFor(factor) ?: return null
    val result = fits(b.wordFor(first * factor), shape) ?: return null
    return "$word * $factorLetter = $result"
}

private fun oddEvenLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val length = 1 + random.nextInt(shape.maxWordLength - 1).coerceAtLeast(0)
    val value = b.randomNumber(length) ?: return null
    val word = b.wordFor(value) ?: return null
    val result = fits(b.wordFor(value * 2), shape) ?: return null
    if (result == word) return null
    return "$word + $word = $result"
}

private val SAME_DIGIT_PRODUCTS = listOf(37 to 3, 37 to 6, 37 to 9, 74 to 3, 74 to 6, 74 to 9)

private fun sameDigitLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    if (shape.maxWordLength >= 3 && random.nextBoolean()) {
        val (number, factor) = SAME_DIGIT_PRODUCTS[random.nextInt(SAME_DIGIT_PRODUCTS.size)]
        val word = b.wordFor(number.toLong()) ?: return null
        val factorLetter = b.letterFor(factor) ?: return null
        val result = b.wordFor(number.toLong() * factor) ?: return null
        return "$word * $factorLetter = $result"
    }
    val digit = 1 + random.nextInt(9)
    val total = 11L * digit
    val first = 10 + random.nextInt((total - 10).toInt().coerceAtLeast(1))
    val second = total - first
    if (second < 1) return null
    val left = b.wordFor(first.toLong()) ?: return null
    val right = b.wordFor(second) ?: return null
    val result = b.wordFor(total) ?: return null
    return "$left + $right = $result"
}

private fun divisibilityLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val divisor = listOf(2, 3, 5, 9)[random.nextInt(4)]
    val divisorLetter = b.letterFor(divisor) ?: return null
    val quotient = b.randomNumber(1 + random.nextInt(2)) ?: return null
    if (quotient < 2) return null
    val dividend = fits(b.wordFor(quotient * divisor), shape) ?: return null
    val quotientWord = b.wordFor(quotient) ?: return null
    return "$dividend / $divisorLetter = $quotientWord"
}

private fun ninesLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val first = b.randomNumber(2) ?: return null
    val second = b.randomNumber(1 + random.nextInt(2)) ?: return null
    val left = b.wordFor(first) ?: return null
    val right = b.wordFor(second) ?: return null
    val result = fits(b.wordFor(first + second), shape) ?: return null
    if (result.none { it in left || it in right }) return null
    return "$left + $right = $result"
}

private fun carryChainLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val length = shape.maxWordLength - 1
    if (length < 2) return null
    val first = b.randomNumber(length) ?: return null
    val second = b.randomNumber(length) ?: return null
    val total = first + second
    if (total.toString().length != length + 1) return null
    val result = b.wordFor(total) ?: return null
    return "${b.wordFor(first) ?: return null} + ${b.wordFor(second) ?: return null} = $result"
}

private fun powerLine(b: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val exponent = 2 + random.nextInt(2)
    val base = b.randomDigit(range = 2..9) ?: return null
    var power = 1L
    repeat(exponent) { power *= base }
    if (power < 10 || power > 999) return null
    val result = fits(b.wordFor(power), shape) ?: return null
    return "${b.letterFor(base) ?: return null} ^ ${b.letterFor(exponent) ?: return null} = $result"
}

internal fun seedLine(seed: CryptarithmSeed, builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? =
    builder.attempt(SEED_TRIES) { trial ->
        when (seed) {
            CryptarithmSeed.REVERSAL -> reversalLine(trial, shape, random)
            CryptarithmSeed.ZERO_AND_ONE -> zeroOneLine(trial, shape, random)
            CryptarithmSeed.SQUARE -> squareLine(trial, shape, random)
            CryptarithmSeed.UNITS -> unitsLine(trial, shape, random)
            CryptarithmSeed.ODD_EVEN -> oddEvenLine(trial, shape, random)
            CryptarithmSeed.SAME_DIGIT -> sameDigitLine(trial, shape, random)
            CryptarithmSeed.DIVISIBILITY -> divisibilityLine(trial, shape, random)
            CryptarithmSeed.NINES -> ninesLine(trial, shape, random)
            CryptarithmSeed.CARRY_CHAIN -> carryChainLine(trial, shape, random)
            CryptarithmSeed.POWER -> powerLine(trial, shape, random)
        }?.takeIf { trial.isFair(it) }
    }

fun seedEquation(seed: CryptarithmSeed, answer: MutableMap<Char, Int>, shape: CryptarithmTierShape, random: Random): String? {
    val builder = CryptarithmAnswerBuilder(shape.letters.last, random, answer)
    val line = seedLine(seed, builder, shape, random) ?: return null
    answer.putAll(builder.answer)
    return line
}
