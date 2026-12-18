package com.quietgrid.engine.cryptarithm

enum class CryptarithmTechnique(val tier: Int, val isTrick: Boolean) {
    ONLY_DIGIT_LEFT(0, false),
    ONLY_LETTER_LEFT(0, false),
    WORK_IT_OUT(0, false),
    COLUMN_WORK_OUT(0, false),
    COLUMN_CHECK(0, false),
    LEADING_ONE(0, false),
    REVERSAL(1, true),
    ZERO_AND_ONE(1, true),
    SQUARES(1, true),
    UNITS_DIGIT(1, true),
    ODD_AND_EVEN(1, true),
    LETTER_PAIR(1, false),
    CARRY_CASES(1, false),
    SIZE_CHECK(1, false),
    CASE_CHECK(1, false),
    SAME_DIGIT_NUMBERS(2, true),
    DIVISIBILITY(2, true),
    CASTING_OUT_NINES(2, true),
    CARRY_CHAIN(3, true),
    POWER_DIGITS(3, true),
    WHAT_IF(2, false),
    FREE_CHOICE(0, false),
}

class CryptarithmDerived internal constructor(
    val text: String,
    val fromStep: Int,
    val equationIndex: Int,
    val letters: Set<Char>,
    internal val test: (IntArray) -> Boolean?,
) {
    fun holds(digits: Map<Char, Int>): Boolean? = test(cryptarithmDigitArray(digits))
}

data class CryptarithmStep(
    val technique: CryptarithmTechnique,
    val equationIndex: Int = -1,
    val removed: Map<Char, Set<Int>> = emptyMap(),
    val fixed: Map<Char, Int> = emptyMap(),
    val derivedText: String? = null,
    val whatIfDepth: Int = 0,
    val searchWidth: Int = 0,
    val testedLetter: Char? = null,
    val testedDigit: Int? = null,
    val forced: List<Pair<Char, Int>> = emptyList(),
    val brokenEquationIndex: Int? = null,
    val chainedFrom: Int? = null,
    val derived: CryptarithmDerived? = null,
)
