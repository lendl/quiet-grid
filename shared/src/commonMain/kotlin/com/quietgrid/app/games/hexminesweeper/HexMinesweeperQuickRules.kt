package com.quietgrid.app.games.hexminesweeper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.ui.minesweeper.drawMinesweeperFlag
import com.quietgrid.app.ui.minesweeper.minesweeperPaletteFor
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val MINI_HEX_WIDTH = 16.dp
private val MINI_HEX_HEIGHT = 18.dp

private enum class MiniHex { HIDDEN, OPEN, ONE, FLAG }

@Composable
fun HexMinesweeperRevealPicture() = HexMiniRow(listOf(MiniHex.OPEN, MiniHex.ONE, MiniHex.HIDDEN, MiniHex.HIDDEN))

@Composable
fun HexMinesweeperNumbersPicture() = HexMiniRow(listOf(MiniHex.ONE, MiniHex.FLAG, MiniHex.ONE))

@Composable
fun HexMinesweeperFlagPicture() = HexMiniRow(listOf(MiniHex.HIDDEN, MiniHex.FLAG, MiniHex.HIDDEN))

@Composable
fun HexMinesweeperRevealIcon() = HexMiniTile(MiniHex.ONE, Modifier.fillMaxSize(), 11.sp)

@Composable
fun HexMinesweeperFlagIcon() = HexMiniTile(MiniHex.FLAG, Modifier.fillMaxSize(), 11.sp)

@Composable
private fun HexMiniRow(cells: List<MiniHex>) {
    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        cells.forEach { cell -> HexMiniTile(cell, Modifier.size(MINI_HEX_WIDTH, MINI_HEX_HEIGHT), 9.sp) }
    }
}

@Composable
private fun HexMiniTile(cell: MiniHex, modifier: Modifier, numberSize: TextUnit) {
    val scheme = MaterialTheme.colorScheme
    val isPencilTheme = LocalIsPencilTheme.current
    val palette = minesweeperPaletteFor(scheme.surface)
    val hidden = if (isPencilTheme) scheme.surfaceVariant else palette.hidden
    val opened = if (isPencilTheme) scheme.surface else palette.opened
    val revealed = cell == MiniHex.OPEN || cell == MiniHex.ONE
    val flagPole = scheme.onSurface
    val flagBanner = scheme.primary
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = min(size.width / 1.7320508f, size.height / 2f)
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val angle = PI / 180.0 * (60 * i + 30)
                    val point = Offset(
                        center.x + (radius * 0.94f * cos(angle)).toFloat(),
                        center.y + (radius * 0.94f * sin(angle)).toFloat(),
                    )
                    if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
                close()
            }
            drawPath(hex, if (revealed) opened else hidden)
            if (cell == MiniHex.FLAG) {
                val glyph = radius * 1.15f
                drawMinesweeperFlag(Offset(center.x - glyph / 2f, center.y - glyph / 2f), Size(glyph, glyph), flagPole, flagBanner)
            }
        }
        if (cell == MiniHex.ONE) {
            Text(
                "1",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = numberSize, lineHeight = numberSize, fontWeight = FontWeight.Bold),
                color = palette.numbers.first(),
            )
        }
    }
}
