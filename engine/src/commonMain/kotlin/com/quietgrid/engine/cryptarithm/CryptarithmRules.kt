package com.quietgrid.engine.cryptarithm

enum class CryptarithmLineStatus { TRUE, FALSE, OPEN }

internal fun cryptarithmEquationStatus(equation: CryptarithmEquation, values: IntArray): CryptarithmLineStatus {
    val left = evaluateCryptarithmValue(equation.left, values)
    val right = evaluateCryptarithmValue(equation.right, values)
    return when {
        left == CRYPTARITHM_OPEN || right == CRYPTARITHM_OPEN -> CryptarithmLineStatus.OPEN
        left == CRYPTARITHM_INVALID || right == CRYPTARITHM_INVALID -> CryptarithmLineStatus.FALSE
        left == right -> CryptarithmLineStatus.TRUE
        else -> CryptarithmLineStatus.FALSE
    }
}

fun cryptarithmLineStatus(equation: CryptarithmEquation, digits: Map<Char, Int>): CryptarithmLineStatus {
    if (equation.letters.any { it !in digits }) return CryptarithmLineStatus.OPEN
    return cryptarithmEquationStatus(equation, cryptarithmDigitArray(digits))
}

fun isCryptarithmSolved(puzzle: CryptarithmPuzzle, digits: Map<Char, Int>): Boolean {
    val values = puzzle.letters.map { digits[it] ?: return false }
    if (values.toSet().size != values.size) return false
    if (puzzle.leadingLetters.any { digits[it] == 0 }) return false
    return puzzle.equations.all { cryptarithmLineStatus(it, digits) == CryptarithmLineStatus.TRUE }
}
