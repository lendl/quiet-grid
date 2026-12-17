package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LETTERS
import com.quietgrid.engine.cryptarithm.CryptarithmOperator
import com.quietgrid.engine.cryptarithm.evaluateCryptarithm
import com.quietgrid.engine.cryptarithm.parseCryptarithmEquation
import com.quietgrid.engine.cryptarithm.parseCryptarithmExpression
import kotlin.random.Random

private const val LINE_TRIES = 40
private const val GRID_TRIES = 400
private const val REUSE_CHANCE = 0.65

internal class CryptarithmAnswerBuilder(
    val maxLetters: Int,
    private val random: Random,
    initial: Map<Char, Int> = emptyMap(),
) {
    val answer = LinkedHashMap<Char, Int>(initial)
    private val letterByDigit = HashMap<Int, Char>().apply { initial.forEach { (letter, digit) -> put(digit, letter) } }

    val size: Int get() = answer.size

    fun copy(): CryptarithmAnswerBuilder = CryptarithmAnswerBuilder(maxLetters, random, answer)

    fun adopt(other: CryptarithmAnswerBuilder) {
        for ((letter, digit) in other.answer) {
            answer[letter] = digit
            letterByDigit[digit] = letter
        }
    }

    fun canAdd(): Boolean = answer.size < maxLetters

    fun letterFor(digit: Int): Char? = letterByDigit[digit] ?: if (canAdd()) newLetter(digit) else null

    private fun newLetter(digit: Int): Char {
        val free = CRYPTARITHM_LETTERS.filter { it !in answer }
        val letter = free[random.nextInt(free.length)]
        answer[letter] = digit
        letterByDigit[digit] = letter
        return letter
    }

    fun wordFor(value: Long): String? {
        if (value < 0) return null
        return value.toString().map { letterFor(it - '0') ?: return null }.joinToString("")
    }

    fun randomDigit(allowZero: Boolean = true, range: IntRange = 0..9): Int? {
        val existing = letterByDigit.keys.filter { it in range && (allowZero || it != 0) }
        val fresh = range.filter { it !in letterByDigit && (allowZero || it != 0) }
        val useExisting = existing.isNotEmpty() && (fresh.isEmpty() || !canAdd() || random.nextDouble() < REUSE_CHANCE)
        return when {
            useExisting -> existing[random.nextInt(existing.size)]
            canAdd() && fresh.isNotEmpty() -> fresh[random.nextInt(fresh.size)].also { newLetter(it) }
            else -> null
        }
    }

    fun randomNumber(length: Int): Long? {
        var value = 0L
        repeat(length) { position ->
            val digit = randomDigit(allowZero = position > 0 || length == 1) ?: return null
            letterFor(digit) ?: return null
            value = value * 10 + digit
        }
        return value
    }

    fun digitOf(letter: Char): Int = answer.getValue(letter)
}

internal fun CryptarithmAnswerBuilder.valueOfText(text: String): Long? =
    evaluateCryptarithm(parseCryptarithmExpression(text), answer)

internal fun CryptarithmAnswerBuilder.isTrue(line: String): Boolean {
    val equation = parseCryptarithmEquation(line)
    val left = evaluateCryptarithm(equation.left, answer)
    return left != null && left == evaluateCryptarithm(equation.right, answer)
}

internal fun CryptarithmAnswerBuilder.isFair(line: String): Boolean =
    isTrue(line) && !isCryptarithmGiveAway(parseCryptarithmEquation(line), answer)

internal fun <T> CryptarithmAnswerBuilder.attempt(tries: Int, block: (CryptarithmAnswerBuilder) -> T?): T? {
    repeat(tries) {
        val trial = copy()
        val result = block(trial)
        if (result != null) {
            adopt(trial)
            return result
        }
    }
    return null
}

private fun easyLine(builder: CryptarithmAnswerBuilder, random: Random, allowCarry: Boolean): String? {
    val x = builder.randomDigit() ?: return null
    val y = builder.randomDigit() ?: return null
    if (x == y) return null
    val plus = random.nextBoolean()
    val (a, b) = if (!plus && x < y) y to x else x to y
    val value = if (plus) a + b else a - b
    if (value >= 10 && !allowCarry) return null
    if (!plus && b == 0 || plus && (a == 0 || b == 0)) return null
    val first = builder.letterFor(a) ?: return null
    val second = builder.letterFor(b) ?: return null
    val left = "$first ${if (plus) "+" else "-"} $second"
    val result = builder.wordFor(value.toLong()) ?: return null
    if (result.length == 1 && (result[0] == first || result[0] == second)) return null
    return "$left = $result"
}

internal fun operandWord(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random, maxLength: Int): String? {
    val length = 1 + random.nextInt(maxLength)
    val value = builder.randomNumber(length) ?: return null
    return builder.wordFor(value)
}

private fun rootOperand(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val root = 2 + random.nextInt(30)
    val square = root.toLong() * root
    if (square.toString().length > shape.maxWordLength) return null
    val word = builder.wordFor(square) ?: return null
    return "sqrt($word)"
}

private fun generalLine(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): String? {
    val operandCount = if (random.nextDouble() < 0.7) 2 else 3
    val operators = (shape.operators - CryptarithmOperator.POWER).toList()
    val ops = List(operandCount - 1) { operators[random.nextInt(operators.size)] }
    val operandLength = if (ops.any { it == CryptarithmOperator.TIMES }) maxOf(1, shape.maxWordLength - 1) else shape.maxWordLength
    val operands = List(operandCount) {
        if (shape.roots && random.nextDouble() < 0.15) {
            rootOperand(builder, shape, random)
        } else {
            operandWord(builder, shape, random, operandLength)
        } ?: return null
    }
    val parts = mutableListOf(operands[0])
    for (i in ops.indices) {
        parts += ops[i].ascii.toString()
        parts += operands[i + 1]
    }
    var text = parts.joinToString(" ")
    if (shape.brackets && operandCount == 3 && random.nextDouble() < 0.4) {
        text = if (random.nextBoolean()) {
            "(${operands[0]} ${ops[0].ascii} ${operands[1]}) ${ops[1].ascii} ${operands[2]}"
        } else {
            "${operands[0]} ${ops[0].ascii} (${operands[1]} ${ops[1].ascii} ${operands[2]})"
        }
    }
    val value = builder.valueOfText(text) ?: return null
    val result = builder.wordFor(value) ?: return null
    if (result.length > shape.maxWordLength) return null
    if (operands.any { it == result }) return null
    return "$text = $result"
}

internal fun fillerLine(
    builder: CryptarithmAnswerBuilder,
    difficulty: Difficulty,
    shape: CryptarithmTierShape,
    random: Random,
    allowCarry: Boolean,
): String? = builder.attempt(LINE_TRIES) { trial ->
    (if (difficulty == Difficulty.EASY) easyLine(trial, random, allowCarry) else generalLine(trial, shape, random))?.takeIf { trial.isFair(it) }
}

internal data class CryptarithmGridParts(
    val cells: List<List<String>>,
    val across: List<List<String>>,
    val down: List<List<String>>,
    val resultOps: List<String>,
)

internal fun gridCellLength(shape: CryptarithmTierShape): Int =
    if (shape.gridSize == 2) shape.maxWordLength else maxOf(1, shape.maxWordLength - 1)

internal fun gridOperators(shape: CryptarithmTierShape): List<String> =
    (shape.operators - CryptarithmOperator.POWER).map { it.ascii.toString() }

internal fun cryptarithmGridParts(tokens: List<List<String>>): CryptarithmGridParts {
    val n = (tokens.size - 1) / 2
    return CryptarithmGridParts(
        cells = List(n) { row -> List(n) { col -> tokens[2 * row][2 * col] } },
        across = List(n) { row -> List(n - 1) { col -> tokens[2 * row][2 * col + 1] } },
        down = List(n - 1) { row -> List(n) { col -> tokens[2 * row + 1][2 * col] } },
        resultOps = List(n - 1) { row -> tokens[2 * row + 1][2 * n] },
    )
}

private fun gridAttempt(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): List<List<String>>? {
    val n = shape.gridSize ?: return null
    val operators = gridOperators(shape)
    fun op(): String = operators[random.nextInt(operators.size)]
    val cellLength = gridCellLength(shape)
    val cells = List(n) { List(n) { operandWord(builder, shape, random, cellLength) ?: return null } }
    val across = List(n) { List(n - 1) { op() } }
    val down = List(n - 1) { List(n) { op() } }
    val resultOps = List(n - 1) { op() }
    return assembleCryptarithmGrid(builder, shape, CryptarithmGridParts(cells, across, down, resultOps))
}

internal fun assembleCryptarithmGrid(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, parts: CryptarithmGridParts): List<List<String>>? {
    val (cells, across, down, resultOps) = parts
    val n = cells.size
    fun chain(words: List<String>, ops: List<String>): String =
        words.indices.joinToString(" ") { i -> if (i == 0) words[0] else "${ops[i - 1]} ${words[i]}" }
    val rowResults = List(n) { row ->
        val value = builder.valueOfText(chain(cells[row], across[row])) ?: return null
        builder.wordFor(value)?.takeIf { it.length <= shape.maxWordLength } ?: return null
    }
    val columnResults = List(n) { col ->
        val value = builder.valueOfText(chain(cells.map { it[col] }, down.map { it[col] })) ?: return null
        builder.wordFor(value)?.takeIf { it.length <= shape.maxWordLength } ?: return null
    }
    val cornerValue = builder.valueOfText(chain(rowResults, resultOps)) ?: return null
    val corner = builder.wordFor(cornerValue)?.takeIf { it.length <= shape.maxWordLength } ?: return null
    val equations = List(n) { row -> "${chain(cells[row], across[row])} = ${rowResults[row]}" } +
        List(n) { col -> "${chain(cells.map { it[col] }, down.map { it[col] })} = ${columnResults[col]}" } +
        "${chain(rowResults, resultOps)} = $corner"
    if (!equations.all { builder.isFair(it) }) return null
    val size = 2 * n + 1
    val tokens = MutableList(size) { MutableList(size) { "" } }
    for (row in 0 until n) {
        for (col in 0 until n) {
            tokens[2 * row][2 * col] = cells[row][col]
            if (col < n - 1) tokens[2 * row][2 * col + 1] = across[row][col]
            if (row < n - 1) tokens[2 * row + 1][2 * col] = down[row][col]
        }
        tokens[2 * row][2 * n - 1] = "="
        tokens[2 * row][2 * n] = rowResults[row]
        if (row < n - 1) tokens[2 * row + 1][2 * n] = resultOps[row]
    }
    for (col in 0..n) tokens[2 * n - 1][2 * col] = "="
    for (col in 0 until n) tokens[2 * n][2 * col] = columnResults[col]
    tokens[2 * n][2 * n] = corner
    return tokens
}

internal fun buildCryptarithmGrid(builder: CryptarithmAnswerBuilder, shape: CryptarithmTierShape, random: Random): List<List<String>>? =
    builder.attempt(GRID_TRIES) { trial -> gridAttempt(trial, shape, random) }

fun buildCryptarithmDraft(difficulty: Difficulty, layout: String, seeds: List<CryptarithmSeed>, random: Random): CryptarithmDraft? {
    val shape = cryptarithmTierShape(difficulty, layout)
    val letterTarget = shape.letters.first + random.nextInt(shape.letters.last - shape.letters.first + 1)
    return buildCryptarithmDraft(difficulty, layout, seeds, letterTarget, random)
}

fun buildCryptarithmDraft(difficulty: Difficulty, layout: String, seeds: List<CryptarithmSeed>, letterTarget: Int, random: Random): CryptarithmDraft? {
    val shape = cryptarithmTierShape(difficulty, layout)
    val builder = CryptarithmAnswerBuilder(letterTarget, random)
    if (layout == CRYPTARITHM_LAYOUT_GRID) {
        val grid = buildCryptarithmGrid(builder, shape, random) ?: return null
        if (builder.size < shape.letters.first) return null
        return CryptarithmDraft(CRYPTARITHM_LAYOUT_GRID, emptyList(), grid, builder.answer.toMap(), emptyMap())
    }
    val lineCount = shape.lines.first + random.nextInt(shape.lines.last - shape.lines.first + 1)
    val lines = mutableListOf<String>()
    for (seed in seeds) {
        if (lines.size >= lineCount) break
        lines += seedLine(seed, builder, shape, random) ?: return null
    }
    var carries = 0
    while (lines.size < lineCount) {
        val line = fillerLine(builder, difficulty, shape, random, allowCarry = carries == 0) ?: return null
        if (line in lines) return null
        if (difficulty == Difficulty.EASY && line.substringAfter("= ").length > 1) carries++
        lines += line
    }
    if (builder.size !in shape.letters) return null
    return CryptarithmDraft(CRYPTARITHM_LAYOUT_LINES, lines.shuffled(random), emptyList(), builder.answer.toMap(), emptyMap())
}
