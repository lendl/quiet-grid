package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmEquation
import com.quietgrid.engine.cryptarithm.CryptarithmExpression
import com.quietgrid.engine.cryptarithm.CryptarithmOperator
import com.quietgrid.engine.cryptarithm.evaluateCryptarithm

private val IDENTITY_OPERATORS = setOf(CryptarithmOperator.PLUS, CryptarithmOperator.MINUS, CryptarithmOperator.TIMES)
private val COMMUTATIVE = setOf(CryptarithmOperator.PLUS, CryptarithmOperator.TIMES)
private val TRIVIAL_VALUES = setOf(0L, 1L)

private fun isIdentitySide(word: CryptarithmExpression, other: CryptarithmExpression): Boolean {
    if (word !is CryptarithmExpression.Word || other !is CryptarithmExpression.Binary) return false
    if (other.operator !in IDENTITY_OPERATORS) return false
    fun single(expression: CryptarithmExpression): Boolean = expression is CryptarithmExpression.Word && expression.letters.length == 1
    return (other.left == word && single(other.right)) || (other.operator in COMMUTATIVE && other.right == word && single(other.left))
}

private fun isIdentityLine(equation: CryptarithmEquation): Boolean =
    isIdentitySide(equation.right, equation.left) || isIdentitySide(equation.left, equation.right)

private fun signedTerms(expression: CryptarithmExpression, sign: Int): List<Pair<CryptarithmExpression, Int>> = when {
    expression is CryptarithmExpression.Binary && expression.operator == CryptarithmOperator.PLUS ->
        signedTerms(expression.left, sign) + signedTerms(expression.right, sign)
    expression is CryptarithmExpression.Binary && expression.operator == CryptarithmOperator.MINUS ->
        signedTerms(expression.left, sign) + signedTerms(expression.right, -sign)
    else -> listOf(expression to sign)
}

private fun cancels(expression: CryptarithmExpression): Boolean {
    val terms = signedTerms(expression, 1)
    return terms.any { (term, sign) -> terms.any { (other, otherSign) -> other == term && otherSign == -sign } }
}

private fun collapses(expression: CryptarithmExpression.Binary, digits: Map<Char, Int>): Boolean {
    val left = evaluateCryptarithm(expression.left, digits)
    val right = evaluateCryptarithm(expression.right, digits)
    return when (expression.operator) {
        CryptarithmOperator.TIMES -> left in TRIVIAL_VALUES || right in TRIVIAL_VALUES
        CryptarithmOperator.DIVIDE -> expression.left == expression.right || left == 0L || right == 1L
        CryptarithmOperator.POWER -> left in TRIVIAL_VALUES || right in TRIVIAL_VALUES
        CryptarithmOperator.PLUS, CryptarithmOperator.MINUS -> cancels(expression)
    }
}

private fun hasGiveAway(expression: CryptarithmExpression, digits: Map<Char, Int>): Boolean = when (expression) {
    is CryptarithmExpression.Word -> false
    is CryptarithmExpression.Root -> evaluateCryptarithm(expression.inner, digits) in TRIVIAL_VALUES || hasGiveAway(expression.inner, digits)
    is CryptarithmExpression.Binary ->
        collapses(expression, digits) || hasGiveAway(expression.left, digits) || hasGiveAway(expression.right, digits)
}

fun isCryptarithmGiveAway(equation: CryptarithmEquation, digits: Map<Char, Int>): Boolean =
    !isIdentityLine(equation) && (hasGiveAway(equation.left, digits) || hasGiveAway(equation.right, digits))
