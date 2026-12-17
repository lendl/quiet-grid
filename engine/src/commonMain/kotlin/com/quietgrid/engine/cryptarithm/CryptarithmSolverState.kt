package com.quietgrid.engine.cryptarithm

internal const val CRYPTARITHM_ALL_DIGITS = (1 shl 10) - 1

internal fun digitsOfMask(mask: Int): List<Int> = (0..9).filter { mask and (1 shl it) != 0 }

internal fun maskOf(digits: Collection<Int>): Int = digits.filter { it in 0..9 }.fold(0) { mask, digit -> mask or (1 shl digit) }

class CryptarithmSolverState private constructor(
    val puzzle: CryptarithmPuzzle,
    private val masks: IntArray,
    private val fixedDigits: IntArray,
    private val narrowing: Array<MutableList<Int>>,
    private val derivedEquations: MutableList<CryptarithmDerived>,
    private val steps: MutableList<CryptarithmStep>,
) {
    constructor(puzzle: CryptarithmPuzzle) : this(
        puzzle,
        IntArray(26),
        IntArray(26) { -1 },
        Array(26) { mutableListOf() },
        mutableListOf(),
        mutableListOf(),
    ) {
        for (letter in puzzle.letters) masks[letter - 'A'] = CRYPTARITHM_ALL_DIGITS
        for (letter in puzzle.leadingLetters) masks[letter - 'A'] = masks[letter - 'A'] and 1.inv()
        for ((letter, digit) in puzzle.givens) fix(letter, digit)
    }

    val derived: List<CryptarithmDerived> get() = derivedEquations

    val history: List<CryptarithmStep> get() = steps

    val isSolved: Boolean get() = puzzle.letters.all { fixedDigits[it - 'A'] >= 0 }

    val hasContradiction: Boolean get() = puzzle.letters.any { masks[it - 'A'] == 0 }

    val openLetters: List<Char> get() = puzzle.letters.filter { fixedDigits[it - 'A'] < 0 }

    private fun inPuzzle(letter: Char): Boolean = letter in 'A'..'Z' && letter in puzzle.letters

    fun candidates(letter: Char): Set<Int> = if (inPuzzle(letter)) digitsOfMask(masks[letter - 'A']).toSet() else emptySet()

    internal fun candidateMask(letter: Char): Int = if (inPuzzle(letter)) masks[letter - 'A'] else 0

    fun fixedDigit(letter: Char): Int? = if (inPuzzle(letter)) fixedDigits[letter - 'A'].takeIf { it >= 0 } else null

    fun fixedMap(): Map<Char, Int> = puzzle.letters.mapNotNull { letter -> fixedDigit(letter)?.let { letter to it } }.toMap()

    fun candidateMap(): Map<Char, Set<Int>> = puzzle.letters.associateWith(::candidates)

    internal fun digitArray(): IntArray = fixedDigits.copyOf()

    fun remove(letter: Char, digits: Set<Int>) {
        if (!inPuzzle(letter)) return
        masks[letter - 'A'] = masks[letter - 'A'] and maskOf(digits).inv()
    }

    fun fix(letter: Char, digit: Int) {
        if (!inPuzzle(letter)) return
        val bit = 1 shl digit
        masks[letter - 'A'] = masks[letter - 'A'] and bit
        fixedDigits[letter - 'A'] = digit
        for (other in puzzle.letters) if (other != letter) masks[other - 'A'] = masks[other - 'A'] and bit.inv()
    }

    fun lastNarrowedBy(letter: Char): Int? = if (inPuzzle(letter)) narrowing[letter - 'A'].lastOrNull() else null

    fun narrowedBy(letter: Char): List<Int> = if (inPuzzle(letter)) narrowing[letter - 'A'].toList() else emptyList()

    fun apply(step: CryptarithmStep) {
        val index = steps.size
        for ((letter, digits) in step.removed) {
            val before = candidateMask(letter)
            remove(letter, digits)
            if (candidateMask(letter) != before) narrowing[letter - 'A'] += index
        }
        for ((letter, digit) in step.fixed) {
            if (!inPuzzle(letter)) continue
            fix(letter, digit)
            narrowing[letter - 'A'] += index
        }
        step.derived?.let { derivedEquations += it }
        steps += step
    }

    fun copy(): CryptarithmSolverState = CryptarithmSolverState(
        puzzle,
        masks.copyOf(),
        fixedDigits.copyOf(),
        Array(26) { narrowing[it].toMutableList() },
        derivedEquations.toMutableList(),
        steps.toMutableList(),
    )
}
