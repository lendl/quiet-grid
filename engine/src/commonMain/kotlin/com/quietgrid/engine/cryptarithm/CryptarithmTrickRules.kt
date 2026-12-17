package com.quietgrid.engine.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmExpression.Binary
import com.quietgrid.engine.cryptarithm.CryptarithmExpression.Root
import com.quietgrid.engine.cryptarithm.CryptarithmExpression.Word

internal enum class TrickPayoff { CASE, RESTRICT }

internal class TrickMatch(
    val equationIndex: Int,
    val text: String,
    val letters: Set<Char>,
    val test: (IntArray) -> Boolean?,
    val payoff: TrickPayoff,
)

private const val TRICK_RESTRICT_OPEN_LIMIT = 4

internal fun CryptarithmEquation.sides(): List<Pair<CryptarithmExpression, CryptarithmExpression>> = listOf(left to right, right to left)

internal fun CryptarithmExpression.letterSet(): Set<Char> = words.flatMap { it.toList() }.toSet()

internal fun valueOf(expression: CryptarithmExpression, values: IntArray): Long? =
    evaluateCryptarithmValue(expression, values).takeIf { it != CRYPTARITHM_OPEN }

internal fun CryptarithmSolverState.chainSource(letters: Collection<Char>): Int? =
    letters.flatMap { narrowedBy(it) }.mapNotNull { index ->
        val step = history[index]
        when {
            step.technique.isTrick -> index
            step.equationIndex >= puzzle.equations.size -> derived.getOrNull(step.equationIndex - puzzle.equations.size)?.fromStep
            else -> null
        }
    }.maxOrNull()

internal fun trickStep(state: CryptarithmSolverState, technique: CryptarithmTechnique, match: TrickMatch): CryptarithmStep? {
    if (state.derived.any { it.text == match.text && it.equationIndex == match.equationIndex }) return null
    val removed = when (match.payoff) {
        TrickPayoff.CASE -> caseCheck(state, match.letters, match.test)
        TrickPayoff.RESTRICT -> {
            val open = state.openIn(match.letters)
            if (open.size !in 1..TRICK_RESTRICT_OPEN_LIMIT) {
                null
            } else {
                state.fittingAssignments(open, match.test, Int.MAX_VALUE - 1)
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { state.removalsFrom(open, it) }
                    ?.takeIf { it.isNotEmpty() }
            }
        }
    } ?: return null
    val derived = CryptarithmDerived(match.text, state.history.size, match.equationIndex, match.letters, match.test)
    return CryptarithmStep(
        technique,
        equationIndex = match.equationIndex,
        removed = removed,
        derivedText = match.text,
        chainedFrom = state.chainSource(state.puzzle.equations[match.equationIndex].letters),
        derived = derived,
    )
}

internal fun findTrick(
    state: CryptarithmSolverState,
    technique: CryptarithmTechnique,
    matcher: (Int, CryptarithmEquation, CryptarithmSolverState) -> List<TrickMatch>,
): CryptarithmStep? {
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        if (state.openIn(equation.letters).isEmpty()) continue
        for (match in matcher(index, equation, state)) trickStep(state, technique, match)?.let { return it }
    }
    return null
}

private fun format(expression: CryptarithmExpression): String = formatCryptarithmExpression(expression)

private fun reversalMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        val binary = side as? Binary ?: continue
        val left = (binary.left as? Word)?.letters ?: continue
        val right = (binary.right as? Word)?.letters ?: continue
        if (right != left.reversed() || left == right) continue
        val rewrite = when {
            binary.operator == CryptarithmOperator.PLUS && left.length == 2 -> 11 to "${left[0]} + ${left[1]}"
            binary.operator == CryptarithmOperator.MINUS && left.length == 2 -> 9 to "${left[0]} - ${left[1]}"
            binary.operator == CryptarithmOperator.MINUS && left.length == 3 -> 99 to "${left[0]} - ${left[2]}"
            else -> continue
        }
        val otherWord = (other as? Word)?.letters
        val text = if (rewrite.first == 11 && otherWord != null && otherWord.length == 2 && otherWord[0] == otherWord[1]) {
            "${rewrite.second} = ${otherWord[0]}"
        } else {
            "${rewrite.first} * (${rewrite.second}) = ${format(other)}"
        }
        matches += TrickMatch(index, text, equation.letters, cryptarithmEquationTest(equation), TrickPayoff.CASE)
    }
    return matches
}

private fun zeroOneMatch(index: Int, neutral: CryptarithmExpression, kept: CryptarithmExpression, target: Long, operator: CryptarithmOperator): TrickMatch {
    val test: (IntArray) -> Boolean? = { values ->
        val n = valueOf(neutral, values)
        val k = valueOf(kept, values)
        when {
            n == null || k == null -> null
            operator == CryptarithmOperator.TIMES -> n == 1L || k == 0L
            operator == CryptarithmOperator.DIVIDE -> n == 1L || (k == 0L && n != 0L)
            else -> n == target
        }
    }
    return TrickMatch(index, "${format(neutral)} = $target", neutral.letterSet() + kept.letterSet(), test, TrickPayoff.RESTRICT)
}

private fun zeroAndOneMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        val binary = side as? Binary ?: continue
        val (x, y) = binary.left to binary.right
        when (binary.operator) {
            CryptarithmOperator.PLUS -> {
                if (other == x) matches += zeroOneMatch(index, y, x, 0, binary.operator)
                if (other == y) matches += zeroOneMatch(index, x, y, 0, binary.operator)
            }
            CryptarithmOperator.MINUS -> if (other == x) matches += zeroOneMatch(index, y, x, 0, binary.operator)
            CryptarithmOperator.TIMES -> {
                if (other == x) matches += zeroOneMatch(index, y, x, 1, binary.operator)
                if (other == y) matches += zeroOneMatch(index, x, y, 1, binary.operator)
            }
            CryptarithmOperator.DIVIDE -> if (other == x) matches += zeroOneMatch(index, y, x, 1, binary.operator)
            CryptarithmOperator.POWER -> Unit
        }
    }
    return matches
}

private fun CryptarithmExpression.roots(): List<Root> = when (this) {
    is Word -> emptyList()
    is Binary -> left.roots() + right.roots()
    is Root -> listOf(this) + inner.roots()
}

private fun squaresMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        if (side is Binary && side.operator == CryptarithmOperator.TIMES && side.left == side.right) {
            matches += TrickMatch(index, "${format(other)} is a square", equation.letters, cryptarithmEquationTest(equation), TrickPayoff.RESTRICT)
        }
    }
    for (root in (equation.left.roots() + equation.right.roots())) {
        val inner = root.inner
        val test: (IntArray) -> Boolean? = { values ->
            valueOf(inner, values)?.let { value -> value >= 0 && integerSquareRoot(value).let { it * it == value } }
        }
        matches += TrickMatch(index, "${format(inner)} is a square", inner.letterSet(), test, TrickPayoff.RESTRICT)
    }
    return matches
}

private fun unitsDigitMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    if (equation.words.all { it.length == 1 }) return emptyList()
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        val result = (other as? Word)?.letters ?: continue
        val factors = chainOperands(side, CryptarithmOperator.TIMES)
        if (factors.size < 2 || factors.any { it !is Word }) continue
        val lasts = factors.map { (it as Word).letters.last() }
        val unit = result.last()
        val test: (IntArray) -> Boolean? = test@{ values ->
            var product = 1
            for (letter in lasts) product = product * (values[letter - 'A'].takeIf { it >= 0 } ?: return@test null) % 10
            val digit = values[unit - 'A']
            if (digit < 0) null else product == digit
        }
        matches += TrickMatch(index, "${lasts.joinToString(" * ")} ends in $unit", (lasts + unit).toSet(), test, TrickPayoff.RESTRICT)
    }
    return matches
}

private fun parityOf(expression: CryptarithmExpression, state: CryptarithmSolverState): Int? = when (expression) {
    is Word -> {
        val digits = state.candidates(expression.letters.last())
        when {
            digits.isEmpty() -> null
            digits.all { it % 2 == 0 } -> 0
            digits.all { it % 2 == 1 } -> 1
            else -> null
        }
    }
    is Root -> null
    is Binary -> when (expression.operator) {
        CryptarithmOperator.PLUS, CryptarithmOperator.MINUS -> {
            val operands = signedOperands(expression)
            val unpaired = operands.groupBy { it }.filterValues { it.size % 2 == 1 }.keys
            var parity: Int? = 0
            for (operand in unpaired) {
                val p = parityOf(operand, state)
                parity = if (parity == null || p == null) null else (parity + p) % 2
            }
            parity
        }
        CryptarithmOperator.TIMES -> {
            val a = parityOf(expression.left, state)
            val b = parityOf(expression.right, state)
            when {
                a == 0 || b == 0 -> 0
                a == 1 && b == 1 -> 1
                else -> null
            }
        }
        else -> null
    }
}

private fun signedOperands(expression: CryptarithmExpression): List<CryptarithmExpression> =
    if (expression is Binary && (expression.operator == CryptarithmOperator.PLUS || expression.operator == CryptarithmOperator.MINUS)) {
        signedOperands(expression.left) + signedOperands(expression.right)
    } else {
        listOf(expression)
    }

private fun oddAndEvenMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        if (side !is Binary) continue
        val result = (other as? Word)?.letters ?: continue
        val parity = parityOf(side, state) ?: continue
        val unit = result.last()
        val test: (IntArray) -> Boolean? = { values -> values[unit - 'A'].takeIf { it >= 0 }?.let { it % 2 == parity } }
        matches += TrickMatch(index, "$result is ${if (parity == 0) "even" else "odd"}", setOf(unit), test, TrickPayoff.RESTRICT)
    }
    return matches
}

internal fun findReversal(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.REVERSAL, ::reversalMatches)

internal fun findZeroAndOne(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.ZERO_AND_ONE, ::zeroAndOneMatches)

internal fun findSquares(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.SQUARES, ::squaresMatches)

internal fun findUnitsDigit(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.UNITS_DIGIT, ::unitsDigitMatches)

internal fun findOddAndEven(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.ODD_AND_EVEN, ::oddAndEvenMatches)

private fun sameDigitMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        val word = (other as? Word)?.letters ?: continue
        if (word.length < 2 || word.any { it != word[0] } || side is Word) continue
        val multiple = word.fold(0L) { acc, _ -> acc * 10 + 1 }
        val test: (IntArray) -> Boolean? = { values ->
            valueOf(side, values)?.let { it > 0 && it % multiple == 0L && it / multiple <= 9 }
        }
        matches += TrickMatch(index, "${format(side)} = $multiple * ${word[0]}", side.letterSet(), test, TrickPayoff.RESTRICT)
    }
    return matches
}

private val DIVISORS = setOf(2L, 3L, 5L, 9L, 11L)

private fun CryptarithmExpression.subexpressions(): List<CryptarithmExpression> = when (this) {
    is Word -> listOf(this)
    is Binary -> listOf(this) + left.subexpressions() + right.subexpressions()
    is Root -> listOf(this) + inner.subexpressions()
}

private fun divisibilityMatch(index: Int, dividend: CryptarithmExpression, divisor: Long): TrickMatch {
    val test: (IntArray) -> Boolean? = { values -> valueOf(dividend, values)?.let { it >= 0 && it % divisor == 0L } }
    return TrickMatch(index, "${format(dividend)} is divisible by $divisor", dividend.letterSet(), test, TrickPayoff.RESTRICT)
}

private fun divisibilityMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val values = state.digitArray()
    fun knownDivisor(expression: CryptarithmExpression): Long? = valueOf(expression, values)?.takeIf { it in DIVISORS }
    val matches = mutableListOf<TrickMatch>()
    for (expression in equation.left.subexpressions() + equation.right.subexpressions()) {
        if (expression is Binary && expression.operator == CryptarithmOperator.DIVIDE) {
            knownDivisor(expression.right)?.let { matches += divisibilityMatch(index, expression.left, it) }
        }
    }
    for ((side, other) in equation.sides()) {
        if (other !is Word) continue
        val factors = chainOperands(side, CryptarithmOperator.TIMES)
        if (factors.size < 2) continue
        factors.firstNotNullOfOrNull(::knownDivisor)?.let { matches += divisibilityMatch(index, other, it) }
    }
    return matches
}

private fun linearTerms(expression: CryptarithmExpression, sign: Int, out: MutableList<Pair<String, Int>>): Boolean = when (expression) {
    is Word -> {
        out += expression.letters to sign
        true
    }
    is Binary -> when (expression.operator) {
        CryptarithmOperator.PLUS -> linearTerms(expression.left, sign, out) && linearTerms(expression.right, sign, out)
        CryptarithmOperator.MINUS -> linearTerms(expression.left, sign, out) && linearTerms(expression.right, -sign, out)
        else -> false
    }
    is Root -> false
}

private fun castingOutNinesMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val terms = mutableListOf<Pair<String, Int>>()
    if (!linearTerms(equation.left, 1, terms) || !linearTerms(equation.right, -1, terms)) return emptyList()
    val weights = LinkedHashMap<Char, Int>()
    for ((word, sign) in terms) for (letter in word) weights[letter] = (weights[letter] ?: 0) + sign
    val reduced = weights.mapValues { (_, weight) -> ((weight % 9) + 9) % 9 }
        .mapValues { (_, weight) -> if (weight > 4) weight - 9 else weight }
        .filterValues { it != 0 }
    if (reduced.isEmpty()) return emptyList()
    val test: (IntArray) -> Boolean? = test@{ values ->
        var total = 0
        for ((letter, weight) in reduced) total += weight * (values[letter - 'A'].takeIf { it >= 0 } ?: return@test null)
        ((total % 9) + 9) % 9 == 0
    }
    fun sideText(positive: Boolean): String = reduced.entries
        .filter { (it.value > 0) == positive }
        .flatMap { (letter, weight) -> List(kotlin.math.abs(weight)) { letter } }
        .joinToString(" + ")
        .ifEmpty { "0" }
    return listOf(TrickMatch(index, "${sideText(true)} = ${sideText(false)} (mod 9)", reduced.keys, test, TrickPayoff.CASE))
}

private fun powerDigitsMatches(index: Int, equation: CryptarithmEquation, state: CryptarithmSolverState): List<TrickMatch> {
    val matches = mutableListOf<TrickMatch>()
    for ((side, other) in equation.sides()) {
        val result = (other as? Word)?.letters ?: continue
        val power = side as? Binary ?: continue
        if (power.operator != CryptarithmOperator.POWER) continue
        val base = (power.left as? Word)?.letters ?: continue
        val exponent = power.right as? Word ?: continue
        val baseUnit = base.last()
        val resultUnit = result.last()
        val test: (IntArray) -> Boolean? = test@{ values ->
            val digit = values[baseUnit - 'A'].takeIf { it >= 0 } ?: return@test null
            val times = valueOf(exponent, values) ?: return@test null
            val unit = values[resultUnit - 'A'].takeIf { it >= 0 } ?: return@test null
            if (times > CRYPTARITHM_MAX_EXPONENT) return@test false
            var last = 1
            repeat(times.toInt()) { last = last * digit % 10 }
            last == unit
        }
        val letters = setOf(baseUnit, resultUnit) + exponent.letters.toSet()
        matches += TrickMatch(index, "$baseUnit ^ ${exponent.letters} ends in $resultUnit", letters, test, TrickPayoff.RESTRICT)
    }
    return matches
}

private const val CARRY_CHAIN_OPEN_LIMIT = 3

private fun describeNarrowing(open: List<Char>, fits: List<IntArray>): String = open.withIndex().joinToString(", ") { (index, letter) ->
    val digits = fits.map { it[index] }.distinct().sorted()
    when (digits.size) {
        1 -> "$letter = ${digits.single()}"
        else -> "$letter = ${digits.dropLast(1).joinToString(", ")} or ${digits.last()}"
    }
}

internal fun findCarryChain(state: CryptarithmSolverState): CryptarithmStep? {
    for ((index, equation) in state.puzzle.equations.withIndex()) {
        val columns = stackedColumns(equation) ?: continue
        if (columns.size < 2) continue
        val carries = state.carryInto(columns)
        for (low in columns.lastIndex - 1 downTo 0) {
            val window = columns.subList(low, columns.size)
            val open = state.openIn(window.flatMap { it.letters })
            if (open.size > CARRY_CHAIN_OPEN_LIMIT) break
            if (open.isEmpty()) continue
            val carryIn = carries[low]
            val test: (IntArray) -> Boolean? = test@{ values ->
                carryIn.any { start ->
                    var carry = start
                    window.withIndex().all { (offset, column) ->
                        val balance = column.balance(values) ?: return@test null
                        val total = balance + carry
                        val fits = column.fits(total, low + offset == columns.lastIndex)
                        carry = floorDivTen(total)
                        fits
                    }
                }
            }
            val fits = state.fittingAssignments(open, test, Int.MAX_VALUE - 1)?.takeIf { it.isNotEmpty() } ?: continue
            val removed = state.removalsFrom(open, fits)
            if (removed.isEmpty()) continue
            val text = describeNarrowing(open, fits)
            if (state.derived.any { it.text == text && it.equationIndex == index }) continue
            val letters = window.flatMap { it.letters }.toSet()
            return CryptarithmStep(
                CryptarithmTechnique.CARRY_CHAIN,
                equationIndex = index,
                removed = removed,
                derivedText = text,
                chainedFrom = state.chainSource(equation.letters),
                derived = CryptarithmDerived(text, state.history.size, index, letters, test),
            )
        }
    }
    return null
}

internal fun findSameDigitNumbers(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.SAME_DIGIT_NUMBERS, ::sameDigitMatches)

internal fun findDivisibility(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.DIVISIBILITY, ::divisibilityMatches)

internal fun findCastingOutNines(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.CASTING_OUT_NINES, ::castingOutNinesMatches)

internal fun findPowerDigits(state: CryptarithmSolverState) = findTrick(state, CryptarithmTechnique.POWER_DIGITS, ::powerDigitsMatches)
