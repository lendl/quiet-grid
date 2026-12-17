package com.quietgrid.engine.cryptarithm

data class CryptarithmColumn(val place: Int, val plus: List<Char>, val minus: List<Char>, val result: Char?) {
    val letters: Set<Char> get() = (plus + minus + listOfNotNull(result)).toSet()
}

private fun collectChain(expression: CryptarithmExpression, out: MutableList<Pair<String, Boolean>>): Boolean = when (expression) {
    is CryptarithmExpression.Word -> {
        out += expression.letters to true
        true
    }
    is CryptarithmExpression.Binary -> {
        val right = expression.right
        if ((expression.operator == CryptarithmOperator.PLUS || expression.operator == CryptarithmOperator.MINUS) &&
            right is CryptarithmExpression.Word && collectChain(expression.left, out)
        ) {
            out += right.letters to (expression.operator == CryptarithmOperator.PLUS)
            true
        } else {
            false
        }
    }
    is CryptarithmExpression.Root -> false
}

private fun String.letterAtPlace(place: Int): Char? = getOrNull(length - 1 - place)

fun stackedSides(equation: CryptarithmEquation): Pair<CryptarithmExpression, CryptarithmExpression.Word>? {
    val right = equation.right
    val left = equation.left
    return when {
        right is CryptarithmExpression.Word -> left to right
        left is CryptarithmExpression.Word -> right to left
        else -> null
    }
}

fun stackedOperands(equation: CryptarithmEquation): List<Pair<String, Boolean>>? {
    val (sum, _) = stackedSides(equation) ?: return null
    val operands = mutableListOf<Pair<String, Boolean>>()
    return if (collectChain(sum, operands)) operands else null
}

fun stackedColumns(equation: CryptarithmEquation): List<CryptarithmColumn>? {
    val (_, result) = stackedSides(equation) ?: return null
    val operands = stackedOperands(equation) ?: return null
    val width = (operands.map { it.first.length } + result.letters.length).max()
    return (0 until width).map { place ->
        CryptarithmColumn(
            place = place,
            plus = operands.filter { it.second }.mapNotNull { it.first.letterAtPlace(place) },
            minus = operands.filterNot { it.second }.mapNotNull { it.first.letterAtPlace(place) },
            result = result.letters.letterAtPlace(place),
        )
    }
}

internal fun CryptarithmColumn.balance(values: IntArray): Int? {
    var total = 0
    for (letter in plus) total += values[letter - 'A'].takeIf { it >= 0 } ?: return null
    for (letter in minus) total -= values[letter - 'A'].takeIf { it >= 0 } ?: return null
    if (result != null) total -= values[result - 'A'].takeIf { it >= 0 } ?: return null
    return total
}

internal fun floorDivTen(value: Int): Int = if (value >= 0) value / 10 else -((-value + 9) / 10)

internal fun CryptarithmColumn.fits(balanceWithCarry: Int, top: Boolean): Boolean =
    if (top) balanceWithCarry == 0 else ((balanceWithCarry % 10) + 10) % 10 == 0

internal fun ceilDivTen(value: Int): Int = -floorDivTen(-value)

internal fun carryRanges(columns: List<CryptarithmColumn>): List<IntRange> {
    val ranges = mutableListOf(0..0)
    for (column in columns) {
        val carry = ranges.last()
        val high = floorDivTen(9 * column.plus.size + carry.last)
        val low = ceilDivTen(-9 * column.minus.size - (if (column.result != null) 9 else 0) + carry.first)
        ranges += low..high
    }
    return ranges
}

internal fun CryptarithmSolverState.carryInto(columns: List<CryptarithmColumn>): List<IntRange> {
    val ranges = carryRanges(columns)
    val values = digitArray()
    val exact = mutableListOf<IntRange>()
    var carry: Int? = 0
    for ((place, column) in columns.withIndex()) {
        exact += carry?.let { it..it } ?: ranges[place]
        val balance = column.balance(values)
        carry = if (carry != null && balance != null) floorDivTen(balance + carry) else null
    }
    return exact
}
