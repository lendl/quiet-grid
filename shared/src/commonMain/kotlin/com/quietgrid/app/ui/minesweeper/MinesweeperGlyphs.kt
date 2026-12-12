package com.quietgrid.app.ui.minesweeper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

val MINESWEEPER_SPARK_COLOR = Color(0xFFF59E0B)

private val PENCIL_NUMBER_COLORS = mapOf(
    1 to Color(0xFF666666),
    2 to Color(0xFF595959),
    3 to Color(0xFF4D4D4D),
    4 to Color(0xFF404040),
    5 to Color(0xFF333333),
    6 to Color(0xFF262626),
    7 to Color(0xFF000000),
    8 to Color(0xFF0D0D0D),
)

fun minesweeperNumberColor(count: Int, palette: MinesweeperPalette, pencil: Boolean): Color =
    (if (pencil) PENCIL_NUMBER_COLORS[count] else palette.numbers.getOrNull(count - 1)) ?: palette.numbers.last()

@Composable
fun MinesweeperFlagGlyph(poleColor: Color, bannerColor: Color) {
    Canvas(Modifier.fillMaxSize().padding(3.dp)) {
        drawMinesweeperFlag(Offset.Zero, size, poleColor, bannerColor)
    }
}

@Composable
fun MinesweeperMineGlyph(bodyColor: Color, fuseColor: Color) {
    Canvas(Modifier.fillMaxSize().padding(3.dp)) {
        drawMinesweeperMine(Offset.Zero, size, bodyColor, fuseColor)
    }
}

fun DrawScope.drawMinesweeperFlag(topLeft: Offset, size: Size, poleColor: Color, bannerColor: Color) {
    val u = size.minDimension / 24f
    fun at(x: Float, y: Float) = Offset(topLeft.x + x * u, topLeft.y + y * u)
    drawRoundRect(
        color = poleColor,
        topLeft = at(6.2f, 3f),
        size = Size(1.8f * u, 17f * u),
        cornerRadius = CornerRadius(0.9f * u),
    )
    val banner = Path().apply {
        at(8f, 4f).let { moveTo(it.x, it.y) }
        at(19.6f, 4f).let { lineTo(it.x, it.y) }
        at(16.7f, 8.5f).let { lineTo(it.x, it.y) }
        at(19.6f, 13f).let { lineTo(it.x, it.y) }
        at(8f, 13f).let { lineTo(it.x, it.y) }
        close()
    }
    drawPath(banner, color = bannerColor)
    drawCircle(color = poleColor, radius = 1.7f * u, center = at(7.1f, 20.6f))
}

fun DrawScope.drawMinesweeperMine(topLeft: Offset, size: Size, bodyColor: Color, fuseColor: Color) {
    val u = size.minDimension / 24f
    fun at(x: Float, y: Float) = Offset(topLeft.x + x * u, topLeft.y + y * u)
    drawCircle(color = bodyColor, radius = 7f * u, center = at(10f, 14.5f))
    rotate(degrees = 45f, pivot = at(15f, 9.2f)) {
        drawRoundRect(
            color = bodyColor,
            topLeft = at(12.5f, 7.8f),
            size = Size(5f * u, 2.8f * u),
            cornerRadius = CornerRadius(0.9f * u),
        )
    }
    val fuse = Path().apply {
        at(16.2f, 8f).let { moveTo(it.x, it.y) }
        val control = at(18.4f, 4.4f)
        val end = at(20.6f, 6f)
        quadraticTo(control.x, control.y, end.x, end.y)
    }
    drawPath(fuse, color = fuseColor, style = Stroke(width = 1.5f * u, cap = StrokeCap.Round))
    val spark = Path().apply {
        at(21f, 3f).let { moveTo(it.x, it.y) }
        at(21.7f, 4.5f).let { lineTo(it.x, it.y) }
        at(23.2f, 5.2f).let { lineTo(it.x, it.y) }
        at(21.7f, 5.9f).let { lineTo(it.x, it.y) }
        at(21f, 7.4f).let { lineTo(it.x, it.y) }
        at(20.3f, 5.9f).let { lineTo(it.x, it.y) }
        at(18.8f, 5.2f).let { lineTo(it.x, it.y) }
        at(20.3f, 4.5f).let { lineTo(it.x, it.y) }
        close()
    }
    drawPath(spark, color = MINESWEEPER_SPARK_COLOR)
}
