package com.quietgrid.app.games.hexminesweeper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.quietgrid.app.ui.minesweeper.drawMinesweeperFlag
import com.quietgrid.app.ui.minesweeper.drawMinesweeperMine
import com.quietgrid.app.ui.minesweeper.minesweeperNumberColor
import com.quietgrid.app.ui.minesweeper.minesweeperPaletteFor
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val HEX_INSET = 0.93f
private const val NUMBER_FRACTION = 0.95f
private const val GLYPH_FRACTION = 1.15f
private const val MAX_CLUE = 6

private class HexCellColors(
    val hidden: Color,
    val hiddenAlt: Color,
    val opened: Color,
    val mine: Color,
    val mineBody: Color,
    val mineFuse: Color,
    val flagPole: Color,
    val flagBanner: Color,
    val hint: Color,
)

private fun hexPath(radius: Float): Path = Path().apply {
    for (i in 0 until 6) {
        val angle = PI / 180.0 * (60 * i + 30)
        val x = (radius * HEX_INSET * cos(angle)).toFloat()
        val y = (radius * HEX_INSET * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun hexShade(row: Int, col: Int): Boolean {
    val q = col - (row - (row and 1)) / 2
    return ((q - row) % 3 + 3) % 3 == 0
}

@Composable
fun HexMinesweeperGrid(
    board: HexMinesweeperBoard,
    onTap: (row: Int, col: Int) -> Unit,
    onLongPress: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier,
    hintEvidenceCells: Set<Pair<Int, Int>> = emptySet(),
    hintTargetCells: Set<Pair<Int, Int>> = emptySet(),
) {
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val scheme = MaterialTheme.colorScheme
    val pencil = LocalIsPencilTheme.current
    val palette = minesweeperPaletteFor(scheme.surface)
    val hidden = if (pencil) scheme.surfaceVariant else palette.hidden
    val colors = HexCellColors(
        hidden = hidden,
        hiddenAlt = lerp(hidden, if (pencil) scheme.onSurfaceVariant else scheme.primary, 0.08f),
        opened = if (pencil) scheme.surface else palette.opened,
        mine = scheme.errorContainer,
        mineBody = scheme.onErrorContainer,
        mineFuse = scheme.onSurfaceVariant,
        flagPole = scheme.onSurface,
        flagBanner = scheme.primary,
        hint = scheme.tertiary,
    )
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val layout = with(density) { hexMinesweeperLayout(board.rows, board.cols, maxWidth.toPx(), maxHeight.toPx()) }
        val fontSize = with(density) { (layout.radius * NUMBER_FRACTION).toSp() }
        val numbers: List<TextLayoutResult> = remember(fontSize, palette, pencil) {
            (1..MAX_CLUE).map { count ->
                textMeasurer.measure(
                    count.toString(),
                    TextStyle(fontSize = fontSize, lineHeight = fontSize, fontWeight = FontWeight.Bold, color = minesweeperNumberColor(count, palette, pencil)),
                    softWrap = false,
                    maxLines = 1,
                )
            }
        }
        val path = remember(layout.radius) { hexPath(layout.radius) }
        val outline = with(density) { 2.dp.toPx() }

        Canvas(
            Modifier
                .size(with(density) { layout.width.toDp() }, with(density) { layout.height.toDp() })
                .pointerInput(layout) {
                    detectTapGestures(
                        onTap = { offset -> layout.cellAt(offset.x, offset.y)?.let { (r, c) -> currentOnTap(r, c) } },
                        onLongPress = { offset -> layout.cellAt(offset.x, offset.y)?.let { (r, c) -> currentOnLongPress(r, c) } },
                    )
                },
        ) {
            for (row in 0 until board.rows) {
                for (col in 0 until board.cols) {
                    val cell = board.cells[row][col]
                    val key = row to col
                    translate(layout.centerX(row, col), layout.centerY(row)) {
                        drawHexCell(
                            cell = cell,
                            shaded = hexShade(row, col),
                            target = key in hintTargetCells,
                            evidence = key in hintEvidenceCells,
                            path = path,
                            radius = layout.radius,
                            outline = outline,
                            colors = colors,
                            numbers = numbers,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawHexCell(
    cell: HexMinesweeperCell,
    shaded: Boolean,
    target: Boolean,
    evidence: Boolean,
    path: Path,
    radius: Float,
    outline: Float,
    colors: HexCellColors,
    numbers: List<TextLayoutResult>,
) {
    val revealed = cell.state == HexMinesweeperCellState.REVEALED
    val base = when {
        revealed && cell.isMine -> colors.mine
        revealed -> colors.opened
        shaded -> colors.hiddenAlt
        else -> colors.hidden
    }
    drawPath(path, base)
    if (target || evidence) {
        drawPath(path, colors.hint.copy(alpha = if (target) 0.28f else 0.16f))
        drawPath(path, colors.hint, style = Stroke(outline))
    }
    val glyph = radius * GLYPH_FRACTION
    val glyphTopLeft = Offset(-glyph / 2f, -glyph / 2f)
    when {
        cell.state == HexMinesweeperCellState.FLAGGED ->
            drawMinesweeperFlag(glyphTopLeft, Size(glyph, glyph), colors.flagPole, colors.flagBanner)
        revealed && cell.isMine ->
            drawMinesweeperMine(glyphTopLeft, Size(glyph, glyph), colors.mineBody, colors.mineFuse)
        revealed && cell.adjacentMines > 0 -> {
            val text = numbers[(cell.adjacentMines - 1).coerceIn(0, MAX_CLUE - 1)]
            drawText(text, topLeft = Offset(-text.size.width / 2f, -text.size.height / 2f))
        }
    }
}
