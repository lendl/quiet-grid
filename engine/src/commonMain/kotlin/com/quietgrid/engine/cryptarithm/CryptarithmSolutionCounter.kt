package com.quietgrid.engine.cryptarithm

private class CryptarithmEquationShape(val equation: CryptarithmEquation) {
    val words: List<IntArray> = equation.words.map { word -> IntArray(word.length) { word[word.length - 1 - it] - 'A' } }
    val ringOnly: Boolean = !equation.hasRoot &&
        equation.operators.all { it == CryptarithmOperator.PLUS || it == CryptarithmOperator.MINUS || it == CryptarithmOperator.TIMES }
}

private fun modValue(expression: CryptarithmExpression, values: IntArray, digits: Int, modulus: Long): Long = when (expression) {
    is CryptarithmExpression.Word -> {
        var value = 0L
        val start = maxOf(0, expression.letters.length - digits)
        for (i in start until expression.letters.length) value = value * 10 + values[expression.letters[i] - 'A']
        value % modulus
    }
    is CryptarithmExpression.Binary -> {
        val left = modValue(expression.left, values, digits, modulus)
        val right = modValue(expression.right, values, digits, modulus)
        when (expression.operator) {
            CryptarithmOperator.PLUS -> (left + right) % modulus
            CryptarithmOperator.MINUS -> ((left - right) % modulus + modulus) % modulus
            else -> (left * right) % modulus
        }
    }
    is CryptarithmExpression.Root -> 0L
}

private class CryptarithmSearch(
    private val puzzle: CryptarithmPuzzle,
    fixed: Map<Char, Int>,
    candidates: Map<Char, Set<Int>>?,
    private val cap: Int,
) {
    private val values = IntArray(26) { -1 }
    private val used = BooleanArray(10)
    private val shapes = puzzle.equations.map(::CryptarithmEquationShape)
    private val equationsByLetter = Array(26) { letter -> shapes.filter { shape -> shape.words.any { word -> word.any { it == letter } } } }
    private val order: List<Int>
    private val domains = Array(26) { IntArray(0) }
    private var possible = true
    var count = 0
        private set
    var first: Map<Char, Int>? = null
        private set

    init {
        for ((letter, digit) in fixed) {
            if (digit !in 0..9 || used[digit]) possible = false else used[digit] = true
            if (letter in 'A'..'Z') values[letter - 'A'] = digit
        }
        for (letter in puzzle.letters) {
            val allowed = (candidates?.get(letter) ?: (0..9).toSet())
                .filter { it in 0..9 && !(it == 0 && letter in puzzle.leadingLetters) }
            domains[letter - 'A'] = allowed.sorted().toIntArray()
            val digit = values[letter - 'A']
            if (digit >= 0 && digit !in allowed) possible = false
        }
        val places = HashMap<Char, Int>()
        val firstSeen = LinkedHashMap<Char, Int>()
        for (word in puzzle.equations.flatMap { it.words }) {
            word.forEachIndexed { index, letter ->
                val place = word.length - 1 - index
                places[letter] = minOf(places[letter] ?: place, place)
                if (letter !in firstSeen) firstSeen[letter] = firstSeen.size
            }
        }
        order = puzzle.letters.filter { values[it - 'A'] < 0 }
            .sortedWith(compareBy<Char>({ places.getValue(it) }, { firstSeen.getValue(it) }))
            .map { it - 'A' }
        if (possible) possible = shapes.all(::consistent)
    }

    private fun consistent(shape: CryptarithmEquationShape): Boolean {
        var known = Int.MAX_VALUE
        for (word in shape.words) {
            var trailing = 0
            while (trailing < word.size && values[word[trailing]] >= 0) trailing++
            if (trailing < word.size) known = minOf(known, trailing)
        }
        if (known == Int.MAX_VALUE) return cryptarithmEquationStatus(shape.equation, values) == CryptarithmLineStatus.TRUE
        if (!shape.ringOnly || known == 0) return true
        var modulus = 1L
        repeat(known) { modulus *= 10 }
        return modValue(shape.equation.left, values, known, modulus) == modValue(shape.equation.right, values, known, modulus)
    }

    fun run() {
        if (possible && cap > 0) search(0)
    }

    private fun search(depth: Int): Boolean {
        if (depth == order.size) {
            if (first == null) first = puzzle.letters.associateWith { values[it - 'A'] }
            count++
            return count >= cap
        }
        val letter = order[depth]
        for (digit in domains[letter]) {
            if (used[digit]) continue
            values[letter] = digit
            used[digit] = true
            val stop = equationsByLetter[letter].all(::consistent) && search(depth + 1)
            values[letter] = -1
            used[digit] = false
            if (stop) return true
        }
        return false
    }
}

fun countCryptarithmSolutions(
    puzzle: CryptarithmPuzzle,
    fixed: Map<Char, Int> = puzzle.givens,
    cap: Int = 2,
    candidates: Map<Char, Set<Int>>? = null,
): Int = CryptarithmSearch(puzzle, fixed, candidates, cap).also { it.run() }.count

fun findCryptarithmSolution(
    puzzle: CryptarithmPuzzle,
    fixed: Map<Char, Int> = puzzle.givens,
    candidates: Map<Char, Set<Int>>? = null,
): Map<Char, Int>? = CryptarithmSearch(puzzle, fixed, candidates, 1).also { it.run() }.first
