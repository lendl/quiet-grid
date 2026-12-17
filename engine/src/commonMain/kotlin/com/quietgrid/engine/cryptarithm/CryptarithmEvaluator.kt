package com.quietgrid.engine.cryptarithm

import kotlin.math.sqrt

internal const val CRYPTARITHM_INVALID = -1L
internal const val CRYPTARITHM_OPEN = -2L

internal fun cryptarithmDigitArray(digits: Map<Char, Int>): IntArray {
    val values = IntArray(26) { -1 }
    for ((letter, digit) in digits) if (letter in 'A'..'Z') values[letter - 'A'] = digit
    return values
}

internal fun integerSquareRoot(value: Long): Long {
    if (value < 0) return -1
    var root = sqrt(value.toDouble()).toLong()
    while (root * root > value) root--
    while ((root + 1) * (root + 1) <= value) root++
    return root
}

internal fun cryptarithmPower(base: Long, exponent: Long): Long {
    if (exponent > CRYPTARITHM_MAX_EXPONENT) return CRYPTARITHM_INVALID
    if (base == 0L && exponent == 0L) return CRYPTARITHM_INVALID
    var result = 1L
    repeat(exponent.toInt()) {
        result *= base
        if (result > CRYPTARITHM_MAX_POWER) return CRYPTARITHM_INVALID
    }
    return result
}

internal fun evaluateCryptarithmValue(expression: CryptarithmExpression, values: IntArray): Long = when (expression) {
    is CryptarithmExpression.Word -> {
        var value = 0L
        for (letter in expression.letters) {
            val digit = values[letter - 'A']
            if (digit < 0) return CRYPTARITHM_OPEN
            value = value * 10 + digit
        }
        value
    }
    is CryptarithmExpression.Root -> {
        val inner = evaluateCryptarithmValue(expression.inner, values)
        if (inner < 0) {
            inner
        } else {
            val root = integerSquareRoot(inner)
            if (root * root == inner) root else CRYPTARITHM_INVALID
        }
    }
    is CryptarithmExpression.Binary -> {
        val left = evaluateCryptarithmValue(expression.left, values)
        val right = evaluateCryptarithmValue(expression.right, values)
        when {
            left == CRYPTARITHM_INVALID || right == CRYPTARITHM_INVALID -> CRYPTARITHM_INVALID
            left == CRYPTARITHM_OPEN || right == CRYPTARITHM_OPEN -> CRYPTARITHM_OPEN
            else -> applyCryptarithmOperator(expression.operator, left, right)
        }
    }
}

internal fun applyCryptarithmOperator(operator: CryptarithmOperator, left: Long, right: Long): Long = when (operator) {
    CryptarithmOperator.PLUS -> left + right
    CryptarithmOperator.MINUS -> if (left >= right) left - right else CRYPTARITHM_INVALID
    CryptarithmOperator.TIMES -> left * right
    CryptarithmOperator.DIVIDE -> if (right == 0L || left % right != 0L) CRYPTARITHM_INVALID else left / right
    CryptarithmOperator.POWER -> cryptarithmPower(left, right)
}

fun evaluateCryptarithm(expression: CryptarithmExpression, digits: Map<Char, Int>): Long? {
    val value = evaluateCryptarithmValue(expression, cryptarithmDigitArray(digits))
    return if (value < 0) null else value
}
