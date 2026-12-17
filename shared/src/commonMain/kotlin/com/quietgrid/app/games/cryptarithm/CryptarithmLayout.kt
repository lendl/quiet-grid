package com.quietgrid.app.games.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmEquation
import com.quietgrid.engine.cryptarithm.CryptarithmOperator
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.equations
import com.quietgrid.engine.cryptarithm.formatCryptarithmEquation
import com.quietgrid.engine.cryptarithm.isCryptarithmWordToken
import com.quietgrid.engine.cryptarithm.isGrid
import com.quietgrid.engine.cryptarithm.stackedOperands
import com.quietgrid.engine.cryptarithm.stackedSides

private const val ROOT_SIGN = '√'

enum class CryptarithmGlyphKind { LETTER, OPERATOR, EQUALS, BRACKET, ROOT }

data class CryptarithmGlyph(
    val row: Int,
    val col: Int,
    val kind: CryptarithmGlyphKind,
    val char: Char,
    val equationIndex: Int,
    val superscript: Boolean = false,
    val crossEquationIndex: Int? = null,
)

fun CryptarithmGlyph.belongsTo(equation: Int): Boolean = equationIndex == equation || crossEquationIndex == equation

data class CryptarithmBar(val row: Int, val fromCol: Int, val toCol: Int, val equationIndex: Int, val over: Boolean)

data class CryptarithmGlyphGrid(
    val rows: Int,
    val columns: Int,
    val glyphs: List<CryptarithmGlyph>,
    val bars: List<CryptarithmBar>,
)

fun cryptarithmGlyphSize(grid: CryptarithmGlyphGrid, boxWidth: Float, boxHeight: Float): Float =
    if (grid.columns == 0 || grid.rows == 0) 0f else minOf(boxWidth / grid.columns, boxHeight / grid.rows)

fun cryptarithmGlyphGrid(entry: CryptarithmPuzzleEntry): CryptarithmGlyphGrid =
    if (entry.isGrid) matrixGlyphGrid(entry.grid) else linesGlyphGrid(entry.equations())

private fun linesGlyphGrid(equations: List<CryptarithmEquation>): CryptarithmGlyphGrid {
    val blocks = equations.mapIndexed { index, equation -> stackedBlock(equation, index) ?: rowBlock(equation, index) }
    val columns = blocks.maxOfOrNull { it.columns } ?: 0
    val glyphs = mutableListOf<CryptarithmGlyph>()
    val bars = mutableListOf<CryptarithmBar>()
    var top = 0
    for (block in blocks) {
        val left = (columns - block.columns) / 2
        glyphs += block.glyphs.map { it.copy(row = it.row + top, col = it.col + left) }
        bars += block.bars.map { it.copy(row = it.row + top, fromCol = it.fromCol + left, toCol = it.toCol + left) }
        top += block.rows + 1
    }
    return CryptarithmGlyphGrid(rows = maxOf(0, top - 1), columns = columns, glyphs = glyphs, bars = bars)
}

private fun stackedBlock(equation: CryptarithmEquation, index: Int): CryptarithmGlyphGrid? {
    val (_, result) = stackedSides(equation) ?: return null
    val operands = stackedOperands(equation)?.takeIf { it.size >= 2 } ?: return null
    val width = (operands.map { it.first.length } + result.letters.length).max() + 1
    val glyphs = mutableListOf<CryptarithmGlyph>()
    fun word(text: String, row: Int) {
        text.forEachIndexed { i, letter ->
            glyphs += CryptarithmGlyph(row, width - text.length + i, CryptarithmGlyphKind.LETTER, letter, index)
        }
    }
    operands.forEachIndexed { row, (text, plus) ->
        if (row > 0) {
            val sign = if (plus) CryptarithmOperator.PLUS.display else CryptarithmOperator.MINUS.display
            glyphs += CryptarithmGlyph(row, 0, CryptarithmGlyphKind.OPERATOR, sign, index)
        }
        word(text, row)
    }
    word(result.letters, operands.size)
    val bar = CryptarithmBar(row = operands.size - 1, fromCol = 0, toCol = width - 1, equationIndex = index, over = false)
    return CryptarithmGlyphGrid(rows = operands.size + 1, columns = width, glyphs = glyphs, bars = listOf(bar))
}

private fun primaryEnd(chars: String, start: Int): Int {
    if (start >= chars.length) return start
    return when (chars[start]) {
        ROOT_SIGN -> primaryEnd(chars, start + 1)
        '(' -> {
            var depth = 0
            for (i in start until chars.length) {
                if (chars[i] == '(') depth++
                if (chars[i] == ')') depth--
                if (depth == 0) return i + 1
            }
            chars.length
        }
        else -> (start until chars.length).firstOrNull { chars[it] !in 'A'..'Z' } ?: chars.length
    }
}

private fun rowGlyphKind(char: Char): CryptarithmGlyphKind = when (char) {
    in 'A'..'Z' -> CryptarithmGlyphKind.LETTER
    '=' -> CryptarithmGlyphKind.EQUALS
    '(', ')' -> CryptarithmGlyphKind.BRACKET
    ROOT_SIGN -> CryptarithmGlyphKind.ROOT
    else -> CryptarithmGlyphKind.OPERATOR
}

private fun rowBlock(equation: CryptarithmEquation, index: Int): CryptarithmGlyphGrid {
    val chars = formatCryptarithmEquation(equation, display = true).filter { it != ' ' }
    val power = CryptarithmOperator.POWER.display
    val superscript = BooleanArray(chars.length)
    val rooted = mutableListOf<IntRange>()
    chars.forEachIndexed { i, char ->
        if (char == power) (i + 1 until primaryEnd(chars, i + 1)).forEach { superscript[it] = true }
        if (char == ROOT_SIGN) rooted += i + 1 until primaryEnd(chars, i + 1)
    }
    val columnOf = IntArray(chars.length)
    val glyphs = mutableListOf<CryptarithmGlyph>()
    var col = 0
    chars.forEachIndexed { i, char ->
        columnOf[i] = col
        if (char != power) {
            glyphs += CryptarithmGlyph(0, col, rowGlyphKind(char), char, index, superscript[i])
            col++
        }
    }
    val bars = rooted.filter { !it.isEmpty() }.map {
        CryptarithmBar(row = 0, fromCol = columnOf[it.first], toCol = columnOf[it.last], equationIndex = index, over = true)
    }
    return CryptarithmGlyphGrid(rows = 1, columns = col, glyphs = glyphs, bars = bars)
}

private fun isGridLine(tokens: List<String>): Boolean =
    tokens.any { it == "=" } && tokens.any(::isCryptarithmWordToken)

private fun gridDisplayChar(char: Char): Char =
    CryptarithmOperator.entries.firstOrNull { it.ascii == char }?.display ?: char

private fun matrixGlyphGrid(matrix: List<List<String>>): CryptarithmGlyphGrid {
    val matrixColumns = matrix.maxOfOrNull { it.size } ?: 0
    val cell = { row: Int, col: Int -> matrix[row].getOrElse(col) { "" } }
    val widths = (0 until matrixColumns).map { col -> matrix.indices.maxOf { cell(it, col).length }.coerceAtLeast(1) }
    val starts = widths.runningFold(0) { total, width -> total + width }
    val acrossRows = matrix.indices.filter { isGridLine(matrix[it]) }
    val downColumns = (0 until matrixColumns).filter { col -> isGridLine(matrix.indices.map { cell(it, col) }) }
    val glyphs = matrix.indices.flatMap { row ->
        (0 until matrixColumns).flatMap { col ->
            val token = cell(row, col)
            val across = acrossRows.indexOf(row).takeIf { it >= 0 }
            val down = downColumns.indexOf(col).takeIf { it >= 0 }?.plus(acrossRows.size)
            val primary = across ?: down
            if (token.isBlank() || primary == null) {
                emptyList()
            } else {
                val right = starts[col] + widths[col]
                token.mapIndexed { i, char ->
                    CryptarithmGlyph(
                        row = row,
                        col = right - token.length + i,
                        kind = rowGlyphKind(char),
                        char = gridDisplayChar(char),
                        equationIndex = primary,
                        crossEquationIndex = if (across != null) down else null,
                    )
                }
            }
        }
    }
    return CryptarithmGlyphGrid(rows = matrix.size, columns = starts.last(), glyphs = glyphs, bars = emptyList())
}
