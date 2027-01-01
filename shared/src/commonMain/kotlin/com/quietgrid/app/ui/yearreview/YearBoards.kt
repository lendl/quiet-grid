package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import kotlin.random.Random

private const val POP_SECONDS = 0.32f
private const val TEXT_CACHE = 64
private const val WORD_ROWS = 8
private const val WORD_COLS = 12
private const val RUN_GRID = 5

val BLOCK_YELLOW = Color(0xFFF5BE0B)
val BLOCK_CYAN = Color(0xFF22C8F0)
val BLOCK_ORANGE = Color(0xFFF59A23)
val BLOCK_GREEN = Color(0xFF17C23A)
val BLOCK_RED = Color(0xFFE0343C)
private val BLOCK_BLUE = Color(0xFF2D5CF0)
private val BLOCK_PURPLE = Color(0xFFA44BF0)
private val BLOCK_PENCIL = Color(0xFF808080)

class BoardPen(private val measurer: TextMeasurer, val colors: ColorScheme, val pencil: Boolean, val dark: Boolean) {
    fun DrawScope.label(text: String, center: Offset, size: Float, color: Color, weight: FontWeight = FontWeight.Bold) {
        val layout = measurer.measure(text, TextStyle(fontSize = size.sp, fontWeight = weight, color = color), softWrap = false, density = UnitDensity)
        drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
    }

    fun block(color: Color): Color = if (pencil) BLOCK_PENCIL else color
}

private val UnitDensity = Density(1f, 1f)

@Composable
private fun rememberBoardPen(): BoardPen {
    val resolver = LocalFontFamilyResolver.current
    val colors = MaterialTheme.colorScheme
    val pencil = LocalIsPencilTheme.current
    val dark = isBookDark()
    return remember(resolver, colors, pencil, dark) {
        BoardPen(TextMeasurer(resolver, UnitDensity, LayoutDirection.Ltr, TEXT_CACHE), colors, pencil, dark)
    }
}

@Composable
private fun BoardCanvas(width: Float, height: Float, modifier: Modifier = Modifier, draw: DrawScope.(BoardPen) -> Unit) {
    val pen = rememberBoardPen()
    Canvas(modifier.aspectRatio(width / height)) {
        scale(size.width / width, pivot = Offset.Zero) { draw(pen) }
    }
}

private fun DrawScope.pop(progress: Float, center: Offset, draw: DrawScope.() -> Unit) {
    if (progress <= 0f) return
    if (progress >= 1f) draw() else scale(0.3f + 0.7f * progress, center, draw)
}

private fun DrawScope.tile(color: Color, x: Float, y: Float, size: Float, radius: Float, height: Float = size) {
    drawRoundRect(color, Offset(x, y), Size(size, height), CornerRadius(radius))
}

fun DrawScope.drawBevelledBlock(color: Color, x: Float, y: Float, size: Float) {
    val b = size * 0.15f
    fun side(tint: Color, points: List<Offset>) = drawPath(
        Path().apply {
            points.forEachIndexed { i, p -> if (i == 0) moveTo(x + p.x, y + p.y) else lineTo(x + p.x, y + p.y) }
            close()
        },
        tint,
    )
    drawRect(color, Offset(x, y), Size(size, size))
    side(lerp(color, Color.White, 0.48f), listOf(Offset.Zero, Offset(size, 0f), Offset(size - b, b), Offset(b, b)))
    side(lerp(color, Color.White, 0.26f), listOf(Offset.Zero, Offset(b, b), Offset(b, size - b), Offset(0f, size)))
    side(lerp(color, Color.Black, 0.20f), listOf(Offset(size, 0f), Offset(size, size), Offset(size - b, size - b), Offset(size - b, b)))
    side(lerp(color, Color.Black, 0.36f), listOf(Offset(0f, size), Offset(b, size - b), Offset(size - b, size - b), Offset(size, size)))
    drawRect(Color.Black.copy(alpha = 0.35f), Offset(x, y), Size(size, size), style = Stroke(size * 0.02f))
}

@Composable
fun NonogramNumberBoard(number: Int, reveal: Reveal, modifier: Modifier = Modifier) {
    val picture = remember(number) { numberPicture(number) }
    val cols = picture.first().size
    val cell = 24f
    val left = 58f
    val top = 64f
    val step = 1.3f / picture.sumOf { row -> row.count { it } }
    BoardCanvas(left + cols * cell + 1f, top + DIGIT_HEIGHT * cell + 1f, modifier) { pen ->
        drawNonogramClues(pen, picture, cell, left, top)
        drawRect(pen.colors.surface, Offset(left, top), Size(cols * cell, DIGIT_HEIGHT * cell))
        var filled = 0
        picture.forEachIndexed { r, row ->
            row.forEachIndexed { c, on ->
                if (on) {
                    val x = left + c * cell
                    val y = top + r * cell
                    pop(reveal.at(0.3f + step * filled++, POP_SECONDS), Offset(x + cell / 2, y + cell / 2)) {
                        tile(pen.colors.primary, x + 1, y + 1, cell - 2, 2f)
                    }
                }
            }
        }
        for (i in 0..cols) drawGridLine(pen, i % 5 == 0, Offset(left + i * cell, top), Offset(left + i * cell, top + DIGIT_HEIGHT * cell))
        for (i in 0..DIGIT_HEIGHT) drawGridLine(pen, i % 5 == 0, Offset(left, top + i * cell), Offset(left + cols * cell, top + i * cell))
    }
}

private fun DrawScope.drawGridLine(pen: BoardPen, strong: Boolean, from: Offset, to: Offset) =
    drawLine(if (strong) pen.colors.onSurfaceVariant else pen.colors.outlineVariant, from, to, if (strong) 2f else 1f)

private fun DrawScope.drawNonogramClues(pen: BoardPen, picture: List<List<Boolean>>, cell: Float, left: Float, top: Float) = with(pen) {
    val cols = picture.first().size
    for (c in 0 until cols) {
        tile(colors.surfaceContainerHigh, left + c * cell + 1, 0f, cell - 2, 6f, height = top - 4)
        clueRuns(picture.map { it[c] }).reversed().forEachIndexed { i, run ->
            label(run.toString(), Offset(left + (c + 0.5f) * cell, top - 15 - i * 17), 13f, colors.onSurface)
        }
    }
    picture.forEachIndexed { r, row ->
        drawRoundRect(colors.surfaceContainerHigh, Offset(0f, top + r * cell + 1), Size(left - 4, cell - 2), CornerRadius(6f))
        val runs = clueRuns(row)
        val pitch = minOf(15f, (left - 12) / runs.size)
        runs.reversed().forEachIndexed { i, run ->
            label(run.toString(), Offset(left - 14 - i * pitch, top + (r + 0.5f) * cell), if (pitch < 12f) 9f else 13f, colors.onSurface)
        }
    }
}

@Composable
fun WordSearchBoard(names: List<String>, reveal: Reveal, modifier: Modifier = Modifier) {
    val hidden = remember(names) { hideWords(names.sortedByDescending { it.length }, WORD_ROWS, WORD_COLS, Random(5)) }
    val cell = 26f
    BoardCanvas(WORD_COLS * cell + 24, WORD_ROWS * cell + 24, modifier) { pen ->
        with(pen) {
            drawRoundRect(colors.surface, cornerRadius = CornerRadius(18f), size = Size(WORD_COLS * cell + 24, WORD_ROWS * cell + 24))
            val mark = lerp(colors.surface, colors.primary, if (dark) 0.35f else 0.3f)
            hidden.words.forEachIndexed { n, cells ->
                cells.forEachIndexed { i, (r, c) ->
                    val x = 12 + c * cell
                    val y = 12 + r * cell
                    pop(reveal.at(0.3f + n * 0.4f + i * 0.05f, POP_SECONDS), Offset(x + cell / 2, y + cell / 2)) { tile(mark, x, y, cell, 3f) }
                }
            }
            hidden.letters.forEachIndexed { r, row ->
                row.forEachIndexed { c, letter ->
                    label(letter.toString(), Offset(12 + (c + 0.5f) * cell, 12 + (r + 0.5f) * cell), 15f, colors.onSurface, FontWeight.SemiBold)
                }
            }
        }
    }
}

private val SUDOKU_DIGITS = listOf(5, 3, 8, 1, 9, 6, 2, 7, 4)
private val SUDOKU_GIVEN = Random(4).let { random -> List(81) { random.nextFloat() < 0.4f } }

@Composable
fun SudokuBoard(reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 34f
    val side = cell * 9
    BoardCanvas(side + 3, side + 3, modifier) { pen ->
        translate(1.5f, 1.5f) {
            with(pen) {
                drawRect(colors.surfaceVariant, size = Size(side, side))
                var entered = 0
                for (r in 0..8) for (c in 0..8) {
                    val text = SUDOKU_DIGITS[(r * 3 + r / 3 + c) % 9].toString()
                    val center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell)
                    if (SUDOKU_GIVEN[r * 9 + c]) {
                        label(text, center, 19f, colors.onSurface)
                    } else {
                        pop(reveal.at(0.2f + 0.022f * entered++, POP_SECONDS), center) { label(text, center, 19f, colors.primary, FontWeight.SemiBold) }
                    }
                }
                listOf(false, true).forEach { strong ->
                    for (i in 0..9) if ((i % 3 == 0) == strong) {
                        drawGridLine(pen, strong, Offset(i * cell, 0f), Offset(i * cell, side))
                        drawGridLine(pen, strong, Offset(0f, i * cell), Offset(side, i * cell))
                    }
                }
            }
        }
    }
}

private val TAKUZU_ROWS = listOf("0110", "1001", "0011", "1100")
private val TAKUZU_GIVEN = setOf(1, 4, 7, 10, 12, 15)

@Composable
fun TakuzuBoard(reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 70f
    BoardCanvas(cell * 4, cell * 4, modifier) { pen ->
        with(pen) {
            var entered = 0
            for (i in 0..15) {
                val x = i % 4 * cell
                val y = i / 4 * cell
                tile(colors.surfaceVariant, x + 1.5f, y + 1.5f, cell - 3, 9.5f)
                drawRoundRect(colors.outlineVariant, Offset(x + 1.5f, y + 1.5f), Size(cell - 3, cell - 3), CornerRadius(9.5f), style = Stroke(1f))
                val center = Offset(x + cell / 2, y + cell / 2)
                val text = TAKUZU_ROWS[i / 4][i % 4].toString()
                if (i in TAKUZU_GIVEN) {
                    label(text, center, 32f, colors.onSurface)
                } else {
                    pop(reveal.at(0.3f + 0.1f * entered++, POP_SECONDS), center) { label(text, center, 32f, colors.primary) }
                }
            }
        }
    }
}

private const val ARROW_ROWS = 8
private const val ARROW_COLS = 9
private val ARROW_BENDS = listOf(
    7 to 2, 7 to 8, 6 to 8, 6 to 1, 7 to 1, 7 to 0, 5 to 0, 5 to 4, 4 to 4, 4 to 0, 3 to 0, 3 to 5, 5 to 5, 5 to 8, 4 to 8, 4 to 6, 3 to 6, 3 to 8,
    2 to 8, 2 to 0, 0 to 0, 0 to 1, 1 to 1, 1 to 2, 0 to 2, 0 to 3, 1 to 3, 1 to 4, 0 to 4, 0 to 5, 1 to 5, 1 to 6, 0 to 6, 0 to 7, 1 to 7, 1 to 8, 0 to 8,
)

private fun arrowTrail(cell: Float): Path {
    val points = ARROW_BENDS.map { (r, c) -> Offset((c + 0.5f) * cell, (r + 0.5f) * cell) }
    val bend = cell * 0.3f
    return Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.lastIndex) {
            val before = points[i] - points[i - 1]
            val after = points[i + 1] - points[i]
            val start = points[i] - before / before.getDistance() * bend
            val end = points[i] + after / after.getDistance() * bend
            lineTo(start.x, start.y)
            quadraticTo(points[i].x, points[i].y, end.x, end.y)
        }
        lineTo(points.last().x, points.last().y)
    }
}

@Composable
fun ArrowTrailBoard(reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 36f
    val trail = remember { arrowTrail(cell) }
    val measure = remember { PathMeasure().apply { setPath(trail, false) } }
    BoardCanvas(ARROW_COLS * cell, ARROW_ROWS * cell, modifier) { pen ->
        for (r in 0 until ARROW_ROWS) for (c in 0 until ARROW_COLS) {
            drawCircle(pen.colors.outlineVariant, 1.8f, Offset((c + 0.5f) * cell, (r + 0.5f) * cell))
        }
        val drawn = reveal.at(0.3f, 1.6f)
        if (drawn > 0f) {
            val part = Path()
            measure.getSegment(0f, measure.length * drawn, part, true)
            drawPath(part, pen.colors.primary, style = Stroke(4.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        val (row, col) = ARROW_BENDS.last()
        val tip = Offset((col + 0.5f) * cell, (row + 0.5f) * cell - cell * 0.42f)
        pop(reveal.at(1.7f, POP_SECONDS), tip) {
            val head = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(tip.x + cell * 0.27f, tip.y + cell * 0.46f)
                lineTo(tip.x - cell * 0.27f, tip.y + cell * 0.46f)
                close()
            }
            drawPath(head, pen.colors.primary)
            drawPath(head, pen.colors.primary, style = Stroke(3f, join = StrokeJoin.Round))
        }
    }
}

private val COUNT_LIGHT = listOf(0xFF7131E3, 0xFF0E7C86, 0xFFB45309, 0xFFBE185D, 0xFF1D4ED8, 0xFF4D7C0F, 0xFF475569).map { Color(it) }
private val COUNT_DARK = listOf(0xFFDAB9FF, 0xFF5EEAD4, 0xFFFBBF24, 0xFFF9A8D4, 0xFF93C5FD, 0xFFBEF264, 0xFFCBD5E1).map { Color(it) }

@Composable
fun MinesweeperWeekBoard(solvedBySlot: List<List<Int>>, best: Set<Pair<Int, Int>>, dayLabels: List<String>, partLabels: List<String>, reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 38f
    val left = 76f
    val top = 26f
    BoardCanvas(left + 7 * cell + 2, top + 4 * cell + 2, modifier) { pen ->
        with(pen) {
            val palette = if (dark) COUNT_DARK else COUNT_LIGHT
            val grow = if (best.size == 1) 2f else 0f
            dayLabels.forEachIndexed { c, day -> label(day, Offset(left + (c + 0.5f) * cell, 10f), 14f, colors.onSurface) }
            solvedBySlot.forEachIndexed { r, row ->
                label(partLabels[r], Offset(left / 2 - 3, top + (r + 0.5f) * cell), if (partLabels[r].length > 9) 10f else 13f, colors.onSurface, FontWeight.SemiBold)
                row.forEachIndexed { c, count ->
                    val x = left + c * cell + 1
                    val y = top + r * cell + 1
                    val center = Offset(x + cell / 2 - 1, y + cell / 2 - 1)
                    val isBest = count > 0 && r to c in best
                    tile(colors.surfaceContainerLow, x, y, cell - 2, 7f)
                    if (count > 0 && !isBest) label(count.toString(), center, if (count > 99) 13f else 17f, if (pencil) colors.onSurface else palette[minOf(count, 7) - 1])
                    val lid = 1f - reveal.at(0.25f + (r + c) * 0.1f, 0.3f)
                    if (lid > 0f) {
                        val lidColor = lerp(colors.surface, colors.primary, if ((r + c) % 2 == 0) 0.3f else 0.22f)
                        pop(lid, center) { tile(lidColor, x, y, cell - 2, 7f) }
                    }
                    if (isBest) {
                        pop(reveal.at(1.35f, POP_SECONDS), center) {
                            tile(colors.primary, x - grow, y - grow, cell - 2 + grow * 2, 7f + grow)
                            label(count.toString(), center, if (count > 99) 14f else 18f, colors.onPrimary)
                        }
                    }
                }
            }
        }
    }
}

private class Piece(val color: Color, vararg val cells: Pair<Int, Int>)

private val DAY_PIECES = listOf(
    Piece(BLOCK_RED, 7 to 0, 7 to 1, 7 to 2, 6 to 1),
    Piece(BLOCK_YELLOW, 5 to 3, 6 to 3, 7 to 3, 7 to 4),
    Piece(BLOCK_PURPLE, 5 to 5, 5 to 6, 6 to 5, 6 to 6),
    Piece(BLOCK_ORANGE, 4 to 0, 5 to 0, 6 to 0),
    Piece(BLOCK_GREEN, 7 to 6, 7 to 7),
    Piece(BLOCK_CYAN, 4 to 1, 4 to 2, 5 to 2),
    Piece(BLOCK_BLUE, 3 to 3, 3 to 4, 4 to 4, 4 to 5),
    Piece(BLOCK_ORANGE, 2 to 7, 3 to 7, 4 to 7, 5 to 7),
    Piece(BLOCK_PURPLE, 1 to 1, 1 to 2, 1 to 3, 2 to 1, 2 to 2, 2 to 3),
)

@Composable
fun BlockFillDayBoard(puzzles: Int, reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 38.5f
    val side = cell * 8 + 8
    BoardCanvas(side, side, modifier) { pen ->
        with(pen) {
            drawRoundRect(if (dark) colors.surfaceContainerLowest else colors.surfaceContainerHighest, size = Size(side, side), cornerRadius = CornerRadius(10f))
            drawRoundRect(colors.outline, Offset(1f, 1f), Size(side - 2, side - 2), CornerRadius(10f), style = Stroke(2f))
            for (r in 0..7) for (c in 0..7) {
                tile(colors.surface, 4 + c * cell + 0.5f, 4 + r * cell + 0.5f, cell - 1, 5f)
                drawRoundRect(colors.outline.copy(alpha = 0.35f), Offset(4 + c * cell + 0.5f, 4 + r * cell + 0.5f), Size(cell - 1, cell - 1), CornerRadius(5f), style = Stroke(1f))
            }
            DAY_PIECES.take(puzzles).forEachIndexed { i, piece ->
                val center = piece.cells.fold(Offset.Zero) { sum, (r, c) -> sum + Offset(4 + (c + 0.5f) * cell, 4 + (r + 0.5f) * cell) } / piece.cells.size.toFloat()
                pop(reveal.at(0.25f + i * 0.14f, POP_SECONDS), center) {
                    piece.cells.forEach { (r, c) -> drawBevelledBlock(block(piece.color), 4 + c * cell, 4 + r * cell, cell) }
                }
            }
        }
    }
}

private val RUN_CELLS = (0 until RUN_GRID * RUN_GRID).shuffled(Random(12))

@Composable
fun ChimpTestRunBoard(puzzles: Int, reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 57f
    val gap = 6f
    val side = RUN_GRID * (cell + gap) - gap
    BoardCanvas(side, side, modifier) { pen ->
        with(pen) {
            val shown = minOf(puzzles, RUN_CELLS.size)
            repeat(shown) { i ->
                val x = RUN_CELLS[i] % RUN_GRID * (cell + gap)
                val y = RUN_CELLS[i] / RUN_GRID * (cell + gap)
                val center = Offset(x + cell / 2, y + cell / 2)
                pop(reveal.at(0.25f + i * 1.4f / shown, POP_SECONDS), center) {
                    tile(colors.surfaceVariant, x, y, cell, 9f)
                    drawRoundRect(colors.primary, Offset(x + 1.5f, y + 1.5f), Size(cell - 3, cell - 3), CornerRadius(8f), style = Stroke(3f))
                    label((puzzles - shown + i + 1).toString(), center, if (puzzles > 99) 20f else 25f, colors.onSurface)
                }
            }
        }
    }
}

private val COVER_PILE = listOf(".....A..", "B...AAA.", "BBCCCA.D", "EECCCFFD", "EEGGGFFD", "HHHHHIIK", "JJJJLLKK")
private val COVER_COLORS = mapOf(
    'A' to BLOCK_RED, 'B' to BLOCK_CYAN, 'C' to BLOCK_GREEN, 'D' to BLOCK_ORANGE, 'E' to BLOCK_YELLOW, 'F' to BLOCK_YELLOW,
    'G' to BLOCK_RED, 'H' to BLOCK_ORANGE, 'I' to BLOCK_CYAN, 'J' to BLOCK_CYAN, 'K' to BLOCK_GREEN, 'L' to BLOCK_YELLOW,
)

@Composable
fun CoverBlocks(reveal: Reveal, modifier: Modifier = Modifier) {
    val cell = 48f
    BoardCanvas(cell * 8, cell * 7, modifier) { pen ->
        "JLKHIEGFDCBA".forEachIndexed { n, piece ->
            val fallen = reveal.at(0.15f + n * 0.17f, 0.6f)
            if (fallen > 0f) {
                translate(top = -(1f - fallen) * cell * 18) {
                    COVER_PILE.forEachIndexed { r, row ->
                        row.forEachIndexed { c, id -> if (id == piece) drawBevelledBlock(pen.block(COVER_COLORS.getValue(piece)), c * cell, r * cell, cell) }
                    }
                }
            }
        }
    }
}
